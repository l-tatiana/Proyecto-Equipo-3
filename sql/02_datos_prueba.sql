-- ============================================================================
-- INFINITY GYM - Datos Iniciales de Prueba (Seed Idempotente)
-- Base de datos: proyecto_gimnasio_bd
-- Usuario administrador inicial:
--   Usuario:    admin
--   Contraseña: admin123  (almacenada en SHA-256 compatible con PasswordUtil)
-- ============================================================================

USE `proyecto_gimnasio_bd`;

-- 1. Catálogo Sexo
INSERT IGNORE INTO sexo (sexo_desc, estado) VALUES
('Masculino', 1),
('Femenino', 1);

-- 2. Catálogo Rol
INSERT IGNORE INTO rol (rol_desc, estado) VALUES
('Administrador', 1),
('Recepcionista', 1),
('Entrenador', 1),
('Vendedor', 1);

-- 3. Catálogo Método de Pago
INSERT IGNORE INTO metodo_pago (metodo_pago_desc, estado) VALUES
('Efectivo', 1),
('Tarjeta', 1),
('Transferencia', 1);

-- 4. Catálogo Tipo de Membresía
INSERT INTO tipo_membresia (tipo_membresia_desc, tipo_membresia_duracion_dias, tipo_membresia_precio, tipo_membresia_descuento, estado)
SELECT * FROM (
    SELECT 'Mensual Básica' AS d, 30 AS dur, 35.00 AS pre, 0.00 AS des, 1 AS est
    UNION ALL SELECT 'Mensual VIP Infinity', 30, 60.00, 5.00, 1
    UNION ALL SELECT 'Trimestral Pro', 90, 150.00, 15.00, 1
    UNION ALL SELECT 'Anual Elite', 365, 520.00, 50.00, 1
) tmp
WHERE NOT EXISTS (SELECT 1 FROM tipo_membresia LIMIT 1);

-- 5. Catálogo Categoría de Producto
INSERT IGNORE INTO categoria_producto (categoria_producto_nombre, estado) VALUES
('Suplementos', 1),
('Bebidas Energéticas', 1),
('Accesorios Fitness', 1),
('Ropa Deportiva', 1);

-- 6. Catálogo Clases
INSERT IGNORE INTO clase (clase_nombre, clase_descripcion, clase_duracion_min, estado) VALUES
('CrossFit Pro', 'Entrenamiento funcional de alta intensidad', 60, 1),
('Spinning Neon', 'Ciclismo indoor de alto rendimiento cardiovascular', 45, 1),
('Yoga Flow', 'Flexibilidad, respiración y equilibrio muscular', 50, 1),
('Boxeo Fit', 'Acondicionamiento físico con técnicas de boxeo', 60, 1);

-- 7. Persona y Empleado Administrador + Usuario admin (clave: admin123)
INSERT IGNORE INTO persona (
    num_identidad, persona_nombres, persona_apellidos,
    persona_fecha_nacimiento, persona_telefono, persona_correo, id_sexo, estado
) VALUES
('0801-1995-00001', 'Joshua', 'Amador', '1995-05-15', '9999-0001', 'admin@infinitygym.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Masculino' LIMIT 1), 1),
('0801-1996-00002', 'Diego', 'Ramírez', '1996-08-20', '9999-0002', 'diego.coach@infinitygym.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Masculino' LIMIT 1), 1),
('0801-1998-00101', 'Sofía', 'Alvarenga', '1998-03-12', '8888-1001', 'sofia.alvarenga@mail.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Femenino' LIMIT 1), 1),
('0801-1994-00102', 'Carlos', 'Mendoza', '1994-11-04', '8888-1002', 'carlos.mendoza@mail.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Masculino' LIMIT 1), 1),
('0801-2000-00103', 'Valentina', 'Ruiz', '2000-07-22', '8888-1003', 'valentina.ruiz@mail.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Femenino' LIMIT 1), 1),
('0801-1997-00104', 'Mateo', 'Hernández', '1997-01-30', '8888-1004', 'mateo.hernandez@mail.com',
 (SELECT id_sexo FROM sexo WHERE sexo_desc = 'Masculino' LIMIT 1), 1);

INSERT IGNORE INTO empleado (empleado_fecha_contratacion, id_rol, num_identidad, estado) VALUES
(NOW(), (SELECT id_rol FROM rol WHERE rol_desc = 'Administrador' LIMIT 1), '0801-1995-00001', 1),
(NOW(), (SELECT id_rol FROM rol WHERE rol_desc = 'Entrenador' LIMIT 1), '0801-1996-00002', 1);

INSERT IGNORE INTO entrenador (entrenador_especialidad, id_empleado, estado)
SELECT 'Entrenamiento Funcional y Fuerza', id_empleado, 1
FROM empleado WHERE num_identidad = '0801-1996-00002' LIMIT 1;

-- Contraseña de 'admin': admin123 (SHA-256 hex: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9)
INSERT IGNORE INTO usuario (usuario_nombre, usuario_contrasena, id_empleado, estado)
SELECT 'admin', 'sha256:240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', id_empleado, 1
FROM empleado WHERE num_identidad = '0801-1995-00001' LIMIT 1;

-- 8. Socios de muestra distribuidos en últimos meses para poblar el gráfico
INSERT IGNORE INTO socio (socio_fecha_registro, num_identidad, estado) VALUES
(DATE_SUB(NOW(), INTERVAL 4 MONTH), '0801-1998-00101', 1),
(DATE_SUB(NOW(), INTERVAL 2 MONTH), '0801-1994-00102', 1),
(DATE_SUB(NOW(), INTERVAL 1 MONTH), '0801-2000-00103', 1),
(NOW(), '0801-1997-00104', 1);

INSERT IGNORE INTO historial_medico (historial_tipo_sangre, historial_alergias, historial_lesiones, id_socio, estado)
SELECT 'O+', 'Ninguna', 'Ninguna', id_socio, 1 FROM socio WHERE num_identidad = '0801-1998-00101' LIMIT 1;

-- 9. Membresías y pagos de muestra (solo si no hay registros previos)
INSERT INTO plan_membresia (id_tipo_membresia, membresia_fecha_inicio, membresia_fecha_fin, id_socio, estado)
SELECT
    (SELECT id_tipo_membresia FROM tipo_membresia WHERE tipo_membresia_desc = 'Mensual VIP Infinity' LIMIT 1),
    DATE_SUB(CURDATE(), INTERVAL 10 DAY),
    DATE_ADD(CURDATE(), INTERVAL 20 DAY),
    (SELECT id_socio FROM socio WHERE num_identidad = '0801-1998-00101' LIMIT 1),
    1
WHERE NOT EXISTS (SELECT 1 FROM plan_membresia LIMIT 1);

INSERT INTO plan_membresia (id_tipo_membresia, membresia_fecha_inicio, membresia_fecha_fin, id_socio, estado)
SELECT
    (SELECT id_tipo_membresia FROM tipo_membresia WHERE tipo_membresia_desc = 'Mensual Básica' LIMIT 1),
    DATE_SUB(CURDATE(), INTERVAL 26 DAY),
    DATE_ADD(CURDATE(), INTERVAL 4 DAY),
    (SELECT id_socio FROM socio WHERE num_identidad = '0801-2000-00103' LIMIT 1),
    1
WHERE (SELECT COUNT(*) FROM plan_membresia) = 1;

INSERT INTO pago_membresia (pago_membresia_monto, pago_membresia_fecha_pago, pago_membresia_periodo_pago, id_metodo_pago, id_membresia, estado)
SELECT
    55.00,
    NOW(),
    1,
    (SELECT id_metodo_pago FROM metodo_pago WHERE metodo_pago_desc = 'Tarjeta' LIMIT 1),
    (SELECT MIN(id_membresia) FROM plan_membresia),
    1
WHERE NOT EXISTS (SELECT 1 FROM pago_membresia LIMIT 1);

-- 10. Productos e inventario de muestra
INSERT IGNORE INTO producto (producto_codigo, producto_nombre, producto_precio, id_categoria_producto, estado) VALUES
('SUP-001', 'Proteína Whey 2lb', 45.00, (SELECT id_categoria_producto FROM categoria_producto WHERE categoria_producto_nombre = 'Suplementos' LIMIT 1), 1),
('BEB-001', 'Bebida Isotónica 600ml', 2.50, (SELECT id_categoria_producto FROM categoria_producto WHERE categoria_producto_nombre = 'Bebidas Energéticas' LIMIT 1), 1),
('ACC-001', 'Guantes Gimnasio Pro', 18.00, (SELECT id_categoria_producto FROM categoria_producto WHERE categoria_producto_nombre = 'Accesorios Fitness' LIMIT 1), 1);

INSERT IGNORE INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
SELECT 25, 5, id_producto FROM producto WHERE producto_codigo = 'SUP-001';
INSERT IGNORE INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
SELECT 40, 10, id_producto FROM producto WHERE producto_codigo = 'BEB-001';
INSERT IGNORE INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
SELECT 4, 5, id_producto FROM producto WHERE producto_codigo = 'ACC-001';

-- 11. Accesos de muestra para el Dashboard
INSERT INTO acceso (acceso_fecha_hora, acceso_resultado, acceso_motivo, id_socio)
SELECT NOW(), 'Permitido', 'Membresía vigente', id_socio
FROM socio WHERE num_identidad = '0801-1998-00101'
  AND NOT EXISTS (SELECT 1 FROM acceso LIMIT 1)
LIMIT 1;

INSERT INTO acceso (acceso_fecha_hora, acceso_resultado, acceso_motivo, id_socio)
SELECT DATE_SUB(NOW(), INTERVAL 25 MINUTE), 'Denegado', 'Membresía vencida o inexistente', id_socio
FROM socio WHERE num_identidad = '0801-1994-00102'
  AND (SELECT COUNT(*) FROM acceso) = 1
LIMIT 1;

INSERT INTO acceso (acceso_fecha_hora, acceso_resultado, acceso_motivo, id_socio)
SELECT DATE_SUB(NOW(), INTERVAL 50 MINUTE), 'Permitido', 'Membresía vigente', id_socio
FROM socio WHERE num_identidad = '0801-2000-00103'
  AND (SELECT COUNT(*) FROM acceso) = 2
LIMIT 1;
