package com.hasnet.agendaya.aplicacion.restaurante.puertos.salida;

import com.hasnet.agendaya.dominio.restaurante.Mesa;
import java.util.List;
import java.util.Optional;

public interface RepositorioMesas {

    Optional<Mesa> porToken(String token);

    Optional<Mesa> porId(long idEmpresa, long idMesa);

    List<Mesa> listar(long idEmpresa);

    void insertar(Mesa mesa);

    void actualizar(Mesa mesa);
}
