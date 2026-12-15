

CREATE DATABASE IF NOT EXISTS printlab_3d
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE printlab_3d;

CREATE TABLE IF NOT EXISTS clientes (
    rut VARCHAR(20) NOT NULL PRIMARY KEY,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono INT NOT NULL,
    correo VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS pedidos (
    codigo_lote VARCHAR(10) NOT NULL PRIMARY KEY,
    tipo_impresion VARCHAR(20) NOT NULL,
    nombre_proyecto VARCHAR(120) NOT NULL,
    rut_cliente VARCHAR(20) NOT NULL,
    peso_gramos DOUBLE NOT NULL,
    tiempo_horas DOUBLE NOT NULL,
    variante_principal VARCHAR(40) NOT NULL,
    parametro_extra DOUBLE NOT NULL,
    estado_impresion VARCHAR(40) NOT NULL DEFAULT 'En cola de revisión',
    costo_total DOUBLE NOT NULL DEFAULT 0,
    CONSTRAINT fk_pedidos_cliente
        FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);