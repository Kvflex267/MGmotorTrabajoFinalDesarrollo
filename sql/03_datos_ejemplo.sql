-- ============================================================
-- MG Motor - Paso 3 (OPCIONAL): datos de ejemplo para probar la aplicación
-- Precios ilustrativos, no corresponden a una lista de precios oficial.
-- Los RUT de ejemplo son ficticios.
-- ============================================================
USE mg_motor_db;

INSERT INTO VEHICULO (codigo_unidad, vin, modelo, anio, color, precio_base, estado, id_tipo, carroceria, transmision, rendimiento, traccion, maletero_litros, filas_asientos, autonomia_km, bateria_kwh, tipo_cargador) VALUES
('MG-001', 'LSJA24U65PN104829', 'MG3', 2026, 'Blanco', 9990000, 'DISPONIBLE', 1, 'Hatchback', 'AUTOMATICA', 16.5, NULL, NULL, NULL, NULL, NULL, NULL),
('MG-002', 'LSJXK2DEG0D9PCF43', 'MG3', 2026, 'Rojo', 9690000, 'DISPONIBLE', 1, 'Hatchback', 'MANUAL', 17.2, NULL, NULL, NULL, NULL, NULL, NULL),
('MG-003', 'LSJESF4DHRD2DRCJV', 'MG5', 2026, 'Gris', 12490000, 'DISPONIBLE', 1, 'Sedán', 'AUTOMATICA', 15.1, NULL, NULL, NULL, NULL, NULL, NULL),
('MG-004', 'LSJ3KHWMGN0GEDP84', 'MG GT', 2026, 'Negro', 14990000, 'RESERVADO', 1, 'Sedán', 'AUTOMATICA', 14.2, NULL, NULL, NULL, NULL, NULL, NULL),
('MG-101', 'LSJX660WSMSFW8Y5V', 'MG ZS', 2026, 'Azul', 15990000, 'DISPONIBLE', 2, NULL, NULL, NULL, '4x2', 448, 2, NULL, NULL, NULL),
('MG-102', 'LSJEH93LYK83CEXYZ', 'MG ZS', 2026, 'Blanco', 17490000, 'DISPONIBLE', 2, NULL, NULL, NULL, 'AWD', 448, 2, NULL, NULL, NULL),
('MG-103', 'LSJ86EFU7EDW5V1ZB', 'MG HS', 2026, 'Gris', 19990000, 'DISPONIBLE', 2, NULL, NULL, NULL, 'AWD', 507, 3, NULL, NULL, NULL),
('MG-104', 'LSJ6ZLH8DPVJS228F', 'MG RX5', 2025, 'Negro', 21490000, 'DISPONIBLE', 2, NULL, NULL, NULL, 'AWD', 579, 3, NULL, NULL, NULL),
('MG-201', 'LSJL52UJ4U3Z1RKFM', 'MG4', 2026, 'Verde', 21990000, 'DISPONIBLE', 3, NULL, NULL, NULL, NULL, NULL, NULL, 450, 64.0, 'CCS2'),
('MG-202', 'LSJKRRA8MTVAK30XJ', 'MG4', 2026, 'Blanco', 19990000, 'DISPONIBLE', 3, NULL, NULL, NULL, NULL, NULL, NULL, 350, 51.0, 'CCS2'),
('MG-203', 'LSJ9D62222G72DNEP', 'Marvel R', 2026, 'Gris', 29990000, 'DISPONIBLE', 3, NULL, NULL, NULL, NULL, NULL, NULL, 402, 70.0, 'CCS2');

INSERT INTO CLIENTE (rut, nombre, correo, telefono) VALUES
('15234871-1', 'Camila Rojas Soto', 'camila.rojas@example.cl', '+56912345678'),
('17890123-0', 'Matías Fuentes Díaz', 'matias.fuentes@example.cl', '+56987654321'),
('12456789-0', 'Valentina Pizarro Núñez', 'valentina.pizarro@example.cl', '+56955512345');
