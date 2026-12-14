package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioPedidos;
import com.hasnet.agendaya.dominio.restaurante.EstadoPedido;
import com.hasnet.agendaya.dominio.restaurante.LineaPedido;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import com.hasnet.agendaya.dominio.restaurante.TipoPedido;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioPedidosMySql implements RepositorioPedidos {

    private static final String COLUMNAS = """
            SELECT p.idPedido, p.idEmpresa, p.idMesa, m.codigoExterno AS codigoMesa, m.nombre AS nombreMesa, p.tipo, p.estado, p.nombreCliente,
                   p.telefonoCliente, p.observaciones, p.total, p.tokenSeguimiento, p.fechaCreacion
            FROM agPedidos p
            LEFT JOIN agMesas m ON m.idMesa = p.idMesa
            """;

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate plantilla;

    public RepositorioPedidosMySql(JdbcClient jdbc, NamedParameterJdbcTemplate plantilla) {
        this.jdbc = jdbc;
        this.plantilla = plantilla;
    }

    @Override
    public long guardar(Pedido pedido) {
        KeyHolder llave = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO agPedidos (idEmpresa, idMesa, tokenSeguimiento, tipo, estado, nombreCliente,
                    telefonoCliente, observaciones, total, fechaCreacion)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)
                .params(pedido.idEmpresa(), pedido.idMesa(), pedido.tokenSeguimiento(), pedido.tipo().name(),
                        pedido.estado().name(), pedido.nombreCliente(), pedido.telefonoCliente(),
                        pedido.observaciones(), pedido.total(), pedido.fechaCreacion())
                .update(llave, "idPedido");
        long idPedido = llave.getKey().longValue();
        MapSqlParameterSource[] lineas = pedido.lineas().stream().map(l -> new MapSqlParameterSource()
                .addValue("idPedido", idPedido)
                .addValue("idProductoMenu", l.idProductoMenu())
                .addValue("codigo", l.codigo())
                .addValue("nombre", l.nombre())
                .addValue("cantidad", l.cantidad())
                .addValue("precioUnitario", l.precioUnitario())
                .addValue("observacion", l.observacion()))
                .toArray(MapSqlParameterSource[]::new);
        plantilla.batchUpdate("""
                INSERT INTO agPedidosDetalle (idPedido, idProductoMenu, codigo, nombre, cantidad, precioUnitario, observacion)
                VALUES (:idPedido, :idProductoMenu, :codigo, :nombre, :cantidad, :precioUnitario, :observacion)
                """, lineas);
        return idPedido;
    }

    @Override
    public Optional<Pedido> porId(long idEmpresa, long idPedido) {
        return jdbc.sql(COLUMNAS + " WHERE p.idEmpresa = ? AND p.idPedido = ?").params(idEmpresa, idPedido)
                .query(this::mapear).optional();
    }

    @Override
    public Optional<Pedido> porTokenSeguimiento(String token) {
        return jdbc.sql(COLUMNAS + " WHERE p.tokenSeguimiento = ?").param(token).query(this::mapear).optional();
    }

    @Override
    public List<Pedido> recientes(long idEmpresa, LocalDateTime desde, int limite) {
        return jdbc.sql(COLUMNAS + " WHERE p.idEmpresa = ? AND p.fechaCreacion >= ? ORDER BY p.idPedido DESC LIMIT ?")
                .params(idEmpresa, desde, limite)
                .query(this::mapear).list();
    }

    @Override
    public void actualizarEstado(long idPedido, EstadoPedido estado) {
        jdbc.sql("UPDATE agPedidos SET estado = ? WHERE idPedido = ? AND estado = ?")
                .params(estado.name(), idPedido, EstadoPedido.POR_CONFIRMAR.name())
                .update();
    }

    private List<LineaPedido> lineas(long idPedido) {
        return jdbc.sql("""
                SELECT idProductoMenu, codigo, nombre, cantidad, precioUnitario, observacion
                FROM agPedidosDetalle WHERE idPedido = ? ORDER BY idDetalle
                """)
                .param(idPedido)
                .query((fila, n) -> new LineaPedido(fila.getLong("idProductoMenu"), fila.getString("codigo"),
                        fila.getString("nombre"), fila.getBigDecimal("cantidad").intValueExact(),
                        fila.getBigDecimal("precioUnitario"), fila.getString("observacion")))
                .list();
    }

    private Pedido mapear(ResultSet fila, int numero) throws SQLException {
        long idPedido = fila.getLong("idPedido");
        long idMesa = fila.getLong("idMesa");
        Long mesa = fila.wasNull() ? null : idMesa;
        return new Pedido(idPedido, fila.getLong("idEmpresa"), mesa, fila.getString("codigoMesa"),
                fila.getString("nombreMesa"),
                TipoPedido.valueOf(fila.getString("tipo")), EstadoPedido.valueOf(fila.getString("estado")),
                fila.getString("nombreCliente"), fila.getString("telefonoCliente"), fila.getString("observaciones"),
                lineas(idPedido), fila.getBigDecimal("total"), fila.getString("tokenSeguimiento"),
                fila.getObject("fechaCreacion", LocalDateTime.class));
    }
}
