package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioEmpresasMySql implements RepositorioEmpresas {

    private static final String COLUMNAS =
            "SELECT idEmpresa, idCliente, nit, nombre, slug, tokenPedidos, usaHasNet, activa FROM agEmpresas ";

    private final JdbcClient jdbc;

    public RepositorioEmpresasMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Empresa> porId(long idEmpresa) {
        return jdbc.sql(COLUMNAS + "WHERE idEmpresa = ?").param(idEmpresa).query(this::mapear).optional();
    }

    @Override
    public Optional<Empresa> porTokenPedidos(String token) {
        return jdbc.sql(COLUMNAS + "WHERE tokenPedidos = ?").param(token).query(this::mapear).optional();
    }

    @Override
    public Optional<Empresa> porHuellaClaveApi(String huella) {
        return jdbc.sql(COLUMNAS + "WHERE huellaClaveApi = ?").param(huella).query(this::mapear).optional();
    }

    @Override
    public boolean existeClienteYNit(String idCliente, String nit) {
        return jdbc.sql("SELECT COUNT(*) FROM agEmpresas WHERE idCliente = ? AND nit = ?")
                .params(idCliente, nit).query(Integer.class).single() > 0;
    }

    @Override
    public boolean existeSlug(String slug) {
        return jdbc.sql("SELECT COUNT(*) FROM agEmpresas WHERE slug = ?")
                .param(slug).query(Integer.class).single() > 0;
    }

    @Override
    public long registrar(Empresa empresa, String huellaClaveApi) {
        KeyHolder llave = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO agEmpresas (idCliente, nit, nombre, slug, tokenPedidos, huellaClaveApi, usaHasNet, activa)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """)
                .params(empresa.idCliente(), empresa.nit(), empresa.nombre(), empresa.slug(), empresa.tokenPedidos(),
                        huellaClaveApi, empresa.usaHasNet(), empresa.activa())
                .update(llave, "idEmpresa");
        return llave.getKey().longValue();
    }

    @Override
    public void cambiarHuellaClaveApi(long idEmpresa, String huella) {
        jdbc.sql("UPDATE agEmpresas SET huellaClaveApi = ? WHERE idEmpresa = ?").params(huella, idEmpresa).update();
    }

    private Empresa mapear(ResultSet fila, int numero) throws SQLException {
        return new Empresa(fila.getLong("idEmpresa"), fila.getString("idCliente"), fila.getString("nit"),
                fila.getString("nombre"), fila.getString("slug"), fila.getString("tokenPedidos"),
                fila.getBoolean("usaHasNet"), fila.getBoolean("activa"));
    }
}
