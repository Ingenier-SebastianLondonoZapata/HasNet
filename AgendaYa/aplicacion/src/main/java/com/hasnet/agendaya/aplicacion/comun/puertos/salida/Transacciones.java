package com.hasnet.agendaya.aplicacion.comun.puertos.salida;

import java.util.function.Supplier;

public interface Transacciones {

    <T> T ejecutar(Supplier<T> trabajo);
}
