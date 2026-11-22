package Procesos.Inventario.Servicio;

import Dao.Productos.DaoDiseno;
import Dao.Productos.DaoProducto;
import Estrategia.AbstractDao;
import Modelo.Productos.LineaCosteoDiseno;
import Modelo.Productos.ModeloProducto;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServicioModificacionDiseno extends AbstractDao {

    private static final Logger LOGGER = Logger.getLogger(ServicioModificacionDiseno.class.getName());

    private final DaoProducto daoProducto = new DaoProducto();
    private final DaoDiseno daoDiseno = new DaoDiseno();

    public void modificar(ModeloProducto diseno, List<LineaCosteoDiseno> lineas) throws SQLException {
        if (diseno.getIdSistema() == null) {
            throw new IllegalArgumentException("El diseño a modificar no existe");
        }

        Connection conexion = getConnection();
        if (conexion == null) {
            throw new SQLException("No se pudo obtener una conexión a la base de datos");
        }

        try {
            conexion.setAutoCommit(false);
            daoProducto.modificarProducto(conexion, diseno);
            daoDiseno.reemplazarLineasCosteo(conexion, diseno.getIdSistema(), lineas);
            conexion.commit();
        } catch (SQLException | RuntimeException e) {
            revertir(conexion);
            throw e;
        } finally {
            restaurarAutoCommit(conexion);
        }
    }

    private void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al revertir la modificación del diseño", ex);
        }
    }

    private void restaurarAutoCommit(Connection conexion) {
        try {
            conexion.setAutoCommit(true);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al restaurar el autocommit de la conexión", ex);
        }
    }
}
