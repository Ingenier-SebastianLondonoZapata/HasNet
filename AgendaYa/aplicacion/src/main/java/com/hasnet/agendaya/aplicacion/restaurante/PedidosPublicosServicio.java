package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.DemasiadasSolicitudes;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.LimitadorSolicitudes;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEventos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMenu;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMesas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioPedidos;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import com.hasnet.agendaya.dominio.restaurante.Evento;
import com.hasnet.agendaya.dominio.restaurante.LineaPedido;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import com.hasnet.agendaya.dominio.restaurante.TipoPedido;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PedidosPublicosServicio implements PedidosPublicos {

    private static final String NO_DISPONIBLE = "Este restaurante no está recibiendo pedidos en este momento";

    private final RepositorioEmpresas empresas;
    private final RepositorioMesas mesas;
    private final RepositorioMenu menu;
    private final RepositorioPedidos pedidos;
    private final RepositorioEventos eventos;
    private final VerificadorLicencia verificador;
    private final GeneradorTokens tokens;
    private final LimitadorSolicitudes limitador;
    private final Transacciones transacciones;
    private final Clock reloj;

    public PedidosPublicosServicio(RepositorioEmpresas empresas, RepositorioMesas mesas, RepositorioMenu menu,
            RepositorioPedidos pedidos, RepositorioEventos eventos, VerificadorLicencia verificador,
            GeneradorTokens tokens, LimitadorSolicitudes limitador, Transacciones transacciones, Clock reloj) {
        this.empresas = Objects.requireNonNull(empresas);
        this.mesas = Objects.requireNonNull(mesas);
        this.menu = Objects.requireNonNull(menu);
        this.pedidos = Objects.requireNonNull(pedidos);
        this.eventos = Objects.requireNonNull(eventos);
        this.verificador = Objects.requireNonNull(verificador);
        this.tokens = Objects.requireNonNull(tokens);
        this.limitador = Objects.requireNonNull(limitador);
        this.transacciones = Objects.requireNonNull(transacciones);
        this.reloj = Objects.requireNonNull(reloj);
    }

    @Override
    public MenuPublico menuDeMesa(String tokenMesa) {
        Mesa mesa = mesaActiva(tokenMesa);
        Empresa empresa = empresaDisponible(empresas.porId(mesa.idEmpresa()));
        return armarMenu(empresa, mesa.nombre(), TipoPedido.MESA);
    }

    @Override
    public MenuPublico menuGeneral(String tokenEmpresa) {
        Empresa empresa = empresaDisponible(Tokens.valido(tokenEmpresa)
                ? empresas.porTokenPedidos(tokenEmpresa) : java.util.Optional.empty());
        return armarMenu(empresa, null, TipoPedido.GENERAL);
    }

    @Override
    public PedidoRegistrado crear(NuevoPedido nuevo) {
        boolean porMesa = nuevo.tokenMesa() != null && !nuevo.tokenMesa().isBlank();
        boolean general = nuevo.tokenEmpresa() != null && !nuevo.tokenEmpresa().isBlank();
        if (porMesa == general) {
            throw new ReglaNegocioException("El pedido debe indicar la mesa o el código general del restaurante");
        }
        String tokenOrigen = porMesa ? nuevo.tokenMesa() : nuevo.tokenEmpresa();
        if (!limitador.permitir(nuevo.origen() + "|" + tokenOrigen)) {
            throw new DemasiadasSolicitudes("Has enviado varios pedidos seguidos, espera unos minutos e intenta de nuevo");
        }
        Mesa mesa = porMesa ? mesaActiva(nuevo.tokenMesa()) : null;
        Empresa empresa = porMesa
                ? empresaDisponible(empresas.porId(mesa.idEmpresa()))
                : empresaDisponible(Tokens.valido(nuevo.tokenEmpresa())
                        ? empresas.porTokenPedidos(nuevo.tokenEmpresa()) : java.util.Optional.empty());
        List<ItemPedido> items = nuevo.items() == null ? List.of() : nuevo.items();
        if (items.size() > Pedido.LINEAS_MAXIMAS) {
            throw new ReglaNegocioException("El pedido no puede tener más de " + Pedido.LINEAS_MAXIMAS + " productos distintos");
        }
        Set<Long> ids = items.stream().map(ItemPedido::idProductoMenu).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, ProductoMenu> productos = ids.isEmpty() ? Map.of()
                : menu.porIds(empresa.idEmpresa(), ids).stream()
                        .collect(Collectors.toMap(ProductoMenu::idProductoMenu, Function.identity()));
        List<LineaPedido> lineas = new ArrayList<>();
        for (ItemPedido item : items) {
            ProductoMenu producto = item.idProductoMenu() == null ? null : productos.get(item.idProductoMenu());
            if (producto == null) {
                throw new ReglaNegocioException("Uno de los productos ya no está en el menú, actualiza la página");
            }
            if (item.cantidad() == null) {
                throw new ReglaNegocioException("Falta la cantidad de " + producto.nombre());
            }
            lineas.add(LineaPedido.de(producto, item.cantidad(), item.observacion()));
        }
        Pedido pedido = Pedido.nuevo(empresa, mesa, lineas, nuevo.nombreCliente(), nuevo.telefonoCliente(),
                nuevo.observaciones(), tokens.nuevoToken(), LocalDateTime.now(reloj));
        Pedido guardado = transacciones.ejecutar(() -> {
            Pedido conId = pedido.conId(pedidos.guardar(pedido));
            eventos.registrar(Evento.pedidoCreado(conId));
            return conId;
        });
        return new PedidoRegistrado(guardado.tokenSeguimiento(), guardado.estado(), guardado.total());
    }

    @Override
    public Pedido seguimiento(String tokenSeguimiento) {
        if (!Tokens.valido(tokenSeguimiento)) {
            throw new NoEncontrado("No se encontró el pedido");
        }
        return pedidos.porTokenSeguimiento(tokenSeguimiento)
                .orElseThrow(() -> new NoEncontrado("No se encontró el pedido"));
    }

    private Mesa mesaActiva(String token) {
        if (!Tokens.valido(token)) {
            throw new NoEncontrado("El código QR no es válido");
        }
        Mesa mesa = mesas.porToken(token).orElseThrow(() -> new NoEncontrado("El código QR no es válido"));
        if (!mesa.activa()) {
            throw new NoEncontrado("Esta mesa no está habilitada para pedidos");
        }
        return mesa;
    }

    private Empresa empresaDisponible(java.util.Optional<Empresa> encontrada) {
        Empresa empresa = encontrada.orElseThrow(() -> new NoEncontrado("El código QR no es válido"));
        if (!empresa.activa()) {
            throw new AccesoDenegado(NO_DISPONIBLE);
        }
        try {
            verificador.exigirRestaurante(empresa.idCliente());
        } catch (AccesoDenegado e) {
            throw new AccesoDenegado(NO_DISPONIBLE);
        }
        return empresa;
    }

    private MenuPublico armarMenu(Empresa empresa, String nombreMesa, TipoPedido tipo) {
        Map<String, List<ProductoMenu>> porCategoria = menu.disponibles(empresa.idEmpresa()).stream()
                .sorted(Comparator.comparing(ProductoMenu::categoria)
                        .thenComparingInt(ProductoMenu::orden)
                        .thenComparing(ProductoMenu::nombre))
                .collect(Collectors.groupingBy(ProductoMenu::categoria, LinkedHashMap::new, Collectors.toList()));
        List<CategoriaMenu> categorias = porCategoria.entrySet().stream()
                .map(e -> new CategoriaMenu(e.getKey(), e.getValue()))
                .toList();
        return new MenuPublico(empresa.nombre(), nombreMesa, tipo, categorias);
    }
}
