package com.hasnet.agendaya.adaptadores.salida.mysql;

import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class TransaccionesSpring implements Transacciones {

    private final TransactionTemplate plantilla;

    public TransaccionesSpring(PlatformTransactionManager administrador) {
        this.plantilla = new TransactionTemplate(administrador);
    }

    @Override
    public <T> T ejecutar(Supplier<T> trabajo) {
        return plantilla.execute(estado -> trabajo.get());
    }
}
