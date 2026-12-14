package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMenu;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMesas;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class GestionCatalogoServicio implements GestionCatalogo {

    public static final int PRODUCTOS_MAXIMOS = 3000;
    public static final int MESAS_MAXIMAS = 300;
    private static final String PREFIJO_AUTOMATICO = "AY-";
    private static final Pattern CODIGO_AUTOMATICO = Pattern.compile("AY-(\\d{1,9})");

    private final RepositorioMenu menu;
    private final RepositorioMesas mesas;
    private final GeneradorTokens tokens;
    private final Transacciones transacciones;

    public GestionCatalogoServicio(RepositorioMenu menu, RepositorioMesas mesas, GeneradorTokens tokens,
            Transacciones transacciones) {
        this.menu = Objects.requireNonNull(menu);
        this.mesas = Objects.requireNonNull(mesas);
        this.tokens = Objects.requireNonNull(tokens);
        this.transacciones = Objects.requireNonNull(transacciones);
    }

    @Override
    public ResumenSincronizacion sincronizarMenu(long idEmpresa, List<ProductoEntrante> entrantes) {
        List<ProductoMenu> recibidos = convertirProductos(idEmpresa, entrantes);
        return transacciones.ejecutar(() -> {
            Map<String, ProductoMenu> actuales = menu.listar(idEmpresa).stream()
                    .collect(Collectors.toMap(ProductoMenu::codigo, Function.identity()));
            List<ProductoMenu> nuevos = new ArrayList<>();
            List<ProductoMenu> cambiados = new ArrayList<>();
            for (ProductoMenu recibido : recibidos) {
                ProductoMenu actual = actuales.remove(recibido.codigo());
                if (actual == null) {
                    nuevos.add(recibido);
                } else {
                    ProductoMenu conId = conId(recibido, actual.idProductoMenu());
                    if (!conId.equals(actual)) {
                        cambiados.add(conId);
                    }
                }
            }
            int actualizados = cambiados.size();
            int desactivados = 0;
            for (ProductoMenu sobrante : actuales.values()) {
                if (sobrante.disponible()) {
                    cambiados.add(conDisponible(sobrante, false));
                    desactivados++;
                }
            }
            menu.insertar(nuevos);
            menu.actualizar(cambiados);
            return new ResumenSincronizacion(nuevos.size(), actualizados, desactivados);
        });
    }

    @Override
    public List<ProductoMenu> productos(long idEmpresa) {
        return menu.listar(idEmpresa).stream()
                .sorted(Comparator.comparing(ProductoMenu::categoria).thenComparingInt(ProductoMenu::orden)
                        .thenComparing(ProductoMenu::nombre))
                .toList();
    }

    @Override
    public ProductoMenu crearProducto(long idEmpresa, ProductoEntrante entrante) {
        return transacciones.ejecutar(() -> {
            List<ProductoMenu> actuales = menu.listar(idEmpresa);
            if (actuales.size() >= PRODUCTOS_MAXIMOS) {
                throw new ReglaNegocioException("El menú admite máximo " + PRODUCTOS_MAXIMOS + " productos");
            }
            String codigo = vacioANulo(entrante.codigo()) == null
                    ? siguienteCodigo(actuales.stream().map(ProductoMenu::codigo).toList())
                    : texto(entrante.codigo(), "código", 60);
            if (actuales.stream().anyMatch(p -> p.codigo().equalsIgnoreCase(codigo))) {
                throw new ReglaNegocioException("Ya existe un producto con el código " + codigo);
            }
            menu.insertar(List.of(convertir(idEmpresa, null, codigo, entrante)));
            return menu.listar(idEmpresa).stream().filter(p -> p.codigo().equals(codigo)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("No se pudo leer el producto creado"));
        });
    }

    @Override
    public ProductoMenu actualizarProducto(long idEmpresa, long idProducto, ProductoEntrante entrante) {
        return transacciones.ejecutar(() -> {
            ProductoMenu actual = menu.listar(idEmpresa).stream()
                    .filter(p -> p.idProductoMenu() == idProducto).findFirst()
                    .orElseThrow(() -> new NoEncontrado("No existe el producto " + idProducto));
            ProductoMenu nuevo = convertir(idEmpresa, actual.idProductoMenu(), actual.codigo(), entrante);
            menu.actualizar(List.of(nuevo));
            return nuevo;
        });
    }

    @Override
    public ProductoMenu cambiarDisponible(long idEmpresa, long idProducto, boolean disponible) {
        ProductoMenu actual = menu.listar(idEmpresa).stream()
                .filter(p -> p.idProductoMenu() == idProducto).findFirst()
                .orElseThrow(() -> new NoEncontrado("No existe el producto " + idProducto));
        ProductoMenu nuevo = conDisponible(actual, disponible);
        menu.actualizar(List.of(nuevo));
        return nuevo;
    }

    @Override
    public List<Mesa> sincronizarMesas(long idEmpresa, List<MesaEntrante> entrantes) {
        List<MesaEntrante> recibidas = validarMesas(entrantes);
        return transacciones.ejecutar(() -> {
            Map<String, Mesa> actuales = mesas.listar(idEmpresa).stream()
                    .filter(m -> m.codigoExterno() != null)
                    .collect(Collectors.toMap(Mesa::codigoExterno, Function.identity()));
            for (MesaEntrante recibida : recibidas) {
                String codigo = recibida.codigoExterno().strip();
                String nombre = recibida.nombre().strip();
                String ubicacion = vacioANulo(recibida.ubicacion());
                Mesa actual = actuales.remove(codigo);
                if (actual == null) {
                    mesas.insertar(new Mesa(null, idEmpresa, codigo, nombre, ubicacion, tokens.nuevoToken(), true));
                } else {
                    Mesa nueva = new Mesa(actual.idMesa(), idEmpresa, codigo, nombre, ubicacion, actual.token(), true);
                    if (!nueva.equals(actual)) {
                        mesas.actualizar(nueva);
                    }
                }
            }
            for (Mesa sobrante : actuales.values()) {
                if (sobrante.activa()) {
                    mesas.actualizar(new Mesa(sobrante.idMesa(), idEmpresa, sobrante.codigoExterno(), sobrante.nombre(),
                            sobrante.ubicacion(), sobrante.token(), false));
                }
            }
            return mesas.listar(idEmpresa);
        });
    }

    @Override
    public List<Mesa> mesas(long idEmpresa) {
        return mesas.listar(idEmpresa);
    }

    @Override
    public Mesa crearMesa(long idEmpresa, MesaEntrante entrante) {
        return transacciones.ejecutar(() -> {
            List<Mesa> actuales = mesas.listar(idEmpresa);
            if (actuales.size() >= MESAS_MAXIMAS) {
                throw new ReglaNegocioException("Se admiten máximo " + MESAS_MAXIMAS + " mesas");
            }
            String codigo = vacioANulo(entrante.codigoExterno()) == null
                    ? siguienteCodigo(actuales.stream().map(Mesa::codigoExterno).filter(Objects::nonNull).toList())
                    : texto(entrante.codigoExterno(), "código", 30);
            if (actuales.stream().anyMatch(m -> codigo.equals(m.codigoExterno()))) {
                throw new ReglaNegocioException("Ya existe una mesa con el código " + codigo);
            }
            String nombre = texto(entrante.nombre(), "nombre", 60);
            String ubicacion = ubicacion(entrante.ubicacion());
            mesas.insertar(new Mesa(null, idEmpresa, codigo, nombre, ubicacion, tokens.nuevoToken(), true));
            return mesas.listar(idEmpresa).stream().filter(m -> codigo.equals(m.codigoExterno())).findFirst()
                    .orElseThrow(() -> new IllegalStateException("No se pudo leer la mesa creada"));
        });
    }

    @Override
    public Mesa actualizarMesa(long idEmpresa, long idMesa, MesaEntrante entrante, boolean activa) {
        Mesa actual = mesas.porId(idEmpresa, idMesa)
                .orElseThrow(() -> new NoEncontrado("No existe la mesa " + idMesa));
        Mesa nueva = new Mesa(actual.idMesa(), idEmpresa, actual.codigoExterno(), texto(entrante.nombre(), "nombre", 60),
                ubicacion(entrante.ubicacion()), actual.token(), activa);
        mesas.actualizar(nueva);
        return nueva;
    }

    @Override
    public Mesa regenerarTokenMesa(long idEmpresa, long idMesa) {
        Mesa actual = mesas.porId(idEmpresa, idMesa)
                .orElseThrow(() -> new NoEncontrado("No existe la mesa " + idMesa));
        Mesa nueva = new Mesa(actual.idMesa(), idEmpresa, actual.codigoExterno(), actual.nombre(), actual.ubicacion(),
                tokens.nuevoToken(), actual.activa());
        mesas.actualizar(nueva);
        return nueva;
    }

    private List<ProductoMenu> convertirProductos(long idEmpresa, List<ProductoEntrante> entrantes) {
        if (entrantes == null) {
            throw new ReglaNegocioException("Debe enviar la lista de productos");
        }
        if (entrantes.size() > PRODUCTOS_MAXIMOS) {
            throw new ReglaNegocioException("El menú admite máximo " + PRODUCTOS_MAXIMOS + " productos");
        }
        Set<String> codigos = new HashSet<>();
        List<ProductoMenu> productos = new ArrayList<>();
        for (ProductoEntrante entrante : entrantes) {
            String codigo = texto(entrante.codigo(), "codigo", 60);
            if (!codigos.add(codigo)) {
                throw new ReglaNegocioException("El código " + codigo + " está repetido");
            }
            productos.add(convertir(idEmpresa, null, codigo, entrante));
        }
        return productos;
    }

    private static ProductoMenu convertir(long idEmpresa, Long id, String codigo, ProductoEntrante entrante) {
        if (entrante.precio() == null) {
            throw new ReglaNegocioException("El producto " + codigo + " no tiene precio");
        }
        String imagen = recortar(entrante.imagenUrl(), 500);
        if (imagen != null && !imagen.startsWith("https://")) {
            throw new ReglaNegocioException("La imagen del producto " + codigo + " debe ser una dirección https://");
        }
        return new ProductoMenu(id, idEmpresa, codigo, texto(entrante.nombre(), "nombre", 150),
                recortar(entrante.descripcion(), 500), recortar(entrante.categoria(), 80),
                entrante.precio().setScale(2, RoundingMode.HALF_UP), imagen,
                entrante.disponible() == null || entrante.disponible(),
                entrante.orden() == null ? 0 : entrante.orden());
    }

    private static List<MesaEntrante> validarMesas(List<MesaEntrante> entrantes) {
        if (entrantes == null) {
            throw new ReglaNegocioException("Debe enviar la lista de mesas");
        }
        if (entrantes.size() > MESAS_MAXIMAS) {
            throw new ReglaNegocioException("Se admiten máximo " + MESAS_MAXIMAS + " mesas");
        }
        Set<String> codigos = new HashSet<>();
        for (MesaEntrante entrante : entrantes) {
            String codigo = texto(entrante.codigoExterno(), "codigoExterno", 30);
            texto(entrante.nombre(), "nombre", 60);
            ubicacion(entrante.ubicacion());
            if (!codigos.add(codigo)) {
                throw new ReglaNegocioException("La mesa " + codigo + " está repetida");
            }
        }
        return entrantes;
    }

    private static String siguienteCodigo(Collection<String> existentes) {
        int mayor = 0;
        for (String codigo : existentes) {
            Matcher m = CODIGO_AUTOMATICO.matcher(codigo);
            if (m.matches()) {
                mayor = Math.max(mayor, Integer.parseInt(m.group(1)));
            }
        }
        return PREFIJO_AUTOMATICO + (mayor + 1);
    }

    private static String ubicacion(String valor) {
        String limpio = vacioANulo(valor);
        if (limpio != null && limpio.length() > 100) {
            throw new ReglaNegocioException("La ubicación admite máximo 100 caracteres");
        }
        return limpio;
    }

    private static ProductoMenu conId(ProductoMenu producto, Long id) {
        return new ProductoMenu(id, producto.idEmpresa(), producto.codigo(), producto.nombre(), producto.descripcion(),
                producto.categoria(), producto.precio(), producto.imagenUrl(), producto.disponible(), producto.orden());
    }

    private static ProductoMenu conDisponible(ProductoMenu producto, boolean disponible) {
        return new ProductoMenu(producto.idProductoMenu(), producto.idEmpresa(), producto.codigo(), producto.nombre(),
                producto.descripcion(), producto.categoria(), producto.precio(), producto.imagenUrl(), disponible,
                producto.orden());
    }

    private static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio");
        }
        String limpio = valor.strip();
        if (limpio.length() > maximo) {
            throw new ReglaNegocioException("El campo " + campo + " admite máximo " + maximo + " caracteres: " + limpio);
        }
        return limpio;
    }

    private static String recortar(String valor, int maximo) {
        String limpio = vacioANulo(valor);
        return limpio == null || limpio.length() <= maximo ? limpio : limpio.substring(0, maximo);
    }

    private static String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }
}
