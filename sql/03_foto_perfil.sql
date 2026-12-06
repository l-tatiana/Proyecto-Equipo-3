-- ============================================================================
-- INFINITY GYM - Migración Aditiva: Fotografía de Perfil (Socios / Personal)
-- Base de datos: proyecto_gimnasio_bd (MySQL 8+ / Puerto 3306)
-- Archivo: sql/03_foto_perfil.sql
-- Descripción:
--   1. Agrega de forma idempotente la columna 'persona_foto' (VARCHAR(255) NULL)
--      a la tabla 'persona', compartida por socios, empleados y usuarios.
--   2. Crea procedimientos almacenados dedicados para leer y actualizar la foto
--      sin modificar ni romper la firma de ningún SP existente en
--      sql/01_procedimientos_almacenados.sql.
-- ============================================================================

USE `proyecto_gimnasio_bd`;

-- ============================================================================
-- SECCIÓN 1: Asegurar columna 'persona_foto' en tabla 'persona' (idempotente)
-- ============================================================================
DROP PROCEDURE IF EXISTS `sp_intern_asegurar_persona_foto`;
DELIMITER $$
CREATE PROCEDURE `sp_intern_asegurar_persona_foto`()
BEGIN
    DECLARE v_existe INT DEFAULT 0;
    SELECT COUNT(*) INTO v_existe
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'persona'
      AND COLUMN_NAME = 'persona_foto';

    IF v_existe = 0 THEN
        ALTER TABLE `persona`
            ADD COLUMN `persona_foto` VARCHAR(255) NULL DEFAULT NULL AFTER `persona_correo`;
    END IF;
END$$
DELIMITER ;

CALL `sp_intern_asegurar_persona_foto`();
DROP PROCEDURE IF EXISTS `sp_intern_asegurar_persona_foto`;

-- ============================================================================
-- SECCIÓN 2: PROCEDIMIENTOS ALMACENADOS PARA FOTO DE PERFIL
-- ============================================================================

-- Actualiza o limpia (si viene vacío/NULL) la ruta/nombre de foto de una persona
DROP PROCEDURE IF EXISTS `sp_persona_actualizar_foto`;
DELIMITER $$
CREATE PROCEDURE `sp_persona_actualizar_foto`(
    IN p_num_identidad VARCHAR(15),
    IN p_foto_path VARCHAR(255)
)
BEGIN
    UPDATE persona
    SET persona_foto = NULLIF(TRIM(p_foto_path), '')
    WHERE num_identidad = TRIM(p_num_identidad);
END$$
DELIMITER ;

-- Obtiene la ruta/nombre de foto de una persona por número de identidad
DROP PROCEDURE IF EXISTS `sp_persona_obtener_foto`;
DELIMITER $$
CREATE PROCEDURE `sp_persona_obtener_foto`(
    IN p_num_identidad VARCHAR(15)
)
BEGIN
    SELECT num_identidad, persona_foto
    FROM persona
    WHERE num_identidad = TRIM(p_num_identidad)
    LIMIT 1;
END$$
DELIMITER ;

-- Obtiene identidad y foto a partir de id_empleado (usado en autenticación y TopBar)
DROP PROCEDURE IF EXISTS `sp_empleado_obtener_foto`;
DELIMITER $$
CREATE PROCEDURE `sp_empleado_obtener_foto`(
    IN p_id_empleado INT
)
BEGIN
    SELECT e.num_identidad, p.persona_foto
    FROM empleado e
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE e.id_empleado = p_id_empleado
    LIMIT 1;
END$$
DELIMITER ;

-- Lista todas las personas que tienen foto registrada (evita consultas N+1 en tablas)
DROP PROCEDURE IF EXISTS `sp_persona_listar_fotos`;
DELIMITER $$
CREATE PROCEDURE `sp_persona_listar_fotos`()
BEGIN
    SELECT num_identidad, persona_foto
    FROM persona
    WHERE persona_foto IS NOT NULL
      AND TRIM(persona_foto) <> '';
END$$
DELIMITER ;
