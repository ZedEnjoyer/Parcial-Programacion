CREATE DATABASE IF NOT EXISTS parklibre_db;
USE parklibre_db;

CREATE TABLE IF NOT EXISTS registros_parqueadero (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tipo VARCHAR(20) NOT NULL,
    identificador VARCHAR(15) NOT NULL,
    propietario VARCHAR(100) NOT NULL,
    fecha_ingreso VARCHAR(20) NOT NULL,
    fecha_salida VARCHAR(20),
    con_lavado TINYINT(1) NOT NULL DEFAULT 0
);