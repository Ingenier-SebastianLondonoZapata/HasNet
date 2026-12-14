package com.hasnet.agendaya.aplicacion.licencia.puertos.salida;

import com.hasnet.agendaya.dominio.licencia.Licencia;
import java.util.Optional;

public interface RepositorioLicencias {

    Optional<Licencia> buscarPorCliente(String idCliente);
}
