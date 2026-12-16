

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
    codigo_lote VARCHAR(8) PRIMARY KEY,
    tipo_impresion ENUM('FDM', 'SLA', 'NYL') NOT NULL,
    nombre_proyecto VARCHAR(120) NOT NULL,
    peso_gramos DOUBLE NOT NULL,
    tiempo_horas DOUBLE NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'EN_COLA_REVISION',
    cliente_rut VARCHAR(12) NOT NULL,
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_rut)
    REFERENCES clientes(rut) ON UPDATE CASCADE ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS pedidos_fdm (
                                           codigo_lote VARCHAR(8) PRIMARY KEY,
    material ENUM('PLA', 'ABS', 'PETG') NOT NULL,
    porcentaje_relleno INT NOT NULL,
    CONSTRAINT fk_fdm_pedido FOREIGN KEY (codigo_lote)
    REFERENCES pedidos(codigo_lote) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS pedidos_sla (
                                           codigo_lote VARCHAR(8) PRIMARY KEY,
    resolucion_micras INT NOT NULL,
    tipo_resina ENUM('Estándar', 'Flexible', 'Dental') NOT NULL,
    CONSTRAINT fk_sla_pedido FOREIGN KEY (codigo_lote)
    REFERENCES pedidos(codigo_lote) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS pedidos_nylon (
                                             codigo_lote VARCHAR(8) PRIMARY KEY,
    resistencia_termica INT NOT NULL,
    refuerzo_fibra ENUM('Sin refuerzo', 'Fibra de carbono', 'Fibra de vidrio') NOT NULL,
    CONSTRAINT fk_nylon_pedido FOREIGN KEY (codigo_lote)
    REFERENCES pedidos(codigo_lote) ON DELETE CASCADE
    );
