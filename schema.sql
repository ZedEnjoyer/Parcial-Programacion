-- Active: 1771880232248@@192.168.1.7@3306
-- Script de creación de base de datos - Parqueadero ParkLibre
CREATE TABLE IF NOT EXISTS registros_parqueadero (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo VARCHAR(20) NOT NULL,
    identificador VARCHAR(15) NOT NULL,
    propietario VARCHAR(100) NOT NULL,
    fecha_ingreso VARCHAR(20) NOT NULL,
    fecha_salida VARCHAR(20),
    con_lavado INTEGER NOT NULL DEFAULT 0
);