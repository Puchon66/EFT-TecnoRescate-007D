CREATE DATABASE IF NOT EXISTS tecnorescate_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tecnorescate_db;

CREATE TABLE IF NOT EXISTS solicitantes (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS ordenes_recuperacion (
    codigo VARCHAR(20) PRIMARY KEY,
    descripcion VARCHAR(255) NOT NULL,
    cantidad_equipos INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    codigo_solicitante VARCHAR(20) NOT NULL,
    gigabytes INT NULL,
    prioridad VARCHAR(30) NULL,
    medio VARCHAR(50) NULL,
    entrega VARCHAR(50) NULL,
    CONSTRAINT fk_orden_solicitante FOREIGN KEY (codigo_solicitante)
        REFERENCES solicitantes(codigo)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT IGNORE INTO solicitantes (codigo, nombre, correo) VALUES
('ENT-0001', 'Camila Soto', 'camila.soto@empresa.cl'),
('ENT-0002', 'Matias Rojas', 'matias.rojas@empresa.cl');
