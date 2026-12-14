ALTER TABLE agEmpresas
    ADD COLUMN huellaClaveApi CHAR(64) NULL AFTER tokenPedidos,
    ADD UNIQUE KEY ukAgEmpresasClaveApi (huellaClaveApi);

ALTER TABLE agMesas
    ADD COLUMN codigoExterno VARCHAR(30) NULL AFTER idEmpresa,
    ADD COLUMN ubicacion VARCHAR(100) NULL AFTER nombre,
    ADD UNIQUE KEY ukAgMesasCodigo (idEmpresa, codigoExterno);

ALTER TABLE agMesas
    DROP INDEX ukAgMesasNombre;

ALTER TABLE agPedidos
    ADD COLUMN tokenSeguimiento CHAR(32) NOT NULL AFTER idMesa,
    ADD COLUMN origen VARCHAR(64) NULL AFTER observaciones,
    ADD UNIQUE KEY ukAgPedidosToken (tokenSeguimiento);
