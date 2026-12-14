package com.hasnet.agendaya.adaptadores.salida.memoria;

import com.hasnet.agendaya.aplicacion.comun.puertos.salida.LimitadorSolicitudes;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LimitadorEnMemoria implements LimitadorSolicitudes {

    private static final int CLAVES_MAXIMAS = 50_000;

    private final Map<String, Deque<Long>> registros = new ConcurrentHashMap<>();
    private final Clock reloj;
    private final int maximo;
    private final long ventanaMs;

    public LimitadorEnMemoria(Clock reloj,
            @Value("${agendaya.pedidos.maximo-por-ventana:5}") int maximo,
            @Value("${agendaya.pedidos.ventana-minutos:10}") int ventanaMinutos) {
        this.reloj = reloj;
        this.maximo = maximo;
        this.ventanaMs = Duration.ofMinutes(ventanaMinutos).toMillis();
    }

    @Override
    public boolean permitir(String clave) {
        long ahora = reloj.millis();
        if (registros.size() > CLAVES_MAXIMAS) {
            purgar(ahora);
        }
        Deque<Long> marcas = registros.computeIfAbsent(clave, c -> new ArrayDeque<>());
        synchronized (marcas) {
            while (!marcas.isEmpty() && ahora - marcas.peekFirst() >= ventanaMs) {
                marcas.pollFirst();
            }
            if (marcas.size() >= maximo) {
                return false;
            }
            marcas.addLast(ahora);
            return true;
        }
    }

    private void purgar(long ahora) {
        registros.entrySet().removeIf(entrada -> {
            Deque<Long> marcas = entrada.getValue();
            synchronized (marcas) {
                return marcas.isEmpty() || ahora - marcas.peekLast() >= ventanaMs;
            }
        });
    }
}
