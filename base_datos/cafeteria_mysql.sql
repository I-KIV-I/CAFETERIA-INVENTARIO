CREATE DATABASE IF NOT EXISTS cafeteria;

USE cafeteria;

CREATE TABLE IF NOT EXISTS producto (
                                        id_producto INT AUTO_INCREMENT PRIMARY KEY,
                                        nombre VARCHAR(60) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    fecha_elaboracion DATE NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad >= 0),
    consumo_mensual INT NOT NULL CHECK (consumo_mensual >= 0),
    tipo VARCHAR(15) NOT NULL CHECK (tipo IN ('Liquido', 'Congelado'))
    );

CREATE TABLE IF NOT EXISTS liquido (
                                       id_producto INT PRIMARY KEY,
                                       con_gas BOOLEAN NOT NULL,
                                       CONSTRAINT fk_liquido_producto
                                       FOREIGN KEY (id_producto)
    REFERENCES producto(id_producto)
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS congelado (
                                         id_producto INT PRIMARY KEY,
                                         origen VARCHAR(50) NOT NULL,
    CONSTRAINT fk_congelado_producto
    FOREIGN KEY (id_producto)
    REFERENCES producto(id_producto)
    ON DELETE CASCADE
    );
