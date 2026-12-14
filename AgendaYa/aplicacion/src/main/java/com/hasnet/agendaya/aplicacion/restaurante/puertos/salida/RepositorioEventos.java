package com.hasnet.agendaya.aplicacion.restaurante.puertos.salida;

import com.hasnet.agendaya.dominio.restaurante.Evento;
import java.time.LocalDateTime;
import java.util.List;

public interface RepositorioEventos {

    void registrar(Evento evento);

    List<Evento> pendientes(long idEmpresa, int limite);

    boolean marcarEntregado(long idEmpresa, long idEvento, LocalDateTime fecha);
}
