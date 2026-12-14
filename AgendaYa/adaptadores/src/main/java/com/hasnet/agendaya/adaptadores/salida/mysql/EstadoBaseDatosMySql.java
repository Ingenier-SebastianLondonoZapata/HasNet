package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.salud.puertos.salida.EstadoBaseDatos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EstadoBaseDatosMySql implements EstadoBaseDatos {

    private static final Logger LOG = LoggerFactory.getLogger(EstadoBaseDatosMySql.class);

    private final JdbcClient jdbc;

    public EstadoBaseDatosMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean disponible() {
        try {
            return jdbc.sql("SELECT 1").query(Integer.class).single() == 1;
        } catch (DataAccessException e) {
            LOG.warn("La base de datos de pagos no responde: {}", e.getMostSpecificCause().getMessage());
            return false;
        }
    }
}
