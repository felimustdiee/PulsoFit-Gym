-- Script de creacion de base de datos PulsoFit Gym
CREATE DATABASE IF NOT EXISTS pulsofit_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pulsofit_db;

CREATE TABLE IF NOT EXISTS socios (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS membresias (
    codigo VARCHAR(6) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    sede VARCHAR(20) NOT NULL,
    fecha_inicio DATE NOT NULL,
    duracion_meses INT NOT NULL,
    estado VARCHAR(25) NOT NULL,
    rut_socio VARCHAR(12) NOT NULL,

    horario_acceso VARCHAR(20) NULL,
    clases_grupales INT NULL,

    sesiones_entrenador INT NULL,
    casillero_personal BOOLEAN NULL,

    cantidad_integrantes INT NULL,
    sala_juegos BOOLEAN NULL,

    CONSTRAINT fk_membresia_socio
        FOREIGN KEY (rut_socio) REFERENCES socios(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

INSERT INTO socios (rut, nombre_completo, telefono, correo) VALUES
('18456789-2', 'Camila Rojas Soto', '987654321', 'camila.rojas@correo.cl'),
('19234567-K', 'Matías Vega Paredes', '912345678', 'matias.vega@correo.cl'),
('17654321-5', 'Valentina Muñoz Díaz', '956781234', 'valentina.munoz@correo.cl');

INSERT INTO membresias (
    codigo, tipo, sede, fecha_inicio, duracion_meses, estado, rut_socio,
    horario_acceso, clases_grupales, sesiones_entrenador, casillero_personal,
    cantidad_integrantes, sala_juegos
) VALUES
('B-0457', 'BASICA', 'Norte', '2026-12-01', 3, 'Activa', '18456789-2', 'Mañana', 4, NULL, NULL, NULL, NULL),
('P-0123', 'PREMIUM', 'Centro', '2026-12-05', 6, 'Pendiente de pago', '19234567-K', NULL, NULL, 4, TRUE, NULL, NULL),
('F-0088', 'FAMILIAR', 'Sur', '2026-11-15', 12, 'Activa', '17654321-5', NULL, NULL, NULL, NULL, 3, TRUE);
