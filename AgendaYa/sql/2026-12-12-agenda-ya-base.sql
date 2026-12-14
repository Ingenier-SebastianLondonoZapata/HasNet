CREATE TABLE IF NOT EXISTS agEmpresas (
    idEmpresa BIGINT NOT NULL AUTO_INCREMENT,
    idCliente VARCHAR(50) NOT NULL,
    nit VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    slug VARCHAR(80) NOT NULL,
    tokenPedidos CHAR(32) NOT NULL,
    usaHasNet TINYINT(1) NOT NULL DEFAULT 0,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    fechaCreacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idEmpresa),
    UNIQUE KEY ukAgEmpresasClienteNit (idCliente, nit),
    UNIQUE KEY ukAgEmpresasSlug (slug),
    UNIQUE KEY ukAgEmpresasToken (tokenPedidos),
    CONSTRAINT fkAgEmpresasCliente FOREIGN KEY (idCliente) REFERENCES bdClientes (idCliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agMesas (
    idMesa BIGINT NOT NULL AUTO_INCREMENT,
    idEmpresa BIGINT NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    token CHAR(32) NOT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    fechaCreacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idMesa),
    UNIQUE KEY ukAgMesasToken (token),
    UNIQUE KEY ukAgMesasNombre (idEmpresa, nombre),
    CONSTRAINT fkAgMesasEmpresa FOREIGN KEY (idEmpresa) REFERENCES agEmpresas (idEmpresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agProductosMenu (
    idProductoMenu BIGINT NOT NULL AUTO_INCREMENT,
    idEmpresa BIGINT NOT NULL,
    codigo VARCHAR(60) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500) NULL,
    categoria VARCHAR(80) NOT NULL DEFAULT 'GENERAL',
    precio DECIMAL(14,2) NOT NULL,
    imagenUrl VARCHAR(500) NULL,
    disponible TINYINT(1) NOT NULL DEFAULT 1,
    orden INT NOT NULL DEFAULT 0,
    fechaActualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (idProductoMenu),
    UNIQUE KEY ukAgProductosMenuCodigo (idEmpresa, codigo),
    KEY ixAgProductosMenuCategoria (idEmpresa, categoria, orden),
    CONSTRAINT fkAgProductosMenuEmpresa FOREIGN KEY (idEmpresa) REFERENCES agEmpresas (idEmpresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agPedidos (
    idPedido BIGINT NOT NULL AUTO_INCREMENT,
    idEmpresa BIGINT NOT NULL,
    idMesa BIGINT NULL,
    tipo VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'POR_CONFIRMAR',
    nombreCliente VARCHAR(150) NULL,
    telefonoCliente VARCHAR(30) NULL,
    observaciones VARCHAR(500) NULL,
    total DECIMAL(14,2) NOT NULL,
    fechaCreacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fechaActualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (idPedido),
    KEY ixAgPedidosEstado (idEmpresa, estado, fechaCreacion),
    CONSTRAINT fkAgPedidosEmpresa FOREIGN KEY (idEmpresa) REFERENCES agEmpresas (idEmpresa),
    CONSTRAINT fkAgPedidosMesa FOREIGN KEY (idMesa) REFERENCES agMesas (idMesa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agPedidosDetalle (
    idDetalle BIGINT NOT NULL AUTO_INCREMENT,
    idPedido BIGINT NOT NULL,
    idProductoMenu BIGINT NOT NULL,
    codigo VARCHAR(60) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL,
    precioUnitario DECIMAL(14,2) NOT NULL,
    observacion VARCHAR(250) NULL,
    PRIMARY KEY (idDetalle),
    KEY ixAgPedidosDetallePedido (idPedido),
    CONSTRAINT fkAgPedidosDetallePedido FOREIGN KEY (idPedido) REFERENCES agPedidos (idPedido),
    CONSTRAINT fkAgPedidosDetalleProducto FOREIGN KEY (idProductoMenu) REFERENCES agProductosMenu (idProductoMenu)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS agEventos (
    idEvento BIGINT NOT NULL AUTO_INCREMENT,
    idEmpresa BIGINT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    idReferencia BIGINT NOT NULL,
    datos JSON NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fechaCreacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fechaEntrega DATETIME NULL,
    PRIMARY KEY (idEvento),
    KEY ixAgEventosPendientes (idEmpresa, estado, idEvento),
    CONSTRAINT fkAgEventosEmpresa FOREIGN KEY (idEmpresa) REFERENCES agEmpresas (idEmpresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
