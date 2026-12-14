package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEventos;
import com.hasnet.agendaya.dominio.restaurante.Evento;
import com.hasnet.agendaya.dominio.restaurante.TipoEvento;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioEventosMySql implements RepositorioEventos {

    private static final String PENDIENTE = "PENDIENTE";

    private final JdbcClient jdbc;

    public RepositorioEventosMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void registrar(Evento evento) {
        jdbc.sql("INSERT INTO agEventos (idEmpresa, tipo, idReferencia, estado, fechaCreacion) VALUES (?, ?, ?, ?, ?)")
                .params(evento.idEmpresa(), evento.tipo().name(), evento.idReferencia(), PENDIENTE,
                        evento.fechaCreacion())
                .update();
    }

    @Override
    public List<Evento> pendientes(long idEmpresa, int limite) {
        return jdbc.sql("""
                SELECT idEvento, idEmpresa, tipo, idReferencia, fechaCreacion FROM agEventos
                WHERE idEmpresa = ? AND estado = ? ORDER BY idEvento LIMIT ?
                """)
                .params(idEmpresa, PENDIENTE, limite)
                .query((fila, n) -> new Evento(fila.getLong("idEvento"), fila.getLong("idEmpresa"),
                        TipoEvento.valueOf(fila.getString("tipo")), fila.getLong("idReferencia"),
                        fila.getObject("fechaCreacion", LocalDateTime.class)))
                .list();
    }

    @Override
    public boolean marcarEntregado(long idEmpresa, long idEvento, LocalDateTime fecha) {
        return jdbc.sql("""
                UPDATE agEventos SET estado = 'ENTREGADO', fechaEntrega = ?
                WHERE idEvento = ? AND idEmpresa = ? AND estado = ?
                """)
                .params(fecha, idEvento, idEmpresa, PENDIENTE)
                .update() > 0;
    }
}
