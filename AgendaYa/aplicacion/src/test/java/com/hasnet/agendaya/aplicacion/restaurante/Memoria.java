package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEventos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMenu;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMesas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioPedidos;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import com.hasnet.agendaya.dominio.restaurante.EstadoPedido;
import com.hasnet.agendaya.dominio.restaurante.Evento;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

public final class Memoria {

    private Memoria() {
    }

    public static final class Tokens implements GeneradorTokens {
        private final AtomicLong contador = new AtomicLong();

        @Override
        public String nuevoToken() {
            return String.format("%032x", contador.incrementAndGet());
        }

        @Override
        public String nuevaClave() {
            return "clave-" + contador.incrementAndGet();
        }

        @Override
        public String huella(String clave) {
            return "h:" + clave;
        }
    }

    public static final class SinTransaccion implements Transacciones {
        @Override
        public <T> T ejecutar(Supplier<T> trabajo) {
            return trabajo.get();
        }
    }

    public static final class Empresas implements RepositorioEmpresas {
        final Map<Long, Empresa> datos = new LinkedHashMap<>();
        final Map<Long, String> huellas = new LinkedHashMap<>();

        @Override
        public Optional<Empresa> porId(long idEmpresa) {
            return Optional.ofNullable(datos.get(idEmpresa));
        }

        @Override
        public Optional<Empresa> porTokenPedidos(String token) {
            return datos.values().stream().filter(e -> e.tokenPedidos().equals(token)).findFirst();
        }

        @Override
        public Optional<Empresa> porHuellaClaveApi(String huella) {
            return huellas.entrySet().stream().filter(e -> e.getValue().equals(huella))
                    .map(e -> datos.get(e.getKey())).findFirst();
        }

        @Override
        public boolean existeClienteYNit(String idCliente, String nit) {
            return datos.values().stream().anyMatch(e -> e.idCliente().equals(idCliente) && e.nit().equals(nit));
        }

        @Override
        public boolean existeSlug(String slug) {
            return datos.values().stream().anyMatch(e -> e.slug().equals(slug));
        }

        @Override
        public long registrar(Empresa empresa, String huella) {
            long id = datos.size() + 1L;
            datos.put(id, new Empresa(id, empresa.idCliente(), empresa.nit(), empresa.nombre(), empresa.slug(),
                    empresa.tokenPedidos(), empresa.usaHasNet(), empresa.activa()));
            huellas.put(id, huella);
            return id;
        }

        @Override
        public void cambiarHuellaClaveApi(long idEmpresa, String huella) {
            huellas.put(idEmpresa, huella);
        }
    }

    public static final class Mesas implements RepositorioMesas {
        final Map<Long, Mesa> datos = new LinkedHashMap<>();

        @Override
        public Optional<Mesa> porToken(String token) {
            return datos.values().stream().filter(m -> m.token().equals(token)).findFirst();
        }

        @Override
        public Optional<Mesa> porId(long idEmpresa, long idMesa) {
            return Optional.ofNullable(datos.get(idMesa)).filter(m -> m.idEmpresa() == idEmpresa);
        }

        @Override
        public List<Mesa> listar(long idEmpresa) {
            return datos.values().stream().filter(m -> m.idEmpresa() == idEmpresa).toList();
        }

        @Override
        public void insertar(Mesa mesa) {
            long id = datos.size() + 1L;
            datos.put(id, new Mesa(id, mesa.idEmpresa(), mesa.codigoExterno(), mesa.nombre(), mesa.ubicacion(),
                    mesa.token(), mesa.activa()));
        }

        @Override
        public void actualizar(Mesa mesa) {
            datos.put(mesa.idMesa(), mesa);
        }
    }

    public static final class Menu implements RepositorioMenu {
        final Map<Long, ProductoMenu> datos = new LinkedHashMap<>();

        @Override
        public List<ProductoMenu> listar(long idEmpresa) {
            return datos.values().stream().filter(p -> p.idEmpresa() == idEmpresa).toList();
        }

        @Override
        public List<ProductoMenu> disponibles(long idEmpresa) {
            return listar(idEmpresa).stream().filter(ProductoMenu::disponible).toList();
        }

        @Override
        public List<ProductoMenu> porIds(long idEmpresa, Collection<Long> ids) {
            return listar(idEmpresa).stream().filter(p -> ids.contains(p.idProductoMenu())).toList();
        }

        @Override
        public void insertar(List<ProductoMenu> productos) {
            for (ProductoMenu p : productos) {
                long id = datos.size() + 1L;
                datos.put(id, new ProductoMenu(id, p.idEmpresa(), p.codigo(), p.nombre(), p.descripcion(),
                        p.categoria(), p.precio(), p.imagenUrl(), p.disponible(), p.orden()));
            }
        }

        @Override
        public void actualizar(List<ProductoMenu> productos) {
            productos.forEach(p -> datos.put(p.idProductoMenu(), p));
        }
    }

    public static final class Pedidos implements RepositorioPedidos {
        final Map<Long, Pedido> datos = new LinkedHashMap<>();

        @Override
        public long guardar(Pedido pedido) {
            long id = datos.size() + 1L;
            datos.put(id, pedido.conId(id));
            return id;
        }

        @Override
        public Optional<Pedido> porId(long idEmpresa, long idPedido) {
            return Optional.ofNullable(datos.get(idPedido)).filter(p -> p.idEmpresa() == idEmpresa);
        }

        @Override
        public Optional<Pedido> porTokenSeguimiento(String token) {
            return datos.values().stream().filter(p -> p.tokenSeguimiento().equals(token)).findFirst();
        }

        @Override
        public List<Pedido> recientes(long idEmpresa, LocalDateTime desde, int limite) {
            return datos.values().stream()
                    .filter(p -> p.idEmpresa() == idEmpresa && !p.fechaCreacion().isBefore(desde))
                    .sorted((a, b) -> Long.compare(b.idPedido(), a.idPedido()))
                    .limit(limite).toList();
        }

        @Override
        public void actualizarEstado(long idPedido, EstadoPedido estado) {
            Pedido p = datos.get(idPedido);
            datos.put(idPedido, estado == EstadoPedido.CONFIRMADO ? p.confirmar() : p.rechazar());
        }
    }

    public static final class Eventos implements RepositorioEventos {
        final List<Evento> pendientes = new ArrayList<>();

        @Override
        public void registrar(Evento evento) {
            pendientes.add(new Evento(pendientes.size() + 1L, evento.idEmpresa(), evento.tipo(), evento.idReferencia(),
                    evento.fechaCreacion()));
        }

        @Override
        public List<Evento> pendientes(long idEmpresa, int limite) {
            return pendientes.stream().filter(e -> e.idEmpresa() == idEmpresa).limit(limite).toList();
        }

        @Override
        public boolean marcarEntregado(long idEmpresa, long idEvento, LocalDateTime fecha) {
            return pendientes.removeIf(e -> e.idEmpresa() == idEmpresa && e.idEvento() == idEvento);
        }
    }
}
