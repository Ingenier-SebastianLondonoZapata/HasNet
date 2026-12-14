package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.licencia.puertos.salida.RepositorioLicencias;
import com.hasnet.agendaya.dominio.licencia.Licencia;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioLicenciasMySql implements RepositorioLicencias {

    private static final String CONSULTA = """
            SELECT c.idCliente, c.nombre, p.fechaLimite, c.diasAntesAlertaBloqueo,
                   c.diasDespuesGabelaBloqueo, c.restaurante, c.agenda
            FROM bdPagos p
            INNER JOIN bdClientes c ON p.idCliente = c.idCliente
            WHERE p.estado = 'PENDIENTE' AND c.idCliente = :idCliente
            ORDER BY p.idPago
            LIMIT 1
            """;

    private final JdbcClient jdbc;

    public RepositorioLicenciasMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Licencia> buscarPorCliente(String idCliente) {
        return jdbc.sql(CONSULTA)
                .param("idCliente", idCliente)
                .query((fila, numero) -> new Licencia(
                        fila.getString("idCliente"),
                        fila.getString("nombre"),
                        FechaPagos.leer(fila.getString("fechaLimite")),
                        fila.getInt("diasAntesAlertaBloqueo"),
                        fila.getInt("diasDespuesGabelaBloqueo"),
                        fila.getBoolean("restaurante"),
                        fila.getBoolean("agenda")))
                .optional();
    }
}
