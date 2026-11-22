package Modelo.Usuarios;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class ModeloUsuarioSesion {

    private final String usuario;
    private final String nombre;
    private final Set<PermisoUsuario> permisos;

    private ModeloUsuarioSesion(String usuario, String nombre, Set<PermisoUsuario> permisos) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.permisos = Collections.unmodifiableSet(permisos);
    }

    public static ModeloUsuarioSesion desde(ModeloUsuario modelo) {
        if (modelo == null) {
            return vacio();
        }
        Set<PermisoUsuario> concedidos = EnumSet.noneOf(PermisoUsuario.class);
        for (PermisoUsuario permiso : PermisoUsuario.values()) {
            if (modelo.tienePermiso(permiso)) {
                concedidos.add(permiso);
            }
        }
        return new ModeloUsuarioSesion(modelo.getUsuario(), modelo.getNombre(), concedidos);
    }

    public static ModeloUsuarioSesion vacio() {
        return new ModeloUsuarioSesion(null, null, EnumSet.noneOf(PermisoUsuario.class));
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean existe() {
        return usuario != null;
    }

    public boolean tienePermiso(PermisoUsuario permiso) {
        return permisos.contains(permiso);
    }

    public boolean isFacturas() {
        return tienePermiso(PermisoUsuario.FACTURAS);
    }

    public boolean isCongeladas() {
        return tienePermiso(PermisoUsuario.CONGELADAS);
    }

    public boolean isDomicilios() {
        return tienePermiso(PermisoUsuario.DOMICILIOS);
    }

    public boolean isCotizaciones() {
        return tienePermiso(PermisoUsuario.COTIZACIONES);
    }

    public boolean isPlanSepares() {
        return tienePermiso(PermisoUsuario.PLAN_SEPARES);
    }

    public boolean isCreditos() {
        return tienePermiso(PermisoUsuario.CREDITOS);
    }

    public boolean isPedidos() {
        return tienePermiso(PermisoUsuario.PEDIDOS);
    }

    public boolean isOrdenesServicio() {
        return tienePermiso(PermisoUsuario.ORDENES_SERVICIO);
    }

    public boolean isAnulaciones() {
        return tienePermiso(PermisoUsuario.ANULACIONES);
    }

    public boolean isReimpresion() {
        return tienePermiso(PermisoUsuario.REIMPRESION);
    }

    public boolean isReportesVentas() {
        return tienePermiso(PermisoUsuario.REPORTE_VENTAS);
    }

    public boolean isReporteVentasAnuladas() {
        return tienePermiso(PermisoUsuario.REPORTE_VENTAS_ANULADAS);
    }

    public boolean isReporteCotizaciones() {
        return tienePermiso(PermisoUsuario.REPORTE_COTIZACIONES);
    }

    public boolean isReportePlanSepares() {
        return tienePermiso(PermisoUsuario.REPORTE_PLAN_SEPARES);
    }

    public boolean isReporteCreditos() {
        return tienePermiso(PermisoUsuario.REPORTE_CREDITOS);
    }

    public boolean isReporteOrdenesServicio() {
        return tienePermiso(PermisoUsuario.REPORTE_ORDENES_SERVICIO);
    }

    public boolean isReporteIvasVentas() {
        return tienePermiso(PermisoUsuario.REPORTE_IVAS_VENTAS);
    }

    public boolean isReporteDia() {
        return tienePermiso(PermisoUsuario.REPORTE_DIA);
    }

    public boolean isCreacionProductos() {
        return tienePermiso(PermisoUsuario.CREACION_PRODUCTOS);
    }

    public boolean isOrdenesCompras() {
        return tienePermiso(PermisoUsuario.ORDENES_COMPRAS);
    }

    public boolean isCompras() {
        return tienePermiso(PermisoUsuario.COMPRAS);
    }

    public boolean isTrasladosExternos() {
        return tienePermiso(PermisoUsuario.TRASLADOS_EXTERNOS);
    }

    public boolean isTrasladosInternos() {
        return tienePermiso(PermisoUsuario.TRASLADOS_INTERNOS);
    }

    public boolean isAjustesEntrada() {
        return tienePermiso(PermisoUsuario.AJUSTES_ENTRADA);
    }

    public boolean isAjustesSalida() {
        return tienePermiso(PermisoUsuario.AJUSTES_SALIDA);
    }

    public boolean isGrupos() {
        return tienePermiso(PermisoUsuario.GRUPOS);
    }

    public boolean isDisenos() {
        return tienePermiso(PermisoUsuario.DISENOS);
    }

    public boolean isArmados() {
        return tienePermiso(PermisoUsuario.ARMADOS);
    }

    public boolean isInventarioInicial() {
        return tienePermiso(PermisoUsuario.INVENTARIO_INICIAL);
    }

    public boolean isReporteProductos() {
        return tienePermiso(PermisoUsuario.REPORTE_PRODUCTOS);
    }

    public boolean isReporteCompras() {
        return tienePermiso(PermisoUsuario.REPORTE_COMPRAS);
    }

    public boolean isReporteAjustes() {
        return tienePermiso(PermisoUsuario.REPORTE_AJUSTES);
    }

    public boolean isReporteOrdenCompras() {
        return tienePermiso(PermisoUsuario.REPORTE_ORDEN_COMPRAS);
    }

    public boolean isReporteInventario() {
        return tienePermiso(PermisoUsuario.REPORTE_INVENTARIO);
    }

    public boolean isReporteTrasladoInterno() {
        return tienePermiso(PermisoUsuario.REPORTE_TRASLADO_INTERNO);
    }

    public boolean isReporteTrasladoExterno() {
        return tienePermiso(PermisoUsuario.REPORTE_TRASLADO_EXTERNO);
    }

    public boolean isReporteIvasCompras() {
        return tienePermiso(PermisoUsuario.REPORTE_IVAS_COMPRAS);
    }

    public boolean isReporteMovimientoSerial() {
        return tienePermiso(PermisoUsuario.REPORTE_MOVIMIENTO_SERIAL);
    }

    public boolean isCrearClientes() {
        return tienePermiso(PermisoUsuario.CREAR_CLIENTES);
    }

    public boolean isCrearProveedor() {
        return tienePermiso(PermisoUsuario.CREAR_PROVEEDOR);
    }

    public boolean isCrearEmpleado() {
        return tienePermiso(PermisoUsuario.CREAR_EMPLEADO);
    }

    public boolean isClientesPrestamos() {
        return tienePermiso(PermisoUsuario.CLIENTES_PRESTAMOS);
    }

    public boolean isReporteClientes() {
        return tienePermiso(PermisoUsuario.REPORTE_CLIENTES);
    }

    public boolean isReporteProveedor() {
        return tienePermiso(PermisoUsuario.REPORTE_PROVEEDOR);
    }

    public boolean isReporteEmpleados() {
        return tienePermiso(PermisoUsuario.REPORTE_EMPLEADOS);
    }

    public boolean isReporteCumpleanos() {
        return tienePermiso(PermisoUsuario.REPORTE_CUMPLEANOS);
    }

    public boolean isAbonosCxC() {
        return tienePermiso(PermisoUsuario.ABONOS_CXC);
    }

    public boolean isAbonosCxP() {
        return tienePermiso(PermisoUsuario.ABONOS_CXP);
    }

    public boolean isNotasCredito() {
        return tienePermiso(PermisoUsuario.NOTAS_CREDITO);
    }

    public boolean isNotasDebito() {
        return tienePermiso(PermisoUsuario.NOTAS_DEBITO);
    }

    public boolean isReporteCarteraCxC() {
        return tienePermiso(PermisoUsuario.REPORTE_CARTERA_CXC);
    }

    public boolean isReporteAbonosCxC() {
        return tienePermiso(PermisoUsuario.REPORTE_ABONOS_CXC);
    }

    public boolean isReporteCarteraCxP() {
        return tienePermiso(PermisoUsuario.REPORTE_CARTERA_CXP);
    }

    public boolean isReporteAbonosCxP() {
        return tienePermiso(PermisoUsuario.REPORTE_ABONOS_CXP);
    }

    public boolean isReporteNotasCredito() {
        return tienePermiso(PermisoUsuario.REPORTE_NOTAS_CREDITO);
    }

    public boolean isReporteNotasDebito() {
        return tienePermiso(PermisoUsuario.REPORTE_NOTAS_DEBITO);
    }

    public boolean isCodigos() {
        return tienePermiso(PermisoUsuario.CODIGOS);
    }

    public boolean isEgresos() {
        return tienePermiso(PermisoUsuario.EGRESOS);
    }

    public boolean isCuadreCaja() {
        return tienePermiso(PermisoUsuario.CUADRE_CAJA);
    }

    public boolean isReporteEgresos() {
        return tienePermiso(PermisoUsuario.REPORTE_EGRESOS);
    }

    public boolean isReporteCuadreCaja() {
        return tienePermiso(PermisoUsuario.REPORTE_CUADRE_CAJA);
    }

    public boolean isRegistrarAgenda() {
        return tienePermiso(PermisoUsuario.REGISTRAR_AGENDA);
    }

    public boolean isReportesAgenda() {
        return tienePermiso(PermisoUsuario.REPORTES_AGENDA);
    }

    public boolean isOrdenesServicioMedica() {
        return tienePermiso(PermisoUsuario.ORDEN_SERVICIO_MEDICO);
    }

    public boolean isHistoria() {
        return tienePermiso(PermisoUsuario.HISTORIA_CLINICA_MEDICO);
    }

    public boolean isFormatosMedicas() {
        return tienePermiso(PermisoUsuario.FORMATOS_MEDICO);
    }

    public boolean isConvenio() {
        return tienePermiso(PermisoUsuario.CONVENIO);
    }

    public boolean isNotaEnfermaria() {
        return tienePermiso(PermisoUsuario.NOTA_ENFERMERIA);
    }

    public boolean isMedicamentos() {
        return tienePermiso(PermisoUsuario.MEDICAMENTOS);
    }

    public boolean isReporteOrdenes() {
        return tienePermiso(PermisoUsuario.REPORTE_ORDENES_MEDICAS);
    }

    public boolean isReporteFormulas() {
        return tienePermiso(PermisoUsuario.REPORTE_FORMULAS);
    }

    public boolean isCertificadoEstudiante() {
        return tienePermiso(PermisoUsuario.CERTIFICADO_ESTUDIANTE);
    }

    public boolean isCertificadoMedico() {
        return tienePermiso(PermisoUsuario.CERTIFICADO_MEDICO);
    }

    public boolean isCertificadoOyS() {
        return tienePermiso(PermisoUsuario.CERTIFICADO_OYS);
    }

    public boolean isMascotas() {
        return tienePermiso(PermisoUsuario.MASCOTAS);
    }

    public boolean isHistoriaClinica() {
        return tienePermiso(PermisoUsuario.HISTORIA_CLINICA);
    }

    public boolean isGuarderia() {
        return tienePermiso(PermisoUsuario.GUARDERIA);
    }

    public boolean isPeluqueria() {
        return tienePermiso(PermisoUsuario.PELUQUERIA);
    }

    public boolean isHospitalizacion() {
        return tienePermiso(PermisoUsuario.HOSPITALIZACION);
    }

    public boolean isAlertas() {
        return tienePermiso(PermisoUsuario.ALERTAS);
    }

    public boolean isReporteMascotas() {
        return tienePermiso(PermisoUsuario.REPORTE_MASCOTAS);
    }

    public boolean isReporteGuarderia() {
        return tienePermiso(PermisoUsuario.REPORTE_GUARDERIA);
    }

    public boolean isReportePeluqueria() {
        return tienePermiso(PermisoUsuario.REPORTE_PELUQUERIA);
    }

    public boolean isReporteHospitalizacion() {
        return tienePermiso(PermisoUsuario.REPORTE_HOSPITALIZACION);
    }

    public boolean isFormatos() {
        return tienePermiso(PermisoUsuario.FORMATOS);
    }
}