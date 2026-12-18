-- ============================================================
-- MG Motor - Paso 2: DDL del modelo físico relacional (3FN)
-- ============================================================
USE mg_motor_db;

CREATE TABLE TIPO_VEHICULO (
    id_tipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre_tipo VARCHAR(30) NOT NULL UNIQUE
);

INSERT INTO TIPO_VEHICULO (id_tipo, nombre_tipo) VALUES
(1, 'SEDAN_HATCHBACK'), (2, 'SUV'), (3, 'ELECTRICO');

CREATE TABLE VEHICULO (
    codigo_unidad VARCHAR(10) PRIMARY KEY,
    vin VARCHAR(17) NOT NULL UNIQUE,
    modelo VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    color VARCHAR(30) NOT NULL,
    precio_base DECIMAL(12,2) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    id_tipo INT NOT NULL,
    carroceria VARCHAR(30) NULL,
    transmision VARCHAR(20) NULL,
    rendimiento DECIMAL(5,2) NULL,
    traccion VARCHAR(10) NULL,
    maletero_litros INT NULL,
    filas_asientos INT NULL,
    autonomia_km INT NULL,
    bateria_kwh DECIMAL(5,2) NULL,
    tipo_cargador VARCHAR(30) NULL,
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES TIPO_VEHICULO(id_tipo)
);

CREATE TABLE CLIENTE (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE VENTA (
    codigo_venta VARCHAR(20) PRIMARY KEY,
    fecha_venta DATE NOT NULL,
    medio_pago VARCHAR(30) NOT NULL,
    monto_final DECIMAL(12,2) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    codigo_unidad VARCHAR(10) NOT NULL,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente) REFERENCES CLIENTE(rut),
    CONSTRAINT fk_venta_vehiculo FOREIGN KEY (codigo_unidad) REFERENCES VEHICULO(codigo_unidad)
);
