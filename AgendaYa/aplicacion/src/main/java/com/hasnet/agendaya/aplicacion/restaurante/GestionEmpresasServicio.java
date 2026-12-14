package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.NoAutenticado;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import java.util.Objects;
import java.util.regex.Pattern;

public class GestionEmpresasServicio implements GestionEmpresas {

    private static final Pattern SLUG = Pattern.compile("[a-z0-9](?:[a-z0-9-]{1,78}[a-z0-9])");

    private final RepositorioEmpresas empresas;
    private final GeneradorTokens tokens;
    private final VerificadorLicencia verificador;

    public GestionEmpresasServicio(RepositorioEmpresas empresas, GeneradorTokens tokens, VerificadorLicencia verificador) {
        this.empresas = Objects.requireNonNull(empresas);
        this.tokens = Objects.requireNonNull(tokens);
        this.verificador = Objects.requireNonNull(verificador);
    }

    @Override
    public EmpresaRegistrada registrar(NuevaEmpresa nueva) {
        String idCliente = obligatorio(nueva.idCliente(), "idCliente", 50);
        String nit = obligatorio(nueva.nit(), "nit", 50);
        String nombre = obligatorio(nueva.nombre(), "nombre", 150);
        String slug = obligatorio(nueva.slug(), "slug", 80).toLowerCase();
        if (!SLUG.matcher(slug).matches()) {
            throw new ReglaNegocioException("El slug solo admite minúsculas, números y guiones (3 a 80 caracteres)");
        }
        verificador.exigirRestaurante(idCliente);
        if (empresas.existeClienteYNit(idCliente, nit)) {
            throw new ReglaNegocioException("Ya existe una empresa con ese cliente y NIT");
        }
        if (empresas.existeSlug(slug)) {
            throw new ReglaNegocioException("El slug " + slug + " ya está en uso");
        }
        String tokenPedidos = tokens.nuevoToken();
        String claveApi = tokens.nuevaClave();
        Empresa empresa = new Empresa(null, idCliente, nit, nombre, slug, tokenPedidos, nueva.usaHasNet(), true);
        long idEmpresa = empresas.registrar(empresa, tokens.huella(claveApi));
        return new EmpresaRegistrada(idEmpresa, slug, tokenPedidos, claveApi);
    }

    @Override
    public String regenerarClaveApi(long idEmpresa) {
        empresas.porId(idEmpresa).orElseThrow(() -> new NoEncontrado("No existe la empresa " + idEmpresa));
        String claveApi = tokens.nuevaClave();
        empresas.cambiarHuellaClaveApi(idEmpresa, tokens.huella(claveApi));
        return claveApi;
    }

    @Override
    public Empresa autenticar(String claveApi) {
        if (claveApi == null || claveApi.isBlank()) {
            throw new NoAutenticado("Falta la clave de la empresa");
        }
        Empresa empresa = empresas.porHuellaClaveApi(tokens.huella(claveApi.strip()))
                .orElseThrow(() -> new NoAutenticado("La clave de la empresa no es válida"));
        if (!empresa.activa()) {
            throw new AccesoDenegado("La empresa está inactiva en Agenda Ya");
        }
        verificador.exigirRestaurante(empresa.idCliente());
        return empresa;
    }

    private static String obligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio");
        }
        String limpio = valor.strip();
        if (limpio.length() > maximo) {
            throw new ReglaNegocioException("El campo " + campo + " admite máximo " + maximo + " caracteres");
        }
        return limpio;
    }
}
