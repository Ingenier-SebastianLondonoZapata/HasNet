package com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada;

import com.hasnet.agendaya.dominio.restaurante.Empresa;

public interface GestionEmpresas {

    EmpresaRegistrada registrar(NuevaEmpresa nuevaEmpresa);

    String regenerarClaveApi(long idEmpresa);

    Empresa autenticar(String claveApi);

    record NuevaEmpresa(String idCliente, String nit, String nombre, String slug, boolean usaHasNet) {
    }

    record EmpresaRegistrada(long idEmpresa, String slug, String tokenPedidos, String claveApi) {
    }
}
