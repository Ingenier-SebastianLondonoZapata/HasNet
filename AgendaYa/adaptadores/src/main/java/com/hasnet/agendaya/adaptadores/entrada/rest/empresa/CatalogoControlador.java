package com.hasnet.agendaya.adaptadores.entrada.rest.empresa;

import com.hasnet.agendaya.adaptadores.entrada.rest.EnlacesPublicos;
import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.MesaEntrante;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.ProductoEntrante;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo.ResumenSincronizacion;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import com.hasnet.agendaya.dominio.restaurante.Mesa;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresa")
public class CatalogoControlador {

    private final GestionCatalogo catalogo;
    private final EnlacesPublicos enlaces;

    public CatalogoControlador(GestionCatalogo catalogo, EnlacesPublicos enlaces) {
        this.catalogo = catalogo;
        this.enlaces = enlaces;
    }

    @GetMapping
    public EmpresaRespuesta empresa(Acceso acceso) {
        Empresa empresa = acceso.empresa();
        return new EmpresaRespuesta(empresa.idEmpresa(), empresa.nombre(), empresa.slug(), empresa.usaHasNet(),
                enlaces.general(empresa.tokenPedidos()));
    }

    @PutMapping("/menu")
    public ResumenSincronizacion sincronizarMenu(Acceso acceso, @RequestBody List<ProductoEntrante> productos) {
        acceso.exigirAdministrador();
        return catalogo.sincronizarMenu(acceso.idEmpresa(), productos);
    }

    @GetMapping("/menu")
    public List<ProductoRespuesta> productos(Acceso acceso) {
        return catalogo.productos(acceso.idEmpresa()).stream().map(ProductoRespuesta::de).toList();
    }

    @PostMapping("/menu/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoRespuesta crearProducto(Acceso acceso, @RequestBody ProductoEntrante producto) {
        acceso.exigirAdministrador();
        return ProductoRespuesta.de(catalogo.crearProducto(acceso.idEmpresa(), producto));
    }

    @PutMapping("/menu/productos/{idProducto}")
    public ProductoRespuesta actualizarProducto(Acceso acceso, @PathVariable long idProducto,
            @RequestBody ProductoEntrante producto) {
        acceso.exigirAdministrador();
        return ProductoRespuesta.de(catalogo.actualizarProducto(acceso.idEmpresa(), idProducto, producto));
    }

    @PutMapping("/menu/productos/{idProducto}/disponible")
    public ProductoRespuesta cambiarDisponible(Acceso acceso, @PathVariable long idProducto,
            @RequestBody CambioDisponible cambio) {
        return ProductoRespuesta.de(catalogo.cambiarDisponible(acceso.idEmpresa(), idProducto, cambio.disponible()));
    }

    @PutMapping("/mesas")
    public List<MesaRespuesta> sincronizarMesas(Acceso acceso, @RequestBody List<MesaEntrante> mesas) {
        acceso.exigirAdministrador();
        return catalogo.sincronizarMesas(acceso.idEmpresa(), mesas).stream().map(this::respuesta).toList();
    }

    @GetMapping("/mesas")
    public List<MesaRespuesta> mesas(Acceso acceso) {
        acceso.exigirAdministrador();
        return catalogo.mesas(acceso.idEmpresa()).stream().map(this::respuesta).toList();
    }

    @PostMapping("/mesas")
    @ResponseStatus(HttpStatus.CREATED)
    public MesaRespuesta crearMesa(Acceso acceso, @RequestBody MesaEntrante mesa) {
        acceso.exigirAdministrador();
        return respuesta(catalogo.crearMesa(acceso.idEmpresa(), mesa));
    }

    @PutMapping("/mesas/{idMesa}")
    public MesaRespuesta actualizarMesa(Acceso acceso, @PathVariable long idMesa, @RequestBody CambioMesa cambio) {
        acceso.exigirAdministrador();
        return respuesta(catalogo.actualizarMesa(acceso.idEmpresa(), idMesa,
                new MesaEntrante(null, cambio.nombre(), cambio.ubicacion()), cambio.activa() == null || cambio.activa()));
    }

    @PostMapping("/mesas/{idMesa}/token")
    public MesaRespuesta regenerarToken(Acceso acceso, @PathVariable long idMesa) {
        acceso.exigirAdministrador();
        return respuesta(catalogo.regenerarTokenMesa(acceso.idEmpresa(), idMesa));
    }

    @GetMapping(value = "/mesas/{idMesa}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrMesa(Acceso acceso, @PathVariable long idMesa,
            @RequestParam(defaultValue = "600") int tamano) {
        acceso.exigirAdministrador();
        Mesa mesa = catalogo.mesas(acceso.idEmpresa()).stream()
                .filter(m -> m.idMesa() == idMesa)
                .findFirst()
                .orElseThrow(() -> new NoEncontrado("No existe la mesa " + idMesa));
        return png(enlaces.mesa(mesa.token()), tamano);
    }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrGeneral(Acceso acceso, @RequestParam(defaultValue = "600") int tamano) {
        acceso.exigirAdministrador();
        return png(enlaces.general(acceso.empresa().tokenPedidos()), tamano);
    }

    private ResponseEntity<byte[]> png(String enlace, int tamano) {
        int lado = Math.max(200, Math.min(tamano, 2000));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(enlaces.qrPng(enlace, lado));
    }

    private MesaRespuesta respuesta(Mesa mesa) {
        return new MesaRespuesta(mesa.idMesa(), mesa.codigoExterno(), mesa.nombre(), mesa.ubicacion(), mesa.activa(),
                enlaces.mesa(mesa.token()));
    }

    public record EmpresaRespuesta(long idEmpresa, String nombre, String slug, boolean usaHasNet, String urlPedidos) {
    }

    public record MesaRespuesta(long idMesa, String codigoExterno, String nombre, String ubicacion, boolean activa,
            String url) {
    }

    public record CambioMesa(String nombre, String ubicacion, Boolean activa) {
    }

    public record CambioDisponible(boolean disponible) {
    }

    public record ProductoRespuesta(long idProducto, String codigo, String nombre, String descripcion, String categoria,
            BigDecimal precio, String imagenUrl, boolean disponible, int orden) {

        static ProductoRespuesta de(ProductoMenu p) {
            return new ProductoRespuesta(p.idProductoMenu(), p.codigo(), p.nombre(), p.descripcion(), p.categoria(),
                    p.precio(), p.imagenUrl(), p.disponible(), p.orden());
        }
    }
}
