CREATE DATABASE IF NOT EXISTS puntopixel CHARACTER SET utf8mb4;
USE puntopixel;

CREATE TABLE IF NOT EXISTS sesion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    tipo ENUM('GAMER','OFICINA','CONSOLA') NOT NULL,
    horas INT NOT NULL CHECK (horas BETWEEN 1 AND 6),
    cupon BOOLEAN NOT NULL,
    estado ENUM('REGISTRADA','EN_USO','FINALIZADA') NOT NULL,
    gama ENUM('CLASICA','PRO'),
    audifonos BOOLEAN,
    paginas_bn INT CHECK (paginas_bn BETWEEN 0 AND 100),
    paginas_color INT CHECK (paginas_color BETWEEN 0 AND 50),
    consola ENUM('PLAYSTATION','XBOX'),
    controles INT CHECK (controles BETWEEN 1 AND 4),
    CHECK (codigo REGEXP '^SES-[0-9]{4}$'),
    CHECK ((tipo='GAMER' AND gama IS NOT NULL AND audifonos IS NOT NULL)
        OR (tipo='OFICINA' AND paginas_bn IS NOT NULL AND paginas_color IS NOT NULL)
        OR (tipo='CONSOLA' AND consola IS NOT NULL AND controles IS NOT NULL))
);
