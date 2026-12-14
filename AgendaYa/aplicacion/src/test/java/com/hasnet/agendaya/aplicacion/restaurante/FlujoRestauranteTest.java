package com.hasnet.agendaya.aplicacion.restaurante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.DemasiadasSolicitudes;
import com.hasnet.agendaya.aplicacion.comun.NoAutenticado;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.licencia.ConsultarLicenciaServicio;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.MesaEntrante;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.ProductoEntrante;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.ResumenSincronizacion;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.EmpresaRegistrada;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.NuevaEmpresa;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosEmpresa.EventoPedido;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.ItemPedido;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.MenuPublico;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.NuevoPedido;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.PedidoRegistrado;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.licencia.Licencia;
import com.hasnet.agendaya.dominio.restaurante.EstadoPedido;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlujoRestauranteTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final Clock RELOJ = Clock.fixed(LocalDate.of(2026, 12, 13).atStartOfDay(BOGOTA).toInstant(), BOGOTA);

    private final Memoria.Empresas empresas = new Memoria.Empresas();
    private final Memoria.Mesas mesas = new Memoria.Mesas();
    private final Memoria.Menu menu = new Memoria.Menu();
    private final Memoria.Pedidos pedidos = new Memoria.Pedidos();
    private final Memoria.Eventos eventos = new Memoria.Eventos();
    private final Memoria.Tokens tokens = new Memoria.Tokens();
    private final Memoria.SinTransaccion transacciones = new Memoria.SinTransaccion();
    private final AtomicReference<Licencia> licencia = new AtomicReference<>();
    private final AtomicBoolean limitePermite = new AtomicBoolean(true);

    private GestionEmpresasServicio gestionEmpresas;
    private GestionCatalogoServicio catalogo;
    private PedidosPublicosServicio publicos;
    private PedidosEmpresaServicio pedidosEmpresa;
    private EmpresaRegistrada registrada;

    @BeforeEach
    void preparar() {
        licencia.set(new Licencia("c1", "Arepas", LocalDate.of(2027, 5, 17), 5, 5, true, false));
        VerificadorLicencia verificador = new VerificadorLicencia(
                new ConsultarLicenciaServicio(id -> Optional.ofNullable(licencia.get()), RELOJ));
        gestionEmpresas = new GestionEmpresasServicio(empresas, tokens, verificador);
        catalogo = new GestionCatalogoServicio(menu, mesas, tokens, transacciones);
        publicos = new PedidosPublicosServicio(empresas, mesas, menu, pedidos, eventos, verificador, tokens,
                clave -> limitePermite.get(), transacciones, RELOJ);
        pedidosEmpresa = new PedidosEmpresaServicio(pedidos, eventos, transacciones, RELOJ);
        registrada = gestionEmpresas.registrar(new NuevaEmpresa("c1", "900123", "Mas que Arepas", "mas-que-arepas", true));
    }

    private void cargarCatalogo() {
        catalogo.sincronizarMenu(registrada.idEmpresa(), List.of(
                new ProductoEntrante("A1", "Arepa de queso", null, "Arepas", new BigDecimal("8500"), null, true, 1),
                new ProductoEntrante("B1", "Jugo de mora", null, "Bebidas", new BigDecimal("6000"), null, true, 1)));
        catalogo.sincronizarMesas(registrada.idEmpresa(), List.of(new MesaEntrante("3", "Mesa 3", "Terraza")));
    }

    private Mesa mesa() {
        return catalogo.mesas(registrada.idEmpresa()).get(0);
    }

    private long idProducto(String codigo) {
        return menu.datos.values().stream().filter(p -> p.codigo().equals(codigo)).findFirst().orElseThrow()
                .idProductoMenu();
    }

    @Test
    void registrarEmpresaEntregaClaveQueAutentica() {
        assertEquals("mas-que-arepas", empresas.porId(registrada.idEmpresa()).orElseThrow().slug());
        assertEquals(registrada.idEmpresa(), gestionEmpresas.autenticar(registrada.claveApi()).idEmpresa());
        assertThrows(NoAutenticado.class, () -> gestionEmpresas.autenticar("otra"));
        assertThrows(ReglaNegocioException.class, () -> gestionEmpresas.registrar(
                new NuevaEmpresa("c1", "900123", "Otra", "otra-sede", true)));
    }

    @Test
    void sinModuloRestauranteNoAutentica() {
        licencia.set(new Licencia("c1", "Arepas", LocalDate.of(2027, 5, 17), 5, 5, false, true));

        assertThrows(AccesoDenegado.class, () -> gestionEmpresas.autenticar(registrada.claveApi()));
    }

    @Test
    void regenerarClaveInvalidaLaAnterior() {
        String nueva = gestionEmpresas.regenerarClaveApi(registrada.idEmpresa());

        assertThrows(NoAutenticado.class, () -> gestionEmpresas.autenticar(registrada.claveApi()));
        assertEquals(registrada.idEmpresa(), gestionEmpresas.autenticar(nueva).idEmpresa());
    }

    @Test
    void sincronizarMenuCreaActualizaYDesactiva() {
        cargarCatalogo();
        ResumenSincronizacion resumen = catalogo.sincronizarMenu(registrada.idEmpresa(), List.of(
                new ProductoEntrante("A1", "Arepa de queso", null, "Arepas", new BigDecimal("9000"), null, true, 1),
                new ProductoEntrante("C1", "Café", null, "Bebidas", new BigDecimal("3000"), null, null, null)));

        assertEquals(new ResumenSincronizacion(1, 1, 1), resumen);
        assertFalse(menu.datos.get(idProducto("B1")).disponible());
        assertEquals(new ResumenSincronizacion(0, 0, 0), catalogo.sincronizarMenu(registrada.idEmpresa(), List.of(
                new ProductoEntrante("A1", "Arepa de queso", null, "Arepas", new BigDecimal("9000"), null, true, 1),
                new ProductoEntrante("C1", "Café", null, "Bebidas", new BigDecimal("3000"), null, null, null))));
    }

    @Test
    void sincronizarMenuRechazaCodigosRepetidos() {
        assertThrows(ReglaNegocioException.class, () -> catalogo.sincronizarMenu(registrada.idEmpresa(), List.of(
                new ProductoEntrante("A1", "Uno", null, null, BigDecimal.ONE, null, true, 0),
                new ProductoEntrante("A1", "Dos", null, null, BigDecimal.ONE, null, true, 0))));
    }

    @Test
    void sincronizarMesasConservaTokenYDesactivaLasQueSobran() {
        cargarCatalogo();
        String token = mesa().token();
        catalogo.sincronizarMesas(registrada.idEmpresa(), List.of(
                new MesaEntrante("3", "Mesa 3 VIP", "Terraza"), new MesaEntrante("4", "Mesa 4", null)));
        catalogo.sincronizarMesas(registrada.idEmpresa(), List.of(new MesaEntrante("4", "Mesa 4", null)));

        Mesa tres = mesas.datos.values().stream().filter(m -> m.codigoExterno().equals("3")).findFirst().orElseThrow();
        assertEquals(token, tres.token());
        assertEquals("Mesa 3 VIP", tres.nombre());
        assertFalse(tres.activa());
        assertNotEquals(token, catalogo.regenerarTokenMesa(registrada.idEmpresa(), tres.idMesa()).token());
    }

    @Test
    void pedidoDeMesaUsaPreciosDelServidorYGeneraEvento() {
        cargarCatalogo();
        MenuPublico carta = publicos.menuDeMesa(mesa().token());
        assertEquals("Mesa 3", carta.nombreMesa());
        assertEquals(List.of("Arepas", "Bebidas"), carta.categorias().stream().map(c -> c.nombre()).toList());

        PedidoRegistrado registrado = publicos.crear(new NuevoPedido(mesa().token(), null,
                List.of(new ItemPedido(idProducto("A1"), 2, "sin sal"), new ItemPedido(idProducto("B1"), 1, null)),
                null, null, null, "1.1.1.1"));

        assertEquals(new BigDecimal("23000.00"), registrado.total());
        assertEquals(EstadoPedido.POR_CONFIRMAR, registrado.estado());
        List<EventoPedido> pendientes = pedidosEmpresa.pendientes(registrada.idEmpresa(), 10);
        assertEquals(1, pendientes.size());
        Pedido pedido = pendientes.get(0).pedido();
        assertEquals("3", pedido.codigoMesa());
        assertEquals("sin sal", pedido.lineas().get(0).observacion());

        pedidosEmpresa.confirmarEntrega(registrada.idEmpresa(), pendientes.get(0).evento().idEvento());
        assertTrue(pedidosEmpresa.pendientes(registrada.idEmpresa(), 10).isEmpty());
        assertThrows(NoEncontrado.class, () -> pedidosEmpresa.confirmarEntrega(registrada.idEmpresa(),
                pendientes.get(0).evento().idEvento()));

        pedidosEmpresa.confirmar(registrada.idEmpresa(), pedido.idPedido());
        assertEquals(EstadoPedido.CONFIRMADO, publicos.seguimiento(registrado.tokenSeguimiento()).estado());
    }

    @Test
    void panelCreaYEditaProductosYMesasConCodigoAutomatico() {
        long id = registrada.idEmpresa();
        var primero = catalogo.crearProducto(id, new ProductoEntrante(null, "Arepa", null, "Arepas",
                new BigDecimal("8000"), null, true, 0));
        var segundo = catalogo.crearProducto(id, new ProductoEntrante("", "Jugo", null, "Bebidas",
                new BigDecimal("5000"), null, true, 0));
        assertEquals("AY-1", primero.codigo());
        assertEquals("AY-2", segundo.codigo());
        assertThrows(ReglaNegocioException.class, () -> catalogo.crearProducto(id, new ProductoEntrante("ay-1", "Otro",
                null, null, BigDecimal.ONE, null, true, 0)));
        assertThrows(ReglaNegocioException.class, () -> catalogo.crearProducto(id, new ProductoEntrante(null, "Foto",
                null, null, BigDecimal.ONE, "http://inseguro", true, 0)));

        var editado = catalogo.actualizarProducto(id, primero.idProductoMenu(), new ProductoEntrante("X", "Arepa grande",
                null, "Arepas", new BigDecimal("9500"), null, false, 0));
        assertEquals("AY-1", editado.codigo());
        assertFalse(editado.disponible());

        Mesa mesa = catalogo.crearMesa(id, new MesaEntrante(null, "Mesa 1", "Salón"));
        assertEquals("AY-1", mesa.codigoExterno());
        Mesa inactiva = catalogo.actualizarMesa(id, mesa.idMesa(), new MesaEntrante(null, "Mesa uno", null), false);
        assertEquals(mesa.token(), inactiva.token());
        assertFalse(inactiva.activa());
    }

    @Test
    void pedidoGeneralExigeDatosDelCliente() {
        cargarCatalogo();
        String tokenGeneral = empresas.porId(registrada.idEmpresa()).orElseThrow().tokenPedidos();
        List<ItemPedido> items = List.of(new ItemPedido(idProducto("A1"), 1, null));

        assertThrows(ReglaNegocioException.class,
                () -> publicos.crear(new NuevoPedido(null, tokenGeneral, items, null, null, null, "ip")));
        assertEquals(EstadoPedido.POR_CONFIRMAR,
                publicos.crear(new NuevoPedido(null, tokenGeneral, items, "Ana", "3001234567", null, "ip")).estado());
    }

    @Test
    void rechazaProductosDeOtraEmpresaTokensInvalidosYExcesoDeSolicitudes() {
        cargarCatalogo();
        String token = mesa().token();

        assertThrows(ReglaNegocioException.class, () -> publicos.crear(new NuevoPedido(token, null,
                List.of(new ItemPedido(999L, 1, null)), null, null, null, "ip")));
        assertThrows(NoEncontrado.class, () -> publicos.menuDeMesa("no-es-token"));
        assertThrows(ReglaNegocioException.class, () -> publicos.crear(new NuevoPedido(token, token,
                List.of(new ItemPedido(idProducto("A1"), 1, null)), null, null, null, "ip")));

        limitePermite.set(false);
        assertThrows(DemasiadasSolicitudes.class, () -> publicos.crear(new NuevoPedido(token, null,
                List.of(new ItemPedido(idProducto("A1"), 1, null)), null, null, null, "ip")));
    }

    @Test
    void licenciaBloqueadaCierraElMenuPublico() {
        cargarCatalogo();
        licencia.set(new Licencia("c1", "Arepas", LocalDate.of(2026, 11, 1), 5, 5, true, false));

        AccesoDenegado error = assertThrows(AccesoDenegado.class, () -> publicos.menuDeMesa(mesa().token()));
        assertEquals("Este restaurante no está recibiendo pedidos en este momento", error.getMessage());
    }
}
