CREATE USER IF NOT EXISTS 'agendaya'@'%' IDENTIFIED BY <<CLAVE_REAL_AQUI>> REQUIRE SSL;

GRANT SELECT ON HSPagos.bdClientes TO 'agendaya'@'%';
GRANT SELECT ON HSPagos.bdPagos TO 'agendaya'@'%';

GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agEmpresas TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agMesas TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agProductosMenu TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agPedidos TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agPedidosDetalle TO 'agendaya'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON HSPagos.agEventos TO 'agendaya'@'%';
