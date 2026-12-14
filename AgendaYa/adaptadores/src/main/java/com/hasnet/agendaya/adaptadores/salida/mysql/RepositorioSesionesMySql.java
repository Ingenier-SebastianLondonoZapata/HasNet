package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioSesiones;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioSesionesMySql implements RepositorioSesiones {

    private final JdbcClient jdbc;

    public RepositorioSesionesMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void crear(String huella, long idUsuario, LocalDateTime creada, LocalDateTime expira) {
        jdbc.sql("INSERT INTO agSesiones (huella, idUsuario, fechaCreacion, expira) VALUES (?, ?, ?, ?)")
                .params(huella, idUsuario, creada, expira)
                .update();
    }

    @Override
    public Optional<SesionGuardada> porHuella(String huella) {
        return jdbc.sql("SELECT idUsuario, expira FROM agSesiones WHERE huella = ?")
                .param(huella)
                .query((fila, n) -> new SesionGuardada(fila.getLong("idUsuario"),
                        fila.getObject("expira", LocalDateTime.class)))
                .optional();
    }

    @Override
    public void eliminar(String huella) {
        jdbc.sql("DELETE FROM agSesiones WHERE huella = ?").param(huella).update();
    }

    @Override
    public void eliminarDeUsuario(long idUsuario, String huellaConservada) {
        jdbc.sql("DELETE FROM agSesiones WHERE idUsuario = ? AND huella <> ?")
                .params(idUsuario, huellaConservada == null ? "" : huellaConservada)
                .update();
    }

    @Override
    public void eliminarVencidas(LocalDateTime ahora) {
        jdbc.sql("DELETE FROM agSesiones WHERE expira <= ?").param(ahora).update();
    }
}
