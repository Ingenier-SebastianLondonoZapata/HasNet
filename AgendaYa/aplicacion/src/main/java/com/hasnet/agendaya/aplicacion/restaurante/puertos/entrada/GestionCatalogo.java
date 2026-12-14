package com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada;

import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.math.BigDecimal;
import java.util.List;

public interface GestionCatalogo {

    ResumenSincronizacion sincronizarMenu(long idEmpresa, List<ProductoEntrante> productos);

    List<ProductoMenu> productos(long idEmpresa);

    ProductoMenu crearProducto(long idEmpresa, ProductoEntrante producto);

    ProductoMenu actualizarProducto(long idEmpresa, long idProducto, ProductoEntrante producto);

    ProductoMenu cambiarDisponible(long idEmpresa, long idProducto, boolean disponible);

    List<Mesa> sincronizarMesas(long idEmpresa, List<MesaEntrante> mesas);

    List<Mesa> mesas(long idEmpresa);

    Mesa crearMesa(long idEmpresa, MesaEntrante mesa);

    Mesa actualizarMesa(long idEmpresa, long idMesa, MesaEntrante mesa, boolean activa);

    Mesa regenerarTokenMesa(long idEmpresa, long idMesa);

    record ProductoEntrante(String codigo, String nombre, String descripcion, String categoria, BigDecimal precio,
            String imagenUrl, Boolean disponible, Integer orden) {
    }

    record MesaEntrante(String codigoExterno, String nombre, String ubicacion) {
    }

    record ResumenSincronizacion(int creados, int actualizados, int desactivados) {
    }
}
