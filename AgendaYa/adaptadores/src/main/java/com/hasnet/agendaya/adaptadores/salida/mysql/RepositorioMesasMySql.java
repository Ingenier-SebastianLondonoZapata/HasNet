package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMesas;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioMesasMySql implements RepositorioMesas {

    private static final String COLUMNAS =
            "SELECT idMesa, idEmpresa, codigoExterno, nombre, ubicacion, token, activa FROM agMesas ";

    private final JdbcClient jdbc;

    public RepositorioMesasMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Mesa> porToken(String token) {
        return jdbc.sql(COLUMNAS + "WHERE token = ?").param(token).query(this::mapear).optional();
    }

    @Override
    public Optional<Mesa> porId(long idEmpresa, long idMesa) {
        return jdbc.sql(COLUMNAS + "WHERE idEmpresa = ? AND idMesa = ?").params(idEmpresa, idMesa)
                .query(this::mapear).optional();
    }

    @Override
    public List<Mesa> listar(long idEmpresa) {
        return jdbc.sql(COLUMNAS + "WHERE idEmpresa = ? ORDER BY activa DESC, nombre").param(idEmpresa)
                .query(this::mapear).list();
    }

    @Override
    public void insertar(Mesa mesa) {
        jdbc.sql("""
                INSERT INTO agMesas (idEmpresa, codigoExterno, nombre, ubicacion, token, activa)
                VALUES (?, ?, ?, ?, ?, ?)
                """)
                .params(mesa.idEmpresa(), mesa.codigoExterno(), mesa.nombre(), mesa.ubicacion(), mesa.token(),
                        mesa.activa())
                .update();
    }

    @Override
    public void actualizar(Mesa mesa) {
        jdbc.sql("""
                UPDATE agMesas SET codigoExterno = ?, nombre = ?, ubicacion = ?, token = ?, activa = ?
                WHERE idMesa = ? AND idEmpresa = ?
                """)
                .params(mesa.codigoExterno(), mesa.nombre(), mesa.ubicacion(), mesa.token(), mesa.activa(),
                        mesa.idMesa(), mesa.idEmpresa())
                .update();
    }

    private Mesa mapear(ResultSet fila, int numero) throws SQLException {
        return new Mesa(fila.getLong("idMesa"), fila.getLong("idEmpresa"), fila.getString("codigoExterno"),
                fila.getString("nombre"), fila.getString("ubicacion"), fila.getString("token"),
                fila.getBoolean("activa"));
    }
}
