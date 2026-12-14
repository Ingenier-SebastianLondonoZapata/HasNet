package com.hasnet.agendaya.dominio.restaurante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 13, 12, 0);
    private final Empresa empresa = new Empresa(1L, "c1", "900", "Arepas", "arepas", "tok", false, true);
    private final Mesa mesa = new Mesa(10L, 1L, "3", "Mesa 3", "Terraza", "tokmesa", true);
    private final ProductoMenu arepa = new ProductoMenu(5L, 1L, "A1", "Arepa", null, "Comidas",
            new BigDecimal("8500"), null, true, 0);

    @Test
    void pedidoDeMesaCalculaTotalYQuedaPorConfirmar() {
        Pedido pedido = Pedido.nuevo(empresa, mesa, List.of(LineaPedido.de(arepa, 3, " sin queso ")),
                null, null, "  ", "seg", AHORA);

        assertEquals(TipoPedido.MESA, pedido.tipo());
        assertEquals(EstadoPedido.POR_CONFIRMAR, pedido.estado());
        assertEquals(new BigDecimal("25500"), pedido.total());
        assertEquals("sin queso", pedido.lineas().get(0).observacion());
        assertNull(pedido.observaciones());
    }

    @Test
    void pedidoGeneralExigeNombreYTelefono() {
        List<LineaPedido> lineas = List.of(LineaPedido.de(arepa, 1, null));

        assertThrows(ReglaNegocioException.class,
                () -> Pedido.nuevo(empresa, null, lineas, "Ana", " ", null, "seg", AHORA));
        assertEquals(TipoPedido.GENERAL,
                Pedido.nuevo(empresa, null, lineas, "Ana", "300", null, "seg", AHORA).tipo());
    }

    @Test
    void rechazaMesaDeOtraEmpresaOInactiva() {
        List<LineaPedido> lineas = List.of(LineaPedido.de(arepa, 1, null));
        Mesa otra = new Mesa(11L, 2L, "1", "Mesa 1", null, "t", true);
        Mesa inactiva = new Mesa(12L, 1L, "2", "Mesa 2", null, "t2", false);

        assertThrows(ReglaNegocioException.class, () -> Pedido.nuevo(empresa, otra, lineas, null, null, null, "s", AHORA));
        assertThrows(ReglaNegocioException.class, () -> Pedido.nuevo(empresa, inactiva, lineas, null, null, null, "s", AHORA));
    }

    @Test
    void validaCantidadesYDisponibilidad() {
        ProductoMenu agotado = new ProductoMenu(6L, 1L, "B1", "Jugo", null, null, BigDecimal.ONE, null, false, 0);

        assertThrows(ReglaNegocioException.class, () -> LineaPedido.de(arepa, 0, null));
        assertThrows(ReglaNegocioException.class, () -> LineaPedido.de(arepa, 51, null));
        assertThrows(ReglaNegocioException.class, () -> LineaPedido.de(agotado, 1, null));
        assertThrows(ReglaNegocioException.class, () -> Pedido.nuevo(empresa, mesa, List.of(), null, null, null, "s", AHORA));
    }

    @Test
    void soloSeConfirmaOrechazaDesdePorConfirmar() {
        Pedido pedido = Pedido.nuevo(empresa, mesa, List.of(LineaPedido.de(arepa, 1, null)), null, null, null, "s", AHORA);
        Pedido confirmado = pedido.confirmar();

        assertEquals(EstadoPedido.CONFIRMADO, confirmado.estado());
        assertEquals(confirmado, confirmado.confirmar());
        assertThrows(ReglaNegocioException.class, confirmado::rechazar);
    }
}
