package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioUsuarios;
import com.hasnet.agendaya.dominio.usuarios.Rol;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioUsuariosMySql implements RepositorioUsuarios {

    private static final String COLUMNAS = """
            SELECT idUsuario, idEmpresa, usuario, nombre, rol, hashClave, activo, intentosFallidos, bloqueadoHasta,
                   ultimoIngreso
            FROM agUsuarios
            """;

    private final JdbcClient jdbc;

    public RepositorioUsuariosMySql(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Usuario> porUsuario(String usuario) {
        return jdbc.sql(COLUMNAS + " WHERE usuario = ?").param(usuario).query(this::mapear).optional();
    }

    @Override
    public Optional<Usuario> porId(long idUsuario) {
        return jdbc.sql(COLUMNAS + " WHERE idUsuario = ?").param(idUsuario).query(this::mapear).optional();
    }

    @Override
    public List<Usuario> listar(long idEmpresa) {
        return jdbc.sql(COLUMNAS + " WHERE idEmpresa = ?").param(idEmpresa).query(this::mapear).list();
    }

    @Override
    public long insertar(Usuario usuario) {
        KeyHolder llave = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO agUsuarios (idEmpresa, usuario, nombre, rol, hashClave, activo)
                VALUES (?, ?, ?, ?, ?, ?)
                """)
                .params(usuario.idEmpresa(), usuario.usuario(), usuario.nombre(), usuario.rol().name(),
                        usuario.hashClave(), usuario.activo())
                .update(llave, "idUsuario");
        return llave.getKey().longValue();
    }

    @Override
    public void actualizar(Usuario usuario) {
        jdbc.sql("""
                UPDATE agUsuarios SET nombre = ?, rol = ?, hashClave = ?, activo = ?, intentosFallidos = ?,
                    bloqueadoHasta = ?, ultimoIngreso = ?
                WHERE idUsuario = ?
                """)
                .params(usuario.nombre(), usuario.rol().name(), usuario.hashClave(), usuario.activo(),
                        usuario.intentosFallidos(), usuario.bloqueadoHasta(), usuario.ultimoIngreso(),
                        usuario.idUsuario())
                .update();
    }

    private Usuario mapear(ResultSet fila, int numero) throws SQLException {
        return new Usuario(fila.getLong("idUsuario"), fila.getLong("idEmpresa"), fila.getString("usuario"),
                fila.getString("nombre"), Rol.valueOf(fila.getString("rol")), fila.getString("hashClave"),
                fila.getBoolean("activo"), fila.getInt("intentosFallidos"),
                fila.getObject("bloqueadoHasta", LocalDateTime.class), fila.getObject("ultimoIngreso", LocalDateTime.class));
    }
}
