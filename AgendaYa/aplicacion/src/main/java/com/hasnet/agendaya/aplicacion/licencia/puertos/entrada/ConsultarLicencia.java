package com.hasnet.agendaya.aplicacion.licencia.puertos.entrada;

import com.hasnet.agendaya.aplicacion.licencia.ResultadoLicencia;

public interface ConsultarLicencia {

    ResultadoLicencia consultar(String idCliente);
}
