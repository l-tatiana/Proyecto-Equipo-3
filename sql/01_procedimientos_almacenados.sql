-- ============================================================================
-- INFINITY GYM - Sistema de Gestión de Gimnasio (POO - Java 25 / JavaFX 25)
-- Base de datos: proyecto_gimnasio_bd (MySQL 8+ / Puerto 3306)
-- Archivo: 01_procedimientos_almacenados.sql
-- Descripción:
--   1. Agrega de forma segura (idempotente) la columna 'estado' (eliminado lógico)
--      a las tablas de catálogo que no la tenían en el diagrama inicial (sexo, rol,
--      historial_medico).
--   2. Crea todos los Procedimientos Almacenados (CRUD + Eliminado Lógico +
--      Reactivación + Autenticación + Dashboard KPIs/Gráficos + Bitácora).
-- ============================================================================

USE `proyecto_gimnasio_bd`;

-- ============================================================================
-- SECCIÓN 1: Garantizar soporte de Eliminado Lógico (estado TINYINT DEFAULT 1)
-- ============================================================================
DROP PROCEDURE IF EXISTS `sp_intern_asegurar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_intern_asegurar_estado`(IN p_tabla VARCHAR(64))
BEGIN
    DECLARE v_existe INT DEFAULT 0;
    SELECT COUNT(*) INTO v_existe
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = p_tabla
      AND COLUMN_NAME = 'estado';

    IF v_existe = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_tabla, '` ADD COLUMN `estado` TINYINT NOT NULL DEFAULT 1');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL `sp_intern_asegurar_estado`('sexo');
CALL `sp_intern_asegurar_estado`('rol');
CALL `sp_intern_asegurar_estado`('historial_medico');
DROP PROCEDURE IF EXISTS `sp_intern_asegurar_estado`;

-- ============================================================================
-- SECCIÓN 2: AUTENTICACIÓN Y BITÁCORA DE AUDITORÍA
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_usuario_autenticar`;
DELIMITER $$
CREATE PROCEDURE `sp_usuario_autenticar`(
    IN p_usuario_nombre VARCHAR(50)
)
BEGIN
    SELECT
        u.id_usuario,
        u.usuario_nombre,
        u.usuario_contrasena,
        u.id_empleado,
        u.estado,
        r.id_rol,
        r.rol_desc,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_completo,
        p.persona_correo
    FROM usuario u
    INNER JOIN empleado e ON u.id_empleado = e.id_empleado
    INNER JOIN rol r ON e.id_rol = r.id_rol
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE u.usuario_nombre = p_usuario_nombre
      AND u.estado = 1
      AND e.estado = 1
      AND p.estado = 1
    LIMIT 1;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_bitacora_registrar`;
DELIMITER $$
CREATE PROCEDURE `sp_bitacora_registrar`(
    IN p_tabla VARCHAR(50),
    IN p_accion VARCHAR(45),
    IN p_descripcion VARCHAR(200),
    IN p_id_usuario INT
)
BEGIN
    INSERT INTO bitacora_auditoria (
        bitacora_auditoria_tabla_afectada,
        bitacora_auditoria_accion,
        bitacora_auditoria_descripcion,
        id_usuario
    ) VALUES (
        p_tabla, p_accion, LEFT(p_descripcion, 200), p_id_usuario
    );
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_bitacora_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_bitacora_listar`(
    IN p_filtro VARCHAR(100),
    IN p_limite INT
)
BEGIN
    DECLARE v_lim INT DEFAULT 200;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        b.id_bitacora_auditoria,
        b.bitacora_auditoria_tabla_afectada,
        b.bitacora_auditoria_accion,
        b.bitacora_auditoria_descripcion,
        b.bitacora_auditoria_fecha_hora,
        b.id_usuario,
        u.usuario_nombre,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS empleado_nombre
    FROM bitacora_auditoria b
    INNER JOIN usuario u ON b.id_usuario = u.id_usuario
    INNER JOIN empleado e ON u.id_empleado = e.id_empleado
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE (p_filtro IS NULL OR p_filtro = ''
           OR b.bitacora_auditoria_tabla_afectada LIKE CONCAT('%', p_filtro, '%')
           OR b.bitacora_auditoria_accion LIKE CONCAT('%', p_filtro, '%')
           OR b.bitacora_auditoria_descripcion LIKE CONCAT('%', p_filtro, '%')
           OR u.usuario_nombre LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY b.id_bitacora_auditoria ASC
    LIMIT v_lim;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 3: DASHBOARD (KPIs, GRÁFICO DE LÍNEA, GRÁFICO DE BARRAS, CHECK-INS)
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_dashboard_kpis`;
DELIMITER $$
CREATE PROCEDURE `sp_dashboard_kpis`()
BEGIN
    DECLARE v_miembros_activos INT DEFAULT 0;
    DECLARE v_miembros_total INT DEFAULT 0;
    DECLARE v_nuevos_mes_actual INT DEFAULT 0;
    DECLARE v_nuevos_mes_anterior INT DEFAULT 0;
    DECLARE v_ingresos_mes_actual DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_ingresos_mes_anterior DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_checkins_hoy INT DEFAULT 0;
    DECLARE v_membresias_expirando INT DEFAULT 0;
    DECLARE v_membresias_activas INT DEFAULT 0;
    DECLARE v_stock_bajo INT DEFAULT 0;

    SELECT COUNT(*) INTO v_miembros_activos FROM socio WHERE estado = 1;
    SELECT COUNT(*) INTO v_miembros_total FROM socio;

    SELECT COUNT(*) INTO v_nuevos_mes_actual
    FROM socio
    WHERE estado = 1
      AND YEAR(socio_fecha_registro) = YEAR(CURDATE())
      AND MONTH(socio_fecha_registro) = MONTH(CURDATE());

    SELECT COUNT(*) INTO v_nuevos_mes_anterior
    FROM socio
    WHERE estado = 1
      AND YEAR(socio_fecha_registro) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
      AND MONTH(socio_fecha_registro) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH));

    -- Ingresos mensuales = pagos de membresía + ventas de productos
    SELECT
        COALESCE((
            SELECT SUM(pago_membresia_monto)
            FROM pago_membresia
            WHERE estado = 1
              AND YEAR(pago_membresia_fecha_pago) = YEAR(CURDATE())
              AND MONTH(pago_membresia_fecha_pago) = MONTH(CURDATE())
        ), 0)
        +
        COALESCE((
            SELECT SUM(venta_total)
            FROM venta
            WHERE estado = 1
              AND YEAR(venta_fecha_hora) = YEAR(CURDATE())
              AND MONTH(venta_fecha_hora) = MONTH(CURDATE())
        ), 0)
    INTO v_ingresos_mes_actual;

    SELECT
        COALESCE((
            SELECT SUM(pago_membresia_monto)
            FROM pago_membresia
            WHERE estado = 1
              AND YEAR(pago_membresia_fecha_pago) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
              AND MONTH(pago_membresia_fecha_pago) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
        ), 0)
        +
        COALESCE((
            SELECT SUM(venta_total)
            FROM venta
            WHERE estado = 1
              AND YEAR(venta_fecha_hora) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
              AND MONTH(venta_fecha_hora) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
        ), 0)
    INTO v_ingresos_mes_anterior;

    SELECT COUNT(*) INTO v_checkins_hoy
    FROM acceso
    WHERE DATE(acceso_fecha_hora) = CURDATE()
      AND UPPER(acceso_resultado) IN ('PERMITIDO', 'ACTIVO', 'EXITOSO', 'OK');

    SELECT COUNT(*) INTO v_membresias_activas
    FROM plan_membresia
    WHERE estado = 1
      AND membresia_fecha_fin >= CURDATE();

    SELECT COUNT(*) INTO v_membresias_expirando
    FROM plan_membresia
    WHERE estado = 1
      AND membresia_fecha_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY);

    SELECT COUNT(*) INTO v_stock_bajo
    FROM inventario i
    INNER JOIN producto p ON i.id_producto = p.id_producto
    WHERE p.estado = 1
      AND i.inventario_stock_actual <= i.inventario_stock_minimo;

    SELECT
        v_miembros_activos AS miembros_activos,
        v_miembros_total AS miembros_total,
        v_nuevos_mes_actual AS nuevos_mes_actual,
        v_nuevos_mes_anterior AS nuevos_mes_anterior,
        v_ingresos_mes_actual AS ingresos_mes_actual,
        v_ingresos_mes_anterior AS ingresos_mes_anterior,
        v_checkins_hoy AS checkins_hoy,
        v_membresias_expirando AS membresias_expirando,
        v_membresias_activas AS membresias_activas,
        v_stock_bajo AS stock_bajo;
END$$
DELIMITER ;

-- Gráfico de líneas: Crecimiento mensual de nuevos miembros y renovaciones (últimos 7 meses)
DROP PROCEDURE IF EXISTS `sp_dashboard_crecimiento_mensual`;
DELIMITER $$
CREATE PROCEDURE `sp_dashboard_crecimiento_mensual`()
BEGIN
    WITH RECURSIVE meses AS (
        SELECT 6 AS n
        UNION ALL
        SELECT n - 1 FROM meses WHERE n > 0
    )
    SELECT
        DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m') AS anio_mes,
        CASE MONTH(DATE_SUB(CURDATE(), INTERVAL m.n MONTH))
            WHEN 1 THEN 'Ene' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar'
            WHEN 4 THEN 'Abr' WHEN 5 THEN 'May' WHEN 6 THEN 'Jun'
            WHEN 7 THEN 'Jul' WHEN 8 THEN 'Ago' WHEN 9 THEN 'Sep'
            WHEN 10 THEN 'Oct' WHEN 11 THEN 'Nov' ELSE 'Dic'
        END AS mes_etiqueta,
        (
            SELECT COUNT(*)
            FROM socio s
            WHERE s.estado = 1
              AND DATE_FORMAT(s.socio_fecha_registro, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ) AS nuevos_miembros,
        (
            SELECT COUNT(*)
            FROM pago_membresia pm
            WHERE pm.estado = 1
              AND DATE_FORMAT(pm.pago_membresia_fecha_pago, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ) AS pagos_membresias
    FROM meses m
    ORDER BY m.n DESC;
END$$
DELIMITER ;

-- Gráfico de barras: Ingresos mensuales comparando Membresías vs Tienda/Productos (últimos 6 meses)
DROP PROCEDURE IF EXISTS `sp_dashboard_ingresos_barras`;
DELIMITER $$
CREATE PROCEDURE `sp_dashboard_ingresos_barras`()
BEGIN
    WITH RECURSIVE meses AS (
        SELECT 5 AS n
        UNION ALL
        SELECT n - 1 FROM meses WHERE n > 0
    )
    SELECT
        DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m') AS anio_mes,
        CASE MONTH(DATE_SUB(CURDATE(), INTERVAL m.n MONTH))
            WHEN 1 THEN 'Ene' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar'
            WHEN 4 THEN 'Abr' WHEN 5 THEN 'May' WHEN 6 THEN 'Jun'
            WHEN 7 THEN 'Jul' WHEN 8 THEN 'Ago' WHEN 9 THEN 'Sep'
            WHEN 10 THEN 'Oct' WHEN 11 THEN 'Nov' ELSE 'Dic'
        END AS mes_etiqueta,
        COALESCE((
            SELECT SUM(pm.pago_membresia_monto)
            FROM pago_membresia pm
            WHERE pm.estado = 1
              AND DATE_FORMAT(pm.pago_membresia_fecha_pago, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ), 0.00) AS ingresos_membresias,
        COALESCE((
            SELECT SUM(v.venta_total)
            FROM venta v
            WHERE v.estado = 1
              AND DATE_FORMAT(v.venta_fecha_hora, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ), 0.00) AS ingresos_ventas
    FROM meses m
    ORDER BY m.n DESC;
END$$
DELIMITER ;

-- Tabla de Check-ins recientes del Dashboard
DROP PROCEDURE IF EXISTS `sp_dashboard_checkins_recientes`;
DELIMITER $$
CREATE PROCEDURE `sp_dashboard_checkins_recientes`(IN p_limite INT)
BEGIN
    DECLARE v_lim INT DEFAULT 8;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        a.id_acceso,
        a.acceso_fecha_hora,
        a.acceso_resultado,
        a.acceso_motivo,
        s.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        COALESCE(
            (
                SELECT tm.tipo_membresia_desc
                FROM plan_membresia pm
                INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
                WHERE pm.id_socio = s.id_socio AND pm.estado = 1
                ORDER BY pm.membresia_fecha_fin DESC
                LIMIT 1
            ),
            'Sin Membresía'
        ) AS tipo_membresia
    FROM acceso a
    INNER JOIN socio s ON a.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    ORDER BY a.acceso_fecha_hora DESC, a.id_acceso DESC
    LIMIT v_lim;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 4: CATÁLOGOS (CRUD + ELIMINADO LÓGICO + REACTIVACIÓN)
-- ============================================================================

-- ---- 4.1 CATÁLOGO: SEXO ----
DROP PROCEDURE IF EXISTS `sp_sexo_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_sexo_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_sexo, sexo_desc, estado
    FROM sexo
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_sexo ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_sexo_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_sexo_insertar`(
    IN p_sexo_desc VARCHAR(9),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO sexo (sexo_desc, estado) VALUES (TRIM(p_sexo_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_sexo_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_sexo_actualizar`(
    IN p_id_sexo INT,
    IN p_sexo_desc VARCHAR(9)
)
BEGIN
    UPDATE sexo SET sexo_desc = TRIM(p_sexo_desc) WHERE id_sexo = p_id_sexo;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_sexo_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_sexo_cambiar_estado`(
    IN p_id_sexo INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE sexo SET estado = p_estado WHERE id_sexo = p_id_sexo;
END$$
DELIMITER ;

-- ---- 4.2 CATÁLOGO: ROL ----
DROP PROCEDURE IF EXISTS `sp_rol_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_rol_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_rol, rol_desc, estado
    FROM rol
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_rol ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_rol_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_rol_insertar`(
    IN p_rol_desc VARCHAR(20),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO rol (rol_desc, estado) VALUES (TRIM(p_rol_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_rol_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_rol_actualizar`(
    IN p_id_rol INT,
    IN p_rol_desc VARCHAR(20)
)
BEGIN
    UPDATE rol SET rol_desc = TRIM(p_rol_desc) WHERE id_rol = p_id_rol;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_rol_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_rol_cambiar_estado`(
    IN p_id_rol INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE rol SET estado = p_estado WHERE id_rol = p_id_rol;
END$$
DELIMITER ;

-- ---- 4.3 CATÁLOGO: TIPO DE MEMBRESÍA ----
DROP PROCEDURE IF EXISTS `sp_tipo_membresia_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_tipo_membresia_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        id_tipo_membresia,
        tipo_membresia_desc,
        tipo_membresia_duracion_dias,
        tipo_membresia_precio,
        tipo_membresia_descuento,
        estado
    FROM tipo_membresia
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_tipo_membresia ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_tipo_membresia_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_tipo_membresia_insertar`(
    IN p_desc VARCHAR(50),
    IN p_duracion_dias INT,
    IN p_precio DECIMAL(10,2),
    IN p_descuento DECIMAL(10,2),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO tipo_membresia (
        tipo_membresia_desc,
        tipo_membresia_duracion_dias,
        tipo_membresia_precio,
        tipo_membresia_descuento,
        estado
    ) VALUES (TRIM(p_desc), p_duracion_dias, p_precio, COALESCE(p_descuento, 0.00), 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_tipo_membresia_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_tipo_membresia_actualizar`(
    IN p_id INT,
    IN p_desc VARCHAR(50),
    IN p_duracion_dias INT,
    IN p_precio DECIMAL(10,2),
    IN p_descuento DECIMAL(10,2)
)
BEGIN
    UPDATE tipo_membresia
    SET tipo_membresia_desc = TRIM(p_desc),
        tipo_membresia_duracion_dias = p_duracion_dias,
        tipo_membresia_precio = p_precio,
        tipo_membresia_descuento = COALESCE(p_descuento, 0.00)
    WHERE id_tipo_membresia = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_tipo_membresia_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_tipo_membresia_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE tipo_membresia SET estado = p_estado WHERE id_tipo_membresia = p_id;
END$$
DELIMITER ;

-- ---- 4.4 CATÁLOGO: MÉTODO DE PAGO ----
DROP PROCEDURE IF EXISTS `sp_metodo_pago_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_metodo_pago_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_metodo_pago, metodo_pago_desc, estado
    FROM metodo_pago
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_metodo_pago ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_metodo_pago_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_metodo_pago_insertar`(
    IN p_desc VARCHAR(15),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO metodo_pago (metodo_pago_desc, estado) VALUES (TRIM(p_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_metodo_pago_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_metodo_pago_actualizar`(
    IN p_id INT,
    IN p_desc VARCHAR(15)
)
BEGIN
    UPDATE metodo_pago SET metodo_pago_desc = TRIM(p_desc) WHERE id_metodo_pago = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_metodo_pago_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_metodo_pago_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE metodo_pago SET estado = p_estado WHERE id_metodo_pago = p_id;
END$$
DELIMITER ;

-- ---- 4.5 CATÁLOGO: CATEGORÍA DE PRODUCTO ----
DROP PROCEDURE IF EXISTS `sp_categoria_producto_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_categoria_producto_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_categoria_producto, categoria_producto_nombre, estado
    FROM categoria_producto
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_categoria_producto ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_categoria_producto_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_categoria_producto_insertar`(
    IN p_nombre VARCHAR(40),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO categoria_producto (categoria_producto_nombre, estado) VALUES (TRIM(p_nombre), 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_categoria_producto_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_categoria_producto_actualizar`(
    IN p_id INT,
    IN p_nombre VARCHAR(40)
)
BEGIN
    UPDATE categoria_producto SET categoria_producto_nombre = TRIM(p_nombre) WHERE id_categoria_producto = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_categoria_producto_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_categoria_producto_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE categoria_producto SET estado = p_estado WHERE id_categoria_producto = p_id;
END$$
DELIMITER ;

-- ---- 4.6 CATÁLOGO: CLASE ----
DROP PROCEDURE IF EXISTS `sp_clase_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_clase, clase_nombre, clase_descripcion, clase_duracion_min, estado
    FROM clase
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_clase ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_clase_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_clase_insertar`(
    IN p_nombre VARCHAR(50),
    IN p_descripcion VARCHAR(200),
    IN p_duracion_min INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO clase (clase_nombre, clase_descripcion, clase_duracion_min, estado)
    VALUES (TRIM(p_nombre), TRIM(p_descripcion), p_duracion_min, 1);
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_clase_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_clase_actualizar`(
    IN p_id INT,
    IN p_nombre VARCHAR(50),
    IN p_descripcion VARCHAR(200),
    IN p_duracion_min INT
)
BEGIN
    UPDATE clase
    SET clase_nombre = TRIM(p_nombre),
        clase_descripcion = TRIM(p_descripcion),
        clase_duracion_min = p_duracion_min
    WHERE id_clase = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_clase_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_clase_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE clase SET estado = p_estado WHERE id_clase = p_id;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 5: SOCIOS (MIEMBROS) + PERSONA + HISTORIAL MÉDICO
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_socio_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_socio_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        s.id_socio,
        s.socio_fecha_registro,
        s.estado,
        p.num_identidad,
        p.persona_nombres,
        p.persona_apellidos,
        p.persona_fecha_nacimiento,
        p.persona_telefono,
        p.persona_correo,
        p.id_sexo,
        sx.sexo_desc,
        hm.id_historial,
        hm.historial_tipo_sangre,
        hm.historial_alergias,
        hm.historial_lesiones
    FROM socio s
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    INNER JOIN sexo sx ON p.id_sexo = sx.id_sexo
    LEFT JOIN historial_medico hm ON hm.id_socio = s.id_socio AND hm.estado = 1
    WHERE (p_incluir_inactivos = 1 OR s.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_correo LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_telefono LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY s.id_socio ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_socio_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_socio_insertar`(
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_tipo_sangre VARCHAR(5),
    IN p_alergias VARCHAR(100),
    IN p_lesiones VARCHAR(100),
    OUT p_id_socio INT
)
BEGIN
    DECLARE v_persona_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_fecha_nacimiento IS NOT NULL THEN
        IF p_fecha_nacimiento > CURDATE() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La fecha de nacimiento no puede ser futura.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) < 10 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas menores de 10 años.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) > 90 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas mayores de 90 años.';
        END IF;
    END IF;

    SELECT COUNT(*) INTO v_persona_existe FROM persona WHERE num_identidad = TRIM(p_num_identidad);
    IF v_persona_existe = 0 THEN
        INSERT INTO persona (
            num_identidad, persona_nombres, persona_apellidos,
            persona_fecha_nacimiento, persona_telefono, persona_correo,
            id_sexo, estado
        ) VALUES (
            TRIM(p_num_identidad), TRIM(p_nombres), TRIM(p_apellidos),
            p_fecha_nacimiento, TRIM(p_telefono), TRIM(p_correo),
            p_id_sexo, 1
        );
    ELSE
        UPDATE persona
        SET persona_nombres = TRIM(p_nombres),
            persona_apellidos = TRIM(p_apellidos),
            persona_fecha_nacimiento = p_fecha_nacimiento,
            persona_telefono = TRIM(p_telefono),
            persona_correo = TRIM(p_correo),
            id_sexo = p_id_sexo,
            estado = 1
        WHERE num_identidad = TRIM(p_num_identidad);
    END IF;

    INSERT INTO socio (num_identidad, estado) VALUES (TRIM(p_num_identidad), 1);
    SET p_id_socio = LAST_INSERT_ID();

    IF p_tipo_sangre IS NOT NULL AND TRIM(p_tipo_sangre) <> '' THEN
        INSERT INTO historial_medico (
            historial_tipo_sangre, historial_alergias, historial_lesiones, id_socio, estado
        ) VALUES (
            TRIM(p_tipo_sangre), NULLIF(TRIM(p_alergias), ''), NULLIF(TRIM(p_lesiones), ''), p_id_socio, 1
        );
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_socio_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_socio_actualizar`(
    IN p_id_socio INT,
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_tipo_sangre VARCHAR(5),
    IN p_alergias VARCHAR(100),
    IN p_lesiones VARCHAR(100)
)
BEGIN
    DECLARE v_hist_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_fecha_nacimiento IS NOT NULL THEN
        IF p_fecha_nacimiento > CURDATE() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La fecha de nacimiento no puede ser futura.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) < 10 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas menores de 10 años.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) > 90 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas mayores de 90 años.';
        END IF;
    END IF;

    UPDATE persona
    SET persona_nombres = TRIM(p_nombres),
        persona_apellidos = TRIM(p_apellidos),
        persona_fecha_nacimiento = p_fecha_nacimiento,
        persona_telefono = TRIM(p_telefono),
        persona_correo = TRIM(p_correo),
        id_sexo = p_id_sexo
    WHERE num_identidad = TRIM(p_num_identidad);

    SELECT COUNT(*) INTO v_hist_existe FROM historial_medico WHERE id_socio = p_id_socio;
    IF p_tipo_sangre IS NOT NULL AND TRIM(p_tipo_sangre) <> '' THEN
        IF v_hist_existe > 0 THEN
            UPDATE historial_medico
            SET historial_tipo_sangre = TRIM(p_tipo_sangre),
                historial_alergias = NULLIF(TRIM(p_alergias), ''),
                historial_lesiones = NULLIF(TRIM(p_lesiones), ''),
                estado = 1
            WHERE id_socio = p_id_socio;
        ELSE
            INSERT INTO historial_medico (
                historial_tipo_sangre, historial_alergias, historial_lesiones, id_socio, estado
            ) VALUES (
                TRIM(p_tipo_sangre), NULLIF(TRIM(p_alergias), ''), NULLIF(TRIM(p_lesiones), ''), p_id_socio, 1
            );
        END IF;
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_socio_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_socio_cambiar_estado`(
    IN p_id_socio INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE socio SET estado = p_estado WHERE id_socio = p_id_socio;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 6: PLANES DE MEMBRESÍA Y PAGOS DE MEMBRESÍA
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_plan_membresia_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_plan_membresia_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pm.id_membresia,
        pm.id_tipo_membresia,
        tm.tipo_membresia_desc,
        tm.tipo_membresia_precio,
        tm.tipo_membresia_descuento,
        pm.membresia_fecha_inicio,
        pm.membresia_fecha_fin,
        pm.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        pm.estado,
        DATEDIFF(pm.membresia_fecha_fin, CURDATE()) AS dias_restantes
    FROM plan_membresia pm
    INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
    INNER JOIN socio s ON pm.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR pm.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR tm.tipo_membresia_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pm.id_membresia ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_plan_membresia_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_plan_membresia_insertar`(
    IN p_id_tipo_membresia INT,
    IN p_fecha_inicio DATE,
    IN p_fecha_fin DATE,
    IN p_id_socio INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE v_dias INT DEFAULT 30;
    DECLARE v_fin DATE;
    DECLARE v_activas INT DEFAULT 0;

    SELECT COUNT(*) INTO v_activas
    FROM plan_membresia
    WHERE id_socio = p_id_socio
      AND estado = 1
      AND membresia_fecha_fin >= CURDATE();

    IF v_activas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El socio ya tiene una membresía activa vigente. Renuévala en lugar de asignar otra.';
    END IF;

    IF p_fecha_fin IS NULL THEN
        SELECT tipo_membresia_duracion_dias INTO v_dias
        FROM tipo_membresia WHERE id_tipo_membresia = p_id_tipo_membresia;
        SET v_fin = DATE_ADD(p_fecha_inicio, INTERVAL v_dias DAY);
    ELSE
        SET v_fin = p_fecha_fin;
    END IF;

    INSERT INTO plan_membresia (
        id_tipo_membresia, membresia_fecha_inicio, membresia_fecha_fin, id_socio, estado
    ) VALUES (
        p_id_tipo_membresia, p_fecha_inicio, v_fin, p_id_socio, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_plan_membresia_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_plan_membresia_actualizar`(
    IN p_id_membresia INT,
    IN p_id_tipo_membresia INT,
    IN p_fecha_inicio DATE,
    IN p_fecha_fin DATE,
    IN p_id_socio INT
)
BEGIN
    DECLARE v_activas INT DEFAULT 0;

    SELECT COUNT(*) INTO v_activas
    FROM plan_membresia
    WHERE id_socio = p_id_socio
      AND id_membresia <> p_id_membresia
      AND estado = 1
      AND membresia_fecha_fin >= CURDATE();

    IF v_activas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El socio ya tiene otra membresía activa vigente.';
    END IF;

    UPDATE plan_membresia
    SET id_tipo_membresia = p_id_tipo_membresia,
        membresia_fecha_inicio = p_fecha_inicio,
        membresia_fecha_fin = p_fecha_fin,
        id_socio = p_id_socio
    WHERE id_membresia = p_id_membresia;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_plan_membresia_renovar`;
DELIMITER $$
CREATE PROCEDURE `sp_plan_membresia_renovar`(
    IN p_id_membresia INT,
    IN p_id_tipo_membresia INT
)
BEGIN
    DECLARE v_dias INT DEFAULT 30;
    DECLARE v_fin_actual DATE;

    SELECT tipo_membresia_duracion_dias INTO v_dias
    FROM tipo_membresia
    WHERE id_tipo_membresia = p_id_tipo_membresia
    LIMIT 1;

    SELECT membresia_fecha_fin INTO v_fin_actual
    FROM plan_membresia
    WHERE id_membresia = p_id_membresia
    LIMIT 1;

    IF v_fin_actual IS NOT NULL AND v_fin_actual >= CURDATE() THEN
        UPDATE plan_membresia
        SET id_tipo_membresia = p_id_tipo_membresia,
            membresia_fecha_fin = DATE_ADD(v_fin_actual, INTERVAL v_dias DAY),
            estado = 1
        WHERE id_membresia = p_id_membresia;
    ELSE
        UPDATE plan_membresia
        SET id_tipo_membresia = p_id_tipo_membresia,
            membresia_fecha_inicio = CURDATE(),
            membresia_fecha_fin = DATE_ADD(CURDATE(), INTERVAL v_dias DAY),
            estado = 1
        WHERE id_membresia = p_id_membresia;
    END IF;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_plan_membresia_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_plan_membresia_cambiar_estado`(
    IN p_id_membresia INT,
    IN p_estado TINYINT
)
BEGIN
    DECLARE v_id_socio INT;
    DECLARE v_activas INT DEFAULT 0;

    IF p_estado = 1 THEN
        SELECT id_socio INTO v_id_socio
        FROM plan_membresia
        WHERE id_membresia = p_id_membresia
        LIMIT 1;

        SELECT COUNT(*) INTO v_activas
        FROM plan_membresia
        WHERE id_socio = v_id_socio
          AND id_membresia <> p_id_membresia
          AND estado = 1
          AND membresia_fecha_fin >= CURDATE();

        IF v_activas > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se puede reactivar: el socio ya tiene otra membresía activa vigente.';
        END IF;
    END IF;

    UPDATE plan_membresia SET estado = p_estado WHERE id_membresia = p_id_membresia;
END$$
DELIMITER ;

-- ---- PAGOS DE MEMBRESÍA ----
DROP PROCEDURE IF EXISTS `sp_pago_membresia_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_pago_membresia_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pg.id_pago_membresia,
        pg.pago_membresia_monto,
        pg.pago_membresia_fecha_pago,
        pg.pago_membresia_periodo_pago,
        pg.id_metodo_pago,
        mp.metodo_pago_desc,
        pg.id_membresia,
        tm.tipo_membresia_desc,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        pg.estado
    FROM pago_membresia pg
    INNER JOIN metodo_pago mp ON pg.id_metodo_pago = mp.id_metodo_pago
    INNER JOIN plan_membresia pm ON pg.id_membresia = pm.id_membresia
    INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
    INNER JOIN socio s ON pm.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR pg.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR mp.metodo_pago_desc LIKE CONCAT('%', p_filtro, '%')
           OR tm.tipo_membresia_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pg.id_pago_membresia ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_pago_membresia_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_pago_membresia_insertar`(
    IN p_monto DECIMAL(10,2),
    IN p_periodo_pago INT,
    IN p_id_metodo_pago INT,
    IN p_id_membresia INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO pago_membresia (
        pago_membresia_monto, pago_membresia_periodo_pago, id_metodo_pago, id_membresia, estado
    ) VALUES (
        p_monto, p_periodo_pago, p_id_metodo_pago, p_id_membresia, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_pago_membresia_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_pago_membresia_cambiar_estado`(
    IN p_id_pago INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE pago_membresia SET estado = p_estado WHERE id_pago_membresia = p_id_pago;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 7: CONTROL DE ACCESO (CHECK-IN AUTOMÁTICO VALIDANDO MEMBRESÍA)
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_acceso_registrar`;
DELIMITER $$
CREATE PROCEDURE `sp_acceso_registrar`(
    IN p_id_socio INT,
    IN p_motivo_manual VARCHAR(45),
    OUT p_resultado VARCHAR(15),
    OUT p_motivo_final VARCHAR(45)
)
BEGIN
    DECLARE v_socio_estado TINYINT DEFAULT 0;
    DECLARE v_membresia_vigente INT DEFAULT 0;

    SELECT estado INTO v_socio_estado FROM socio WHERE id_socio = p_id_socio LIMIT 1;

    IF v_socio_estado IS NULL OR v_socio_estado = 0 THEN
        SET p_resultado = 'Denegado';
        SET p_motivo_final = 'Socio inactivo';
    ELSE
        SELECT COUNT(*) INTO v_membresia_vigente
        FROM plan_membresia
        WHERE id_socio = p_id_socio
          AND estado = 1
          AND CURDATE() BETWEEN membresia_fecha_inicio AND membresia_fecha_fin;

        IF v_membresia_vigente > 0 THEN
            SET p_resultado = 'Permitido';
            SET p_motivo_final = COALESCE(NULLIF(TRIM(p_motivo_manual), ''), 'Membresía vigente');
        ELSE
            SET p_resultado = 'Denegado';
            SET p_motivo_final = COALESCE(NULLIF(TRIM(p_motivo_manual), ''), 'Membresía vencida o inexistente');
        END IF;
    END IF;

    INSERT INTO acceso (acceso_resultado, acceso_motivo, id_socio)
    VALUES (p_resultado, LEFT(p_motivo_final, 45), p_id_socio);
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_acceso_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_acceso_listar`(
    IN p_filtro VARCHAR(100),
    IN p_limite INT
)
BEGIN
    DECLARE v_lim INT DEFAULT 150;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        a.id_acceso,
        a.acceso_fecha_hora,
        a.acceso_resultado,
        a.acceso_motivo,
        s.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        COALESCE(
            (
                SELECT tm.tipo_membresia_desc
                FROM plan_membresia pm
                INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
                WHERE pm.id_socio = s.id_socio AND pm.estado = 1
                ORDER BY pm.membresia_fecha_fin DESC
                LIMIT 1
            ),
            'Sin Membresía'
        ) AS tipo_membresia
    FROM acceso a
    INNER JOIN socio s ON a.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR a.acceso_resultado LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY a.id_acceso ASC
    LIMIT v_lim;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 8: PRODUCTOS, INVENTARIO Y VENTAS
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_producto_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_producto_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pr.id_producto,
        pr.producto_codigo,
        pr.producto_nombre,
        pr.producto_precio,
        pr.id_categoria_producto,
        cp.categoria_producto_nombre,
        COALESCE(inv.inventario_stock_actual, 0) AS stock_actual,
        COALESCE(inv.inventario_stock_minimo, 0) AS stock_minimo,
        pr.estado
    FROM producto pr
    INNER JOIN categoria_producto cp ON pr.id_categoria_producto = cp.id_categoria_producto
    LEFT JOIN inventario inv ON inv.id_producto = pr.id_producto
    WHERE (p_incluir_inactivos = 1 OR pr.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR pr.producto_codigo LIKE CONCAT('%', p_filtro, '%')
           OR pr.producto_nombre LIKE CONCAT('%', p_filtro, '%')
           OR cp.categoria_producto_nombre LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pr.id_producto ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_producto_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_producto_insertar`(
    IN p_codigo VARCHAR(50),
    IN p_nombre VARCHAR(45),
    IN p_precio DECIMAL(10,2),
    IN p_id_categoria INT,
    IN p_stock_inicial INT,
    IN p_stock_minimo INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO producto (
        producto_codigo, producto_nombre, producto_precio, id_categoria_producto, estado
    ) VALUES (
        TRIM(p_codigo), TRIM(p_nombre), p_precio, p_id_categoria, 1
    );
    SET p_id_generado = LAST_INSERT_ID();

    INSERT INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
    VALUES (GREATEST(0, p_stock_inicial), GREATEST(0, p_stock_minimo), p_id_generado);

    IF p_stock_inicial > 0 THEN
        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        ) VALUES ('ENTRADA', p_stock_inicial, 'Stock inicial de producto', p_id_generado);
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_producto_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_producto_actualizar`(
    IN p_id_producto INT,
    IN p_codigo VARCHAR(50),
    IN p_nombre VARCHAR(45),
    IN p_precio DECIMAL(10,2),
    IN p_id_categoria INT,
    IN p_stock_actual INT,
    IN p_stock_minimo INT
)
BEGIN
    DECLARE v_stock_prev INT DEFAULT 0;
    DECLARE v_diff INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    UPDATE producto
    SET producto_codigo = TRIM(p_codigo),
        producto_nombre = TRIM(p_nombre),
        producto_precio = p_precio,
        id_categoria_producto = p_id_categoria
    WHERE id_producto = p_id_producto;

    SELECT COALESCE(inventario_stock_actual, 0) INTO v_stock_prev
    FROM inventario WHERE id_producto = p_id_producto LIMIT 1;

    IF EXISTS (SELECT 1 FROM inventario WHERE id_producto = p_id_producto) THEN
        UPDATE inventario
        SET inventario_stock_actual = GREATEST(0, p_stock_actual),
            inventario_stock_minimo = GREATEST(0, p_stock_minimo)
        WHERE id_producto = p_id_producto;
    ELSE
        INSERT INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
        VALUES (GREATEST(0, p_stock_actual), GREATEST(0, p_stock_minimo), p_id_producto);
    END IF;

    SET v_diff = p_stock_actual - v_stock_prev;
    IF v_diff <> 0 THEN
        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        ) VALUES (
            IF(v_diff > 0, 'ENTRADA', 'AJUSTE_SALIDA'),
            ABS(v_diff),
            'Ajuste manual desde catálogo de productos',
            p_id_producto
        );
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_producto_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_producto_cambiar_estado`(
    IN p_id_producto INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE producto SET estado = p_estado WHERE id_producto = p_id_producto;
END$$
DELIMITER ;

-- ---- VENTAS ----
DROP PROCEDURE IF EXISTS `sp_venta_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_venta_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        v.id_venta,
        v.venta_fecha_hora,
        v.venta_total,
        v.id_empleado,
        CONCAT(pe.persona_nombres, ' ', pe.persona_apellidos) AS nombre_empleado,
        v.id_metodo_pago,
        mp.metodo_pago_desc,
        v.id_socio,
        COALESCE(CONCAT(ps.persona_nombres, ' ', ps.persona_apellidos), 'Cliente General') AS nombre_socio,
        v.estado
    FROM venta v
    INNER JOIN empleado e ON v.id_empleado = e.id_empleado
    INNER JOIN persona pe ON e.num_identidad = pe.num_identidad
    INNER JOIN metodo_pago mp ON v.id_metodo_pago = mp.id_metodo_pago
    LEFT JOIN socio s ON v.id_socio = s.id_socio
    LEFT JOIN persona ps ON s.num_identidad = ps.num_identidad
    WHERE (p_incluir_inactivos = 1 OR v.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR pe.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR ps.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR mp.metodo_pago_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY v.id_venta ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_venta_registrar_simple`;
DELIMITER $$
CREATE PROCEDURE `sp_venta_registrar_simple`(
    IN p_id_empleado INT,
    IN p_id_metodo_pago INT,
    IN p_id_socio INT,
    IN p_id_producto INT,
    IN p_cantidad INT,
    OUT p_id_venta INT
)
BEGIN
    DECLARE v_precio DECIMAL(10,2);
    DECLARE v_stock INT DEFAULT 0;
    DECLARE v_subtotal DECIMAL(10,2);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT producto_precio INTO v_precio FROM producto WHERE id_producto = p_id_producto AND estado = 1;
    SELECT COALESCE(inventario_stock_actual, 0) INTO v_stock FROM inventario WHERE id_producto = p_id_producto FOR UPDATE;

    IF v_stock < p_cantidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stock insuficiente para completar la venta';
    END IF;

    SET v_subtotal = v_precio * p_cantidad;

    INSERT INTO venta (venta_total, id_empleado, id_metodo_pago, id_socio, estado)
    VALUES (v_subtotal, p_id_empleado, p_id_metodo_pago, NULLIF(p_id_socio, 0), 1);
    SET p_id_venta = LAST_INSERT_ID();

    INSERT INTO detalle_venta (
        detalle_venta_cantidad, detalle_venta_precio_unitario, detalle_venta_subtotal, id_producto, id_venta
    ) VALUES (p_cantidad, v_precio, v_subtotal, p_id_producto, p_id_venta);

    UPDATE inventario
    SET inventario_stock_actual = inventario_stock_actual - p_cantidad
    WHERE id_producto = p_id_producto;

    INSERT INTO movimiento_inventario (
        movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
    ) VALUES ('SALIDA', p_cantidad, CONCAT('Venta #', p_id_venta), p_id_producto);

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_venta_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_venta_cambiar_estado`(
    IN p_id_venta INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE venta SET estado = p_estado WHERE id_venta = p_id_venta;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 9: EMPLEADOS, ENTRENADORES Y USUARIOS
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_empleado_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_empleado_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        e.id_empleado,
        e.empleado_fecha_contratacion,
        e.id_rol,
        r.rol_desc,
        e.num_identidad,
        p.persona_nombres,
        p.persona_apellidos,
        p.persona_fecha_nacimiento,
        p.persona_telefono,
        p.persona_correo,
        p.id_sexo,
        sx.sexo_desc,
        en.id_entrenador,
        en.entrenador_especialidad,
        u.id_usuario,
        u.usuario_nombre,
        e.estado
    FROM empleado e
    INNER JOIN rol r ON e.id_rol = r.id_rol
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    INNER JOIN sexo sx ON p.id_sexo = sx.id_sexo
    LEFT JOIN entrenador en ON en.id_empleado = e.id_empleado AND en.estado = 1
    LEFT JOIN usuario u ON u.id_empleado = e.id_empleado AND u.estado = 1
    WHERE (p_incluir_inactivos = 1 OR e.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR r.rol_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY e.id_empleado ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_empleado_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_empleado_insertar`(
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_id_rol INT,
    IN p_especialidad VARCHAR(45),
    IN p_usuario_nombre VARCHAR(50),
    IN p_usuario_contrasena VARCHAR(255),
    OUT p_id_empleado INT
)
BEGIN
    DECLARE v_persona_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_fecha_nacimiento IS NOT NULL THEN
        IF p_fecha_nacimiento > CURDATE() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La fecha de nacimiento no puede ser futura.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) < 10 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas menores de 10 años.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) > 90 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas mayores de 90 años.';
        END IF;
    END IF;

    SELECT COUNT(*) INTO v_persona_existe FROM persona WHERE num_identidad = TRIM(p_num_identidad);
    IF v_persona_existe = 0 THEN
        INSERT INTO persona (
            num_identidad, persona_nombres, persona_apellidos,
            persona_fecha_nacimiento, persona_telefono, persona_correo, id_sexo, estado
        ) VALUES (
            TRIM(p_num_identidad), TRIM(p_nombres), TRIM(p_apellidos),
            p_fecha_nacimiento, TRIM(p_telefono), TRIM(p_correo), p_id_sexo, 1
        );
    ELSE
        UPDATE persona
        SET persona_nombres = TRIM(p_nombres),
            persona_apellidos = TRIM(p_apellidos),
            persona_fecha_nacimiento = p_fecha_nacimiento,
            persona_telefono = TRIM(p_telefono),
            persona_correo = TRIM(p_correo),
            id_sexo = p_id_sexo,
            estado = 1
        WHERE num_identidad = TRIM(p_num_identidad);
    END IF;

    INSERT INTO empleado (empleado_fecha_contratacion, id_rol, num_identidad, estado)
    VALUES (NOW(), p_id_rol, TRIM(p_num_identidad), 1);
    SET p_id_empleado = LAST_INSERT_ID();

    IF p_especialidad IS NOT NULL AND TRIM(p_especialidad) <> '' THEN
        INSERT INTO entrenador (entrenador_especialidad, id_empleado, estado)
        VALUES (TRIM(p_especialidad), p_id_empleado, 1);
    END IF;

    IF p_usuario_nombre IS NOT NULL AND TRIM(p_usuario_nombre) <> ''
       AND p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
        INSERT INTO usuario (usuario_nombre, usuario_contrasena, id_empleado, estado)
        VALUES (TRIM(p_usuario_nombre), p_usuario_contrasena, p_id_empleado, 1);
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_empleado_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_empleado_actualizar`(
    IN p_id_empleado INT,
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_id_rol INT,
    IN p_especialidad VARCHAR(45),
    IN p_usuario_nombre VARCHAR(50),
    IN p_usuario_contrasena VARCHAR(255)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_fecha_nacimiento IS NOT NULL THEN
        IF p_fecha_nacimiento > CURDATE() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La fecha de nacimiento no puede ser futura.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) < 10 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas menores de 10 años.';
        END IF;
        IF TIMESTAMPDIFF(YEAR, p_fecha_nacimiento, CURDATE()) > 90 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se pueden registrar personas mayores de 90 años.';
        END IF;
    END IF;

    UPDATE persona
    SET persona_nombres = TRIM(p_nombres),
        persona_apellidos = TRIM(p_apellidos),
        persona_fecha_nacimiento = p_fecha_nacimiento,
        persona_telefono = TRIM(p_telefono),
        persona_correo = TRIM(p_correo),
        id_sexo = p_id_sexo
    WHERE num_identidad = TRIM(p_num_identidad);

    UPDATE empleado SET id_rol = p_id_rol WHERE id_empleado = p_id_empleado;

    IF p_especialidad IS NOT NULL AND TRIM(p_especialidad) <> '' THEN
        IF EXISTS (SELECT 1 FROM entrenador WHERE id_empleado = p_id_empleado) THEN
            UPDATE entrenador SET entrenador_especialidad = TRIM(p_especialidad), estado = 1 WHERE id_empleado = p_id_empleado;
        ELSE
            INSERT INTO entrenador (entrenador_especialidad, id_empleado, estado) VALUES (TRIM(p_especialidad), p_id_empleado, 1);
        END IF;
    END IF;

    IF p_usuario_nombre IS NOT NULL AND TRIM(p_usuario_nombre) <> '' THEN
        IF EXISTS (SELECT 1 FROM usuario WHERE id_empleado = p_id_empleado) THEN
            IF p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
                UPDATE usuario
                SET usuario_nombre = TRIM(p_usuario_nombre),
                    usuario_contrasena = p_usuario_contrasena,
                    estado = 1
                WHERE id_empleado = p_id_empleado;
            ELSE
                UPDATE usuario
                SET usuario_nombre = TRIM(p_usuario_nombre),
                    estado = 1
                WHERE id_empleado = p_id_empleado;
            END IF;
        ELSEIF p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
            INSERT INTO usuario (usuario_nombre, usuario_contrasena, id_empleado, estado)
            VALUES (TRIM(p_usuario_nombre), p_usuario_contrasena, p_id_empleado, 1);
        END IF;
    END IF;

    COMMIT;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_empleado_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_empleado_cambiar_estado`(
    IN p_id_empleado INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE empleado SET estado = p_estado WHERE id_empleado = p_id_empleado;
    UPDATE usuario SET estado = p_estado WHERE id_empleado = p_id_empleado;
    UPDATE entrenador SET estado = p_estado WHERE id_empleado = p_id_empleado;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_entrenador_listar_activos`;
DELIMITER $$
CREATE PROCEDURE `sp_entrenador_listar_activos`()
BEGIN
    SELECT
        en.id_entrenador,
        en.entrenador_especialidad,
        en.id_empleado,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_entrenador
    FROM entrenador en
    INNER JOIN empleado e ON en.id_empleado = e.id_empleado
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE en.estado = 1 AND e.estado = 1
    ORDER BY nombre_entrenador ASC;
END$$
DELIMITER ;

-- ============================================================================
-- SECCIÓN 10: HORARIOS DE CLASES E INSCRIPCIONES
-- ============================================================================

DROP PROCEDURE IF EXISTS `sp_horario_clase_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_horario_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        hc.id_horario_clase,
        hc.horario_clase_dia_semana,
        hc.horario_clase_hora_inicio,
        hc.horario_clase_hora_fin,
        hc.horario_clase_cupo_maximo,
        hc.id_entrenador,
        CONCAT(pe.persona_nombres, ' ', pe.persona_apellidos) AS nombre_entrenador,
        hc.id_clase,
        c.clase_nombre,
        (
            SELECT COUNT(*)
            FROM inscripcion_clase ic
            WHERE ic.id_horario_clase = hc.id_horario_clase AND ic.estado = 1
        ) AS inscritos_actuales,
        hc.estado
    FROM horario_clase hc
    INNER JOIN clase c ON hc.id_clase = c.id_clase
    INNER JOIN entrenador en ON hc.id_entrenador = en.id_entrenador
    INNER JOIN empleado e ON en.id_empleado = e.id_empleado
    INNER JOIN persona pe ON e.num_identidad = pe.num_identidad
    WHERE (p_incluir_inactivos = 1 OR hc.estado = 1)
    ORDER BY hc.id_horario_clase ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_horario_clase_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_horario_clase_insertar`(
    IN p_dia_semana VARCHAR(45),
    IN p_hora_inicio TIME,
    IN p_hora_fin TIME,
    IN p_cupo_maximo INT,
    IN p_id_entrenador INT,
    IN p_id_clase INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO horario_clase (
        horario_clase_dia_semana, horario_clase_hora_inicio, horario_clase_hora_fin,
        horario_clase_cupo_maximo, id_entrenador, id_clase, estado
    ) VALUES (
        TRIM(p_dia_semana), p_hora_inicio, p_hora_fin, p_cupo_maximo, p_id_entrenador, p_id_clase, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_horario_clase_actualizar`;
DELIMITER $$
CREATE PROCEDURE `sp_horario_clase_actualizar`(
    IN p_id_horario INT,
    IN p_dia_semana VARCHAR(45),
    IN p_hora_inicio TIME,
    IN p_hora_fin TIME,
    IN p_cupo_maximo INT,
    IN p_id_entrenador INT,
    IN p_id_clase INT
)
BEGIN
    UPDATE horario_clase
    SET horario_clase_dia_semana = TRIM(p_dia_semana),
        horario_clase_hora_inicio = p_hora_inicio,
        horario_clase_hora_fin = p_hora_fin,
        horario_clase_cupo_maximo = p_cupo_maximo,
        id_entrenador = p_id_entrenador,
        id_clase = p_id_clase
    WHERE id_horario_clase = p_id_horario;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_horario_clase_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_horario_clase_cambiar_estado`(
    IN p_id_horario INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE horario_clase SET estado = p_estado WHERE id_horario_clase = p_id_horario;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_inscripcion_clase_insertar`(
    IN p_id_horario_clase INT,
    IN p_id_socio INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE v_cupo INT DEFAULT 0;
    DECLARE v_inscritos INT DEFAULT 0;
    DECLARE v_dia VARCHAR(45);
    DECLARE v_inicio TIME;
    DECLARE v_fin TIME;
    DECLARE v_conflicto INT DEFAULT 0;

    SELECT horario_clase_cupo_maximo, horario_clase_dia_semana, horario_clase_hora_inicio, horario_clase_hora_fin
    INTO v_cupo, v_dia, v_inicio, v_fin
    FROM horario_clase
    WHERE id_horario_clase = p_id_horario_clase;

    SELECT COUNT(*) INTO v_conflicto
    FROM inscripcion_clase ic
    INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
    WHERE ic.id_socio = p_id_socio
      AND ic.estado = 1
      AND hc.estado = 1
      AND ic.id_horario_clase <> p_id_horario_clase
      AND hc.horario_clase_hora_inicio < v_fin
      AND hc.horario_clase_hora_fin > v_inicio;

    IF v_conflicto > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El socio ya está inscrito en otra clase en el mismo horario.';
    END IF;

    SELECT COUNT(*) INTO v_inscritos FROM inscripcion_clase WHERE id_horario_clase = p_id_horario_clase AND estado = 1;

    IF v_inscritos >= v_cupo THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cupo máximo alcanzado para este horario de clase';
    END IF;

    IF EXISTS (SELECT 1 FROM inscripcion_clase WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio) THEN
        UPDATE inscripcion_clase
        SET estado = 1, inscripcion_clase_fecha_inscripcion = CURDATE()
        WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio;
        SELECT id_inscripcion_clase INTO p_id_generado
        FROM inscripcion_clase
        WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio LIMIT 1;
    ELSE
        INSERT INTO inscripcion_clase (inscripcion_clase_fecha_inscripcion, id_horario_clase, id_socio, estado)
        VALUES (CURDATE(), p_id_horario_clase, p_id_socio, 1);
        SET p_id_generado = LAST_INSERT_ID();
    END IF;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_inscripcion_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        ic.id_inscripcion_clase,
        ic.inscripcion_clase_fecha_inscripcion,
        ic.id_horario_clase,
        CONCAT(c.clase_nombre, ' (', hc.horario_clase_dia_semana, ' ', TIME_FORMAT(hc.horario_clase_hora_inicio, '%H:%i'), ')') AS horario_desc,
        ic.id_socio,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        ic.estado
    FROM inscripcion_clase ic
    INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
    INNER JOIN clase c ON hc.id_clase = c.id_clase
    INNER JOIN socio s ON ic.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR ic.estado = 1)
    ORDER BY ic.id_inscripcion_clase ASC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_cambiar_estado`;
DELIMITER $$
CREATE PROCEDURE `sp_inscripcion_clase_cambiar_estado`(
    IN p_id_inscripcion INT,
    IN p_estado TINYINT
)
BEGIN
    DECLARE v_id_socio INT;
    DECLARE v_id_horario INT;
    DECLARE v_dia VARCHAR(45);
    DECLARE v_inicio TIME;
    DECLARE v_fin TIME;
    DECLARE v_conflicto INT DEFAULT 0;

    IF p_estado = 1 THEN
        SELECT ic.id_socio, ic.id_horario_clase, hc.horario_clase_dia_semana, hc.horario_clase_hora_inicio, hc.horario_clase_hora_fin
        INTO v_id_socio, v_id_horario, v_dia, v_inicio, v_fin
        FROM inscripcion_clase ic
        INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
        WHERE ic.id_inscripcion_clase = p_id_inscripcion
        LIMIT 1;

        SELECT COUNT(*) INTO v_conflicto
        FROM inscripcion_clase ic
        INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
        WHERE ic.id_socio = v_id_socio
          AND ic.estado = 1
          AND hc.estado = 1
          AND ic.id_horario_clase <> v_id_horario
          AND hc.horario_clase_hora_inicio < v_fin
          AND hc.horario_clase_hora_fin > v_inicio;

        IF v_conflicto > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede reactivar: el socio ya está inscrito en otra clase en el mismo horario.';
        END IF;
    END IF;

    UPDATE inscripcion_clase SET estado = p_estado WHERE id_inscripcion_clase = p_id_inscripcion;
END$$
DELIMITER ;
