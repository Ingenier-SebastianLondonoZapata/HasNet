package com.hasnet.agendaya.aplicacion.licencia;

import com.hasnet.agendaya.aplicacion.licencia.puertos.entrada.ConsultarLicencia;
import com.hasnet.agendaya.aplicacion.licencia.puertos.salida.RepositorioLicencias;
import com.hasnet.agendaya.dominio.licencia.EstadoLicencia;
import com.hasnet.agendaya.dominio.licencia.Licencia;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public class ConsultarLicenciaServicio implements ConsultarLicencia {

    private final RepositorioLicencias repositorio;
    private final Clock reloj;

    public ConsultarLicenciaServicio(RepositorioLicencias repositorio, Clock reloj) {
        this.repositorio = Objects.requireNonNull(repositorio);
        this.reloj = Objects.requireNonNull(reloj);
    }

    @Override
    public ResultadoLicencia consultar(String idCliente) {
        Licencia licencia = repositorio.buscarPorCliente(idCliente)
                .orElseThrow(() -> new LicenciaNoEncontrada(idCliente));
        LocalDate hoy = LocalDate.now(reloj);
        EstadoLicencia estado = licencia.evaluar(hoy);
        return new ResultadoLicencia(
                licencia.idCliente(),
                licencia.nombreEmpresa(),
                estado,
                estado.permiteOperar(),
                licencia.fechaLimite(),
                licencia.fechaBloqueo(),
                licencia.diasParaVencer(hoy),
                licencia.moduloRestaurante(),
                licencia.moduloAgenda());
    }
}
