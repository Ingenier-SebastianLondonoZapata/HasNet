CREATE TABLE IF NOT EXISTS agUsuarios (
    idUsuario BIGINT NOT NULL AUTO_INCREMENT,
    idEmpresa BIGINT NOT NULL,
    usuario VARCHAR(60) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    hashClave VARCHAR(255) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    intentosFallidos INT NOT NULL DEFAULT 0,
    bloqueadoHasta DATETIME NULL,
    ultimoIngreso DATETIME NULL,
    fechaCreacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idUsuario),
    UNIQUE KEY ukAgUsuariosUsuario (usuario),
    KEY ixAgUsuariosEmpresa (idEmpresa),
    CONSTRAINT fkAgUsuariosEmpresa FOREIGN KEY (idEmpresa) REFERENCES agEmpresas (idEmpresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agSesiones (
    huella CHAR(64) NOT NULL,
    idUsuario BIGINT NOT NULL,
    fechaCreacion DATETIME NOT NULL,
    expira DATETIME NOT NULL,
    PRIMARY KEY (huella),
    KEY ixAgSesionesUsuario (idUsuario),
    KEY ixAgSesionesExpira (expira),
    CONSTRAINT fkAgSesionesUsuario FOREIGN KEY (idUsuario) REFERENCES agUsuarios (idUsuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agUsuarios TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agSesiones TO 'agendaya'@'%';
