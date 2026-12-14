package com.hasnet.agendaya.aplicacion.restaurante.puertos.salida;

import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.util.Collection;
import java.util.List;

public interface RepositorioMenu {

    List<ProductoMenu> listar(long idEmpresa);

    List<ProductoMenu> disponibles(long idEmpresa);

    List<ProductoMenu> porIds(long idEmpresa, Collection<Long> ids);

    void insertar(List<ProductoMenu> productos);

    void actualizar(List<ProductoMenu> productos);
}
