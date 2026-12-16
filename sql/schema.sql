CREATE DATABASE IF NOT EXISTS InmobiliariaCalli
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE InmobiliariaCalli;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(30) NULL,
    rol_usuario VARCHAR(40) NOT NULL DEFAULT 'Arrendatario',
    identificacion VARCHAR(80) NULL,
    contrasenia VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tipo_publicacion (
    id_tipo_publicacion INT PRIMARY KEY,
    descripcion VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO tipo_publicacion (id_tipo_publicacion, descripcion) VALUES
(1, 'Venta'),
(2, 'Renta');

CREATE TABLE IF NOT EXISTS vivienda (
    id_vivienda INT AUTO_INCREMENT PRIMARY KEY,
    direccion VARCHAR(255) NOT NULL,
    colonia VARCHAR(100) NOT NULL DEFAULT 'Centro',
    codigo_postal VARCHAR(10) NOT NULL DEFAULT '62000',
    precio DECIMAL(12, 2) NOT NULL,
    metros_cuadrados DECIMAL(10, 2) NOT NULL,
    habitaciones INT NOT NULL DEFAULT 1,
    banios INT NOT NULL DEFAULT 1,
    descripcion TEXT NULL,
    id_usuario INT NOT NULL,
    id_tipo_publicacion INT NOT NULL,
    tipo_propiedad VARCHAR(50) NOT NULL DEFAULT 'Casa',
    CONSTRAINT fk_vivienda_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_vivienda_tipo_publicacion
        FOREIGN KEY (id_tipo_publicacion) REFERENCES tipo_publicacion(id_tipo_publicacion)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS oferta (
    id_oferta INT AUTO_INCREMENT PRIMARY KEY,
    mensaje_oferta TEXT NOT NULL,
    fecha_oferta DATE NOT NULL,
    estado_oferta VARCHAR(40) NOT NULL DEFAULT 'Pendiente',
    id_usuario INT NOT NULL,
    id_vivienda INT NOT NULL,
    CONSTRAINT fk_oferta_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_oferta_vivienda
        FOREIGN KEY (id_vivienda) REFERENCES vivienda(id_vivienda)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
