package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMenu;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioMenuMySql implements RepositorioMenu {

    private static final String COLUMNAS = """
            SELECT idProductoMenu, idEmpresa, codigo, nombre, descripcion, categoria, precio, imagenUrl, disponible, orden
            FROM agProductosMenu
            """;

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate plantilla;

    public RepositorioMenuMySql(JdbcClient jdbc, NamedParameterJdbcTemplate plantilla) {
        this.jdbc = jdbc;
        this.plantilla = plantilla;
    }

    @Override
    public List<ProductoMenu> listar(long idEmpresa) {
        return jdbc.sql(COLUMNAS + " WHERE idEmpresa = ?").param(idEmpresa).query(this::mapear).list();
    }

    @Override
    public List<ProductoMenu> disponibles(long idEmpresa) {
        return jdbc.sql(COLUMNAS + " WHERE idEmpresa = ? AND disponible = 1").param(idEmpresa).query(this::mapear).list();
    }

    @Override
    public List<ProductoMenu> porIds(long idEmpresa, Collection<Long> ids) {
        return jdbc.sql(COLUMNAS + " WHERE idEmpresa = :idEmpresa AND idProductoMenu IN (:ids)")
                .param("idEmpresa", idEmpresa)
                .param("ids", ids)
                .query(this::mapear).list();
    }

    @Override
    public void insertar(List<ProductoMenu> productos) {
        if (productos.isEmpty()) {
            return;
        }
        plantilla.batchUpdate("""
                INSERT INTO agProductosMenu
                    (idEmpresa, codigo, nombre, descripcion, categoria, precio, imagenUrl, disponible, orden)
                VALUES (:idEmpresa, :codigo, :nombre, :descripcion, :categoria, :precio, :imagenUrl, :disponible, :orden)
                """, parametros(productos));
    }

    @Override
    public void actualizar(List<ProductoMenu> productos) {
        if (productos.isEmpty()) {
            return;
        }
        plantilla.batchUpdate("""
                UPDATE agProductosMenu SET nombre = :nombre, descripcion = :descripcion, categoria = :categoria,
                    precio = :precio, imagenUrl = :imagenUrl, disponible = :disponible, orden = :orden
                WHERE idProductoMenu = :idProductoMenu AND idEmpresa = :idEmpresa
                """, parametros(productos));
    }

    private static MapSqlParameterSource[] parametros(List<ProductoMenu> productos) {
        return productos.stream().map(p -> new MapSqlParameterSource()
                .addValue("idProductoMenu", p.idProductoMenu())
                .addValue("idEmpresa", p.idEmpresa())
                .addValue("codigo", p.codigo())
                .addValue("nombre", p.nombre())
                .addValue("descripcion", p.descripcion())
                .addValue("categoria", p.categoria())
                .addValue("precio", p.precio())
                .addValue("imagenUrl", p.imagenUrl())
                .addValue("disponible", p.disponible())
                .addValue("orden", p.orden()))
                .toArray(MapSqlParameterSource[]::new);
    }

    private ProductoMenu mapear(ResultSet fila, int numero) throws SQLException {
        return new ProductoMenu(fila.getLong("idProductoMenu"), fila.getLong("idEmpresa"), fila.getString("codigo"),
                fila.getString("nombre"), fila.getString("descripcion"), fila.getString("categoria"),
                fila.getBigDecimal("precio"), fila.getString("imagenUrl"), fila.getBoolean("disponible"),
                fila.getInt("orden"));
    }
}
