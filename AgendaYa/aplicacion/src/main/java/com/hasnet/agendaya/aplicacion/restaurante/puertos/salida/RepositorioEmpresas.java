package com.hasnet.agendaya.aplicacion.restaurante.puertos.salida;

import com.hasnet.agendaya.dominio.restaurante.Empresa;
import java.util.Optional;

public interface RepositorioEmpresas {

    Optional<Empresa> porId(long idEmpresa);

    Optional<Empresa> porTokenPedidos(String token);

    Optional<Empresa> porHuellaClaveApi(String huella);

    boolean existeClienteYNit(String idCliente, String nit);

    boolean existeSlug(String slug);

    long registrar(Empresa empresa, String huellaClaveApi);

    void cambiarHuellaClaveApi(long idEmpresa, String huella);
}
