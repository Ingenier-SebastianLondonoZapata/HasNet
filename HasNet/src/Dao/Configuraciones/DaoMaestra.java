package Dao.Configuraciones;

import Modelo.Maestra.ModeloMaestraGeneral;
import Modelo.Maestra.ModeloMaestraImpresiones;
import Utilidades.BaseDatos.MySql_connection;
import Utilidades.Constantes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DaoMaestra {

    private Connection conexion() {
        return MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();
    }

    /**
     * Guarda la bodega por defecto (se llama al GUARDAR la maestra).
     */
    public boolean actualizarBodega(String codigo) {
        try (PreparedStatement stmt = conexion().prepareStatement("UPDATE bdMaestra SET bodega = ? WHERE Id = 1")) {
            stmt.setString(1, codigo == null ? "" : codigo.trim());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar la bodega predeterminada: " + e.getMessage());
            return false;
        }
    }

    /**
     * Número de turno actual (restaurante). Antes se leía de la columna
     * turno1, que se renombró a turnoConsecutivo.
     */
    public int obtenerTurnoConsecutivo() {
        try (PreparedStatement stmt = conexion().prepareStatement("SELECT turnoConsecutivo FROM bdMaestra WHERE Id = 1");
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt("turnoConsecutivo") : 0;
        } catch (SQLException e) {
            System.err.println("Error al obtener el turno: " + e.getMessage());
            return 0;
        }
    }

    public boolean actualizarTurnoConsecutivo(int turno) {
        try (PreparedStatement stmt = conexion().prepareStatement("UPDATE bdMaestra SET turnoConsecutivo = ? WHERE Id = 1")) {
            stmt.setInt(1, turno);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar el turno: " + e.getMessage());
            return false;
        }
    }

    private int parseCopias(String valor) {
        try {
            return Math.max(0, Integer.parseInt(valor == null ? "" : valor.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public boolean guardar(ModeloMaestraGeneral general, ModeloMaestraImpresiones impresiones) {
        return guardarDatosGenerales(general) && guardarImpresiones(impresiones);
    }

    private boolean guardarDatosGenerales(ModeloMaestraGeneral g) {
        String sql = "UPDATE bdMaestra SET "
                + "configuracionRegimen=?, alertaUtilidad=?, tipoDescuento=?, contrasena=?, diasAlertaCuadre=?, "
                + "nitEmpresa=?, nombreEmpresa=?, regimenEmpresa=?, direccionEmpresa=?, telefonoEmpresa=?, ciudadEmpresa=?, "
                + "usarLector=?, tituloFactura=?, preciosConImpuesto=?, ventasPredeterminado=?, mensajeUtilidad=?, "
                + "diasCobroMora=?, porcentajeMora=?, "
                + "generaOrdenMedica=?, imprimirOrdenMedica=?, imprimirFacturaOrdenMedica=?, "
                + "horaInicioAgenda=?, horaFinAgenda=?, intervaloAgenda=?, codPrestadorServicio=?, "
                + "validarCupoCredito=?, mostrarInformacionCuadre=?, descuentoMaximoVentas=?, tipoIdPrestadorServicio=?, "
                + "limiteProductosPorFactura=?, combinarProductos=?, modificarNombre=?, "
                + "turno=?, turnoConsecutivo=?, consecutivoAdicional=?, "
                + "modificarPrecio=?, borrarProductos=?, facturarSinInventario=?, "
                + "cantidadEstablecida=?, filas=?, columnas=?, porcPropina=?, mostrarDevuelta=?, "
                + "inicioHosp=?, finHosp=?, intervalosHosp=?, diasAutomaticos=?, moduloPermisos=?, foco=?, "
                + "facturarMesas=?, soloMesas=?, borrarMesas=?, "
                + "password=?, responsabilidadesFiscales=? "
                + "WHERE Id = 1";
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            int i = 1;
            stmt.setString(i++, g.getConfiguracionRegimen());
            stmt.setString(i++, g.getAlertaUtilidad());
            stmt.setString(i++, g.getTipoDescuento());
            stmt.setString(i++, g.getContrasena());
            stmt.setInt(i++, g.getDiasAlertaCuadre());
            stmt.setString(i++, g.getNitEmpresa());
            stmt.setString(i++, g.getNombreEmpresa());
            stmt.setString(i++, g.getRegimenEmpresa());
            stmt.setString(i++, g.getDireccionEmpresa());
            stmt.setString(i++, g.getTelefonoEmpresa());
            stmt.setString(i++, g.getCiudadEmpresa());
            stmt.setBoolean(i++, g.isUsarLector());
            stmt.setString(i++, g.getTituloFactura());
            stmt.setBoolean(i++, g.isPreciosConImpuesto());
            stmt.setBoolean(i++, g.isVentasPredeterminado());
            stmt.setBoolean(i++, g.isMensajeUtilidad());
            stmt.setInt(i++, g.getDiasCobroMora());
            stmt.setString(i++, g.getPorcentajeMora());
            stmt.setBoolean(i++, g.isGeneraOrdenMedica());
            stmt.setBoolean(i++, g.isImprimirOrdenMedica());
            stmt.setBoolean(i++, g.isImprimirFacturaOrdenMedica());
            stmt.setString(i++, g.getHoraInicioAgenda());
            stmt.setString(i++, g.getHoraFinAgenda());
            stmt.setString(i++, g.getIntervaloAgenda());
            stmt.setString(i++, g.getCodPrestadorServicio());
            stmt.setBoolean(i++, g.isValidarCupoCredito());
            stmt.setBoolean(i++, g.isMostrarInformacionCuadre());
            stmt.setInt(i++, g.getDescuentoMaximoVentas());
            stmt.setString(i++, g.getTipoIdPrestadorServicio());
            stmt.setInt(i++, g.getLimiteProductosPorFactura());
            stmt.setBoolean(i++, g.isCombinarProductos());
            stmt.setBoolean(i++, g.isModificarNombre());
            stmt.setBoolean(i++, g.isTurno());
            stmt.setInt(i++, g.getTurnoConsecutivo());
            stmt.setBoolean(i++, g.isConsecutivoAdicional());
            stmt.setBoolean(i++, g.isModificarPrecio());
            stmt.setBoolean(i++, g.isBorrarProductos());
            stmt.setBoolean(i++, g.isFacturarSinInventario());
            stmt.setInt(i++, g.getCantidadEstablecida());
            stmt.setInt(i++, g.getFilas());
            stmt.setInt(i++, g.getColumnas());
            stmt.setInt(i++, g.getPorcPropina());
            stmt.setBoolean(i++, g.isMostrarDevuelta());
            stmt.setString(i++, g.getInicioHosp());
            stmt.setString(i++, g.getFinHosp());
            stmt.setString(i++, g.getIntervalosHosp());
            stmt.setBoolean(i++, g.isDiasAutomaticos());
            stmt.setBoolean(i++, g.isModuloPermisos());
            stmt.setString(i++, g.getFoco());
            stmt.setBoolean(i++, g.isFacturarMesas());
            stmt.setBoolean(i++, g.isSoloMesas());
            stmt.setBoolean(i++, g.isBorrarMesas());
            stmt.setString(i++, g.getPassword());
            stmt.setString(i++, g.getResponsabilidadesFiscales());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar datos generales maestros: " + e.getMessage());
            return false;
        }
    }

    private boolean guardarImpresiones(ModeloMaestraImpresiones imp) {
        String sql = "INSERT INTO bdMaestraImpresiones ("
                + "Id, "
                + "previsualizarFactura, previsualizarOServicio, previsualizarCotizacion, "
                + "previsualizarPlanSepare, previsualizarPedido, previsualizarComanda, previsualizarPrefactura, "
                + "preguntarCopiasFactura, preguntarCopiasOServicio, preguntarCopiasCotizacion, "
                + "preguntarCopiasPlanSepare, preguntarCopiasPedido, preguntarCopiasComanda, preguntarCopiasPrefactura, "
                + "numeroCopiasFactura, numeroCopiasOrdenServicio, numeroCopiasCotizacion, "
                + "numeroCopiasPlanSepare, numeroCopiasPedido, numeroCopiasComanda, numeroCopiasPrefactura, "
                + "impresoraPos, impresoraMediaCarta, impresoraCarta, impresoraComanda, impresoraPrefactura, "
                + "tipoPredeterminado, mostrarUbicacion, "
                + "imprimirHora, imprimirRetenciones, imprimirImpoconsumo, imprimirRecodiga, imprimirCuadreFiscal, "
                + "impresionPorGrupo, formatoImpresion, "
                + "piePagina, informacionLegal, anexoFactura, anexoOrdenServicio, tipoImpresion, "
                + "previsualizarGasto, preguntarCopiasGasto, numeroCopiasGasto, "
                + "previsualizarAbono, preguntarCopiasAbono, numeroCopiasAbono, "
                + "previsualizarNotaDebito, preguntarCopiasNotaDebito, numeroCopiasNotaDebito, "
                + "previsualizarNotaCredito, preguntarCopiasNotaCredito, numeroCopiasNotaCredito"
                + ") VALUES (1, ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
                + " ON DUPLICATE KEY UPDATE "
                + "previsualizarFactura=VALUES(previsualizarFactura), previsualizarOServicio=VALUES(previsualizarOServicio), "
                + "previsualizarCotizacion=VALUES(previsualizarCotizacion), previsualizarPlanSepare=VALUES(previsualizarPlanSepare), "
                + "previsualizarPedido=VALUES(previsualizarPedido), previsualizarComanda=VALUES(previsualizarComanda), "
                + "previsualizarPrefactura=VALUES(previsualizarPrefactura), "
                + "preguntarCopiasFactura=VALUES(preguntarCopiasFactura), preguntarCopiasOServicio=VALUES(preguntarCopiasOServicio), "
                + "preguntarCopiasCotizacion=VALUES(preguntarCopiasCotizacion), preguntarCopiasPlanSepare=VALUES(preguntarCopiasPlanSepare), "
                + "preguntarCopiasPedido=VALUES(preguntarCopiasPedido), preguntarCopiasComanda=VALUES(preguntarCopiasComanda), "
                + "preguntarCopiasPrefactura=VALUES(preguntarCopiasPrefactura), "
                + "numeroCopiasFactura=VALUES(numeroCopiasFactura), numeroCopiasOrdenServicio=VALUES(numeroCopiasOrdenServicio), "
                + "numeroCopiasCotizacion=VALUES(numeroCopiasCotizacion), numeroCopiasPlanSepare=VALUES(numeroCopiasPlanSepare), "
                + "numeroCopiasPedido=VALUES(numeroCopiasPedido), numeroCopiasComanda=VALUES(numeroCopiasComanda), numeroCopiasPrefactura=VALUES(numeroCopiasPrefactura), "
                + "impresoraPos=VALUES(impresoraPos), impresoraMediaCarta=VALUES(impresoraMediaCarta), "
                + "impresoraCarta=VALUES(impresoraCarta), impresoraComanda=VALUES(impresoraComanda), "
                + "impresoraPrefactura=VALUES(impresoraPrefactura), "
                + "tipoPredeterminado=VALUES(tipoPredeterminado), mostrarUbicacion=VALUES(mostrarUbicacion), "
                + "imprimirHora=VALUES(imprimirHora), imprimirRetenciones=VALUES(imprimirRetenciones), "
                + "imprimirImpoconsumo=VALUES(imprimirImpoconsumo), imprimirRecodiga=VALUES(imprimirRecodiga), "
                + "imprimirCuadreFiscal=VALUES(imprimirCuadreFiscal), impresionPorGrupo=VALUES(impresionPorGrupo), "
                + "formatoImpresion=VALUES(formatoImpresion), "
                + "piePagina=VALUES(piePagina), informacionLegal=VALUES(informacionLegal), "
                + "anexoFactura=VALUES(anexoFactura), anexoOrdenServicio=VALUES(anexoOrdenServicio), "
                + "tipoImpresion=VALUES(tipoImpresion), "
                + "previsualizarGasto=VALUES(previsualizarGasto), preguntarCopiasGasto=VALUES(preguntarCopiasGasto), "
                + "numeroCopiasGasto=VALUES(numeroCopiasGasto), "
                + "previsualizarAbono=VALUES(previsualizarAbono), preguntarCopiasAbono=VALUES(preguntarCopiasAbono), "
                + "numeroCopiasAbono=VALUES(numeroCopiasAbono), "
                + "previsualizarNotaDebito=VALUES(previsualizarNotaDebito), preguntarCopiasNotaDebito=VALUES(preguntarCopiasNotaDebito), "
                + "numeroCopiasNotaDebito=VALUES(numeroCopiasNotaDebito), "
                + "previsualizarNotaCredito=VALUES(previsualizarNotaCredito), preguntarCopiasNotaCredito=VALUES(preguntarCopiasNotaCredito), "
                + "numeroCopiasNotaCredito=VALUES(numeroCopiasNotaCredito)";
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            int i = 1;
            stmt.setBoolean(i++, imp.isPrevisualizarFactura());
            stmt.setBoolean(i++, imp.isPrevisualizarOServicio());
            stmt.setBoolean(i++, imp.isPrevisualizarCotizacion());
            stmt.setBoolean(i++, imp.isPrevisualizarPlanSepare());
            stmt.setBoolean(i++, imp.isPrevisualizarPedido());
            stmt.setBoolean(i++, imp.isPrevisualizarComanda());
            stmt.setBoolean(i++, imp.isPrevisualizarPrefactura());
            stmt.setBoolean(i++, imp.isPreguntarCopiasFactura());
            stmt.setBoolean(i++, imp.isPreguntarCopiasOServicio());
            stmt.setBoolean(i++, imp.isPreguntarCopiasCotizacion());
            stmt.setBoolean(i++, imp.isPreguntarCopiasPlanSepare());
            stmt.setBoolean(i++, imp.isPreguntarCopiasPedido());
            stmt.setBoolean(i++, imp.isPreguntarCopiasComanda());
            stmt.setBoolean(i++, imp.isPreguntarCopiasPrefactura());
            stmt.setInt(i++, imp.getNumeroCopiasFactura());
            stmt.setInt(i++, imp.getNumeroCopiasOrdenServicio());
            stmt.setInt(i++, imp.getNumeroCopiasCotizacion());
            stmt.setInt(i++, imp.getNumeroCopiasPlanSepare());
            stmt.setInt(i++, imp.getNumeroCopiasPedido());
            stmt.setInt(i++, imp.getNumeroCopiasComanda());
            stmt.setInt(i++, imp.getNumeroCopiasPrefactura());
            stmt.setString(i++, imp.getImpresoraPos());
            stmt.setString(i++, imp.getImpresoraMediaCarta());
            stmt.setString(i++, imp.getImpresoraCarta());
            stmt.setString(i++, imp.getImpresoraComanda());
            stmt.setString(i++, imp.getImpresoraPrefactura());
            stmt.setString(i++, imp.getTipoPredeterminado());
            stmt.setString(i++, imp.getMostrarUbicacion());
            stmt.setBoolean(i++, imp.isImprimirHora());
            stmt.setBoolean(i++, imp.isImprimirRetenciones());
            stmt.setBoolean(i++, imp.isImprimirImpoconsumo());
            stmt.setBoolean(i++, imp.isImprimirRecodiga());
            stmt.setBoolean(i++, imp.isImprimirCuadreFiscal());
            stmt.setBoolean(i++, imp.isImpresionPorGrupo());
            stmt.setString(i++, imp.getFormatoImpresion());
            stmt.setString(i++, imp.getPiePagina());
            stmt.setString(i++, imp.getInformacionLegal());
            stmt.setString(i++, imp.getAnexoFactura());
            stmt.setString(i++, imp.getAnexoOrdenServicio());
            stmt.setString(i++, imp.getTipoImpresion());
            stmt.setBoolean(i++, imp.isPrevisualizarGasto());
            stmt.setBoolean(i++, imp.isPreguntarCopiasGasto());
            stmt.setInt(i++, imp.getNumeroCopiasGasto());
            stmt.setBoolean(i++, imp.isPrevisualizarAbono());
            stmt.setBoolean(i++, imp.isPreguntarCopiasAbono());
            stmt.setInt(i++, imp.getNumeroCopiasAbono());
            stmt.setBoolean(i++, imp.isPrevisualizarNotaDebito());
            stmt.setBoolean(i++, imp.isPreguntarCopiasNotaDebito());
            stmt.setInt(i++, imp.getNumeroCopiasNotaDebito());
            stmt.setBoolean(i++, imp.isPrevisualizarNotaCredito());
            stmt.setBoolean(i++, imp.isPreguntarCopiasNotaCredito());
            stmt.setInt(i++, imp.getNumeroCopiasNotaCredito());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar impresiones maestras: " + e.getMessage());
            return false;
        }
    }

    public ModeloMaestraGeneral obtenerGeneral() {
        String sql = "SELECT configuracionRegimen, alertaUtilidad, tipoDescuento, contrasena, diasAlertaCuadre, "
                + "nitEmpresa, nombreEmpresa, regimenEmpresa, direccionEmpresa, telefonoEmpresa, ciudadEmpresa, "
                + "usarLector, tituloFactura, preciosConImpuesto, ventasPredeterminado, mensajeUtilidad, "
                + "diasCobroMora, porcentajeMora, "
                + "generaOrdenMedica, imprimirOrdenMedica, imprimirFacturaOrdenMedica, "
                + "horaInicioAgenda, horaFinAgenda, intervaloAgenda, codPrestadorServicio, "
                + "validarCupoCredito, mostrarInformacionCuadre, "
                + "descuentoMaximoVentas, tipoIdPrestadorServicio, limiteProductosPorFactura, "
                + "combinarProductos, modificarNombre, "
                + "turno, turnoConsecutivo, consecutivoAdicional, modificarPrecio, borrarProductos, "
                + "facturarSinInventario, cantidadEstablecida, filas, columnas, porcPropina, mostrarDevuelta, "
                + "inicioHosp, finHosp, intervalosHosp, diasAutomaticos, moduloPermisos, foco, "
                + "facturarMesas, soloMesas, borrarMesas, "
                + "password, responsabilidadesFiscales, bodega "
                + "FROM bdMaestra WHERE Id = 1";
        try (PreparedStatement stmt = conexion().prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            ModeloMaestraGeneral g = new ModeloMaestraGeneral();
            g.setConfiguracionRegimen(rs.getString("configuracionRegimen"));
            g.setAlertaUtilidad(rs.getString("alertaUtilidad"));
            g.setTipoDescuento(rs.getString("tipoDescuento"));
            g.setContrasena(rs.getString("contrasena"));
            g.setDiasAlertaCuadre(rs.getInt("diasAlertaCuadre"));
            g.setNitEmpresa(rs.getString("nitEmpresa"));
            g.setNombreEmpresa(rs.getString("nombreEmpresa"));
            g.setRegimenEmpresa(rs.getString("regimenEmpresa"));
            g.setDireccionEmpresa(rs.getString("direccionEmpresa"));
            g.setTelefonoEmpresa(rs.getString("telefonoEmpresa"));
            g.setCiudadEmpresa(rs.getString("ciudadEmpresa"));
            g.setUsarLector(rs.getBoolean("usarLector"));
            g.setTituloFactura(rs.getString("tituloFactura"));
            g.setPreciosConImpuesto(rs.getBoolean("preciosConImpuesto"));
            g.setVentasPredeterminado(rs.getBoolean("ventasPredeterminado"));
            g.setMensajeUtilidad(rs.getBoolean("mensajeUtilidad"));
            g.setDiasCobroMora(rs.getInt("diasCobroMora"));
            g.setPorcentajeMora(rs.getString("porcentajeMora"));
            g.setGeneraOrdenMedica(rs.getBoolean("generaOrdenMedica"));
            g.setImprimirOrdenMedica(rs.getBoolean("imprimirOrdenMedica"));
            g.setImprimirFacturaOrdenMedica(rs.getBoolean("imprimirFacturaOrdenMedica"));
            g.setHoraInicioAgenda(rs.getString("horaInicioAgenda"));
            g.setHoraFinAgenda(rs.getString("horaFinAgenda"));
            g.setIntervaloAgenda(rs.getString("intervaloAgenda"));
            g.setCodPrestadorServicio(rs.getString("codPrestadorServicio"));
            g.setValidarCupoCredito(rs.getBoolean("validarCupoCredito"));
            g.setMostrarInformacionCuadre(rs.getBoolean("mostrarInformacionCuadre"));
            g.setDescuentoMaximoVentas(rs.getInt("descuentoMaximoVentas"));
            g.setTipoIdPrestadorServicio(rs.getString("tipoIdPrestadorServicio"));
            g.setLimiteProductosPorFactura(rs.getInt("limiteProductosPorFactura"));
            g.setCombinarProductos(rs.getBoolean("combinarProductos"));
            g.setModificarNombre(rs.getBoolean("modificarNombre"));
            g.setTurno(rs.getBoolean("turno"));
            g.setTurnoConsecutivo(rs.getInt("turnoConsecutivo"));
            g.setConsecutivoAdicional(rs.getBoolean("consecutivoAdicional"));
            g.setModificarPrecio(rs.getBoolean("modificarPrecio"));
            g.setBorrarProductos(rs.getBoolean("borrarProductos"));
            g.setFacturarSinInventario(rs.getBoolean("facturarSinInventario"));
            g.setCantidadEstablecida(rs.getInt("cantidadEstablecida"));
            g.setFilas(rs.getInt("filas"));
            g.setColumnas(rs.getInt("columnas"));
            g.setPorcPropina(rs.getInt("porcPropina"));
            g.setMostrarDevuelta(rs.getBoolean("mostrarDevuelta"));
            g.setInicioHosp(rs.getString("inicioHosp"));
            g.setFinHosp(rs.getString("finHosp"));
            g.setIntervalosHosp(rs.getString("intervalosHosp"));
            g.setDiasAutomaticos(rs.getBoolean("diasAutomaticos"));
            g.setModuloPermisos(rs.getBoolean("moduloPermisos"));
            g.setFoco(rs.getString("foco"));
            g.setFacturarMesas(rs.getBoolean("facturarMesas"));
            g.setSoloMesas(rs.getBoolean("soloMesas"));
            g.setBorrarMesas(rs.getBoolean("borrarMesas"));
            g.setPassword(rs.getString("password"));
            g.setResponsabilidadesFiscales(rs.getString("responsabilidadesFiscales"));
            g.setBodega(rs.getString("bodega"));
            return g;
        } catch (SQLException e) {
            System.err.println("Error al obtener datos generales maestros: " + e.getMessage());
            return null;
        }
    }

    public ModeloMaestraImpresiones obtenerImpresiones() {
        String sql = "SELECT "
                + "previsualizarFactura, previsualizarOServicio, previsualizarCotizacion, "
                + "previsualizarPlanSepare, previsualizarPedido, previsualizarComanda, previsualizarPrefactura, "
                + "preguntarCopiasFactura, preguntarCopiasOServicio, preguntarCopiasCotizacion, "
                + "preguntarCopiasPlanSepare, preguntarCopiasPedido, preguntarCopiasComanda, preguntarCopiasPrefactura, "
                + "numeroCopiasFactura, numeroCopiasOrdenServicio, numeroCopiasCotizacion, "
                + "numeroCopiasPlanSepare, numeroCopiasPedido, numeroCopiasComanda, numeroCopiasPrefactura, "
                + "impresoraPos, impresoraMediaCarta, impresoraCarta, impresoraComanda, impresoraPrefactura, "
                + "tipoPredeterminado, mostrarUbicacion, "
                + "imprimirHora, imprimirRetenciones, imprimirImpoconsumo, imprimirRecodiga, imprimirCuadreFiscal, "
                + "impresionPorGrupo, formatoImpresion, "
                + "piePagina, informacionLegal, anexoFactura, anexoOrdenServicio, tipoImpresion, "
                + "previsualizarGasto, preguntarCopiasGasto, numeroCopiasGasto, "
                + "previsualizarAbono, preguntarCopiasAbono, numeroCopiasAbono, "
                + "previsualizarNotaDebito, preguntarCopiasNotaDebito, numeroCopiasNotaDebito, "
                + "previsualizarNotaCredito, preguntarCopiasNotaCredito, numeroCopiasNotaCredito "
                + "FROM bdMaestraImpresiones WHERE Id = 1";
        try (PreparedStatement stmt = conexion().prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return new ModeloMaestraImpresiones();
            }
            ModeloMaestraImpresiones imp = new ModeloMaestraImpresiones();
            imp.setPrevisualizarFactura(rs.getBoolean("previsualizarFactura"));
            imp.setPrevisualizarOServicio(rs.getBoolean("previsualizarOServicio"));
            imp.setPrevisualizarCotizacion(rs.getBoolean("previsualizarCotizacion"));
            imp.setPrevisualizarPlanSepare(rs.getBoolean("previsualizarPlanSepare"));
            imp.setPrevisualizarPedido(rs.getBoolean("previsualizarPedido"));
            imp.setPrevisualizarComanda(rs.getBoolean("previsualizarComanda"));
            imp.setPrevisualizarPrefactura(rs.getBoolean("previsualizarPrefactura"));
            imp.setPreguntarCopiasFactura(rs.getBoolean("preguntarCopiasFactura"));
            imp.setPreguntarCopiasOServicio(rs.getBoolean("preguntarCopiasOServicio"));
            imp.setPreguntarCopiasCotizacion(rs.getBoolean("preguntarCopiasCotizacion"));
            imp.setPreguntarCopiasPlanSepare(rs.getBoolean("preguntarCopiasPlanSepare"));
            imp.setPreguntarCopiasPedido(rs.getBoolean("preguntarCopiasPedido"));
            imp.setPreguntarCopiasComanda(rs.getBoolean("preguntarCopiasComanda"));
            imp.setPreguntarCopiasPrefactura(rs.getBoolean("preguntarCopiasPrefactura"));
            imp.setNumeroCopiasFactura(rs.getInt("numeroCopiasFactura"));
            imp.setNumeroCopiasOrdenServicio(rs.getInt("numeroCopiasOrdenServicio"));
            imp.setNumeroCopiasCotizacion(rs.getInt("numeroCopiasCotizacion"));
            imp.setNumeroCopiasPlanSepare(rs.getInt("numeroCopiasPlanSepare"));
            imp.setNumeroCopiasPedido(rs.getInt("numeroCopiasPedido"));
            imp.setNumeroCopiasComanda(rs.getInt("numeroCopiasComanda"));
            imp.setNumeroCopiasPrefactura(rs.getInt("numeroCopiasPrefactura"));
            imp.setImpresoraPos(rs.getString("impresoraPos"));
            imp.setImpresoraMediaCarta(rs.getString("impresoraMediaCarta"));
            imp.setImpresoraCarta(rs.getString("impresoraCarta"));
            imp.setImpresoraComanda(rs.getString("impresoraComanda"));
            imp.setImpresoraPrefactura(rs.getString("impresoraPrefactura"));
            imp.setTipoPredeterminado(rs.getString("tipoPredeterminado"));
            imp.setMostrarUbicacion(rs.getString("mostrarUbicacion"));
            imp.setImprimirHora(rs.getBoolean("imprimirHora"));
            imp.setImprimirRetenciones(rs.getBoolean("imprimirRetenciones"));
            imp.setImprimirImpoconsumo(rs.getBoolean("imprimirImpoconsumo"));
            imp.setImprimirRecodiga(rs.getBoolean("imprimirRecodiga"));
            imp.setImprimirCuadreFiscal(rs.getBoolean("imprimirCuadreFiscal"));
            imp.setImpresionPorGrupo(rs.getBoolean("impresionPorGrupo"));
            imp.setFormatoImpresion(rs.getString("formatoImpresion"));
            imp.setPiePagina(rs.getString("piePagina"));
            imp.setInformacionLegal(rs.getString("informacionLegal"));
            imp.setAnexoFactura(rs.getString("anexoFactura"));
            imp.setAnexoOrdenServicio(rs.getString("anexoOrdenServicio"));
            imp.setTipoImpresion(rs.getString("tipoImpresion"));
            imp.setPrevisualizarGasto(rs.getBoolean("previsualizarGasto"));
            imp.setPreguntarCopiasGasto(rs.getBoolean("preguntarCopiasGasto"));
            imp.setNumeroCopiasGasto(rs.getInt("numeroCopiasGasto"));
            imp.setPrevisualizarAbono(rs.getBoolean("previsualizarAbono"));
            imp.setPreguntarCopiasAbono(rs.getBoolean("preguntarCopiasAbono"));
            imp.setNumeroCopiasAbono(rs.getInt("numeroCopiasAbono"));
            imp.setPrevisualizarNotaDebito(rs.getBoolean("previsualizarNotaDebito"));
            imp.setPreguntarCopiasNotaDebito(rs.getBoolean("preguntarCopiasNotaDebito"));
            imp.setNumeroCopiasNotaDebito(rs.getInt("numeroCopiasNotaDebito"));
            imp.setPrevisualizarNotaCredito(rs.getBoolean("previsualizarNotaCredito"));
            imp.setPreguntarCopiasNotaCredito(rs.getBoolean("preguntarCopiasNotaCredito"));
            imp.setNumeroCopiasNotaCredito(rs.getInt("numeroCopiasNotaCredito"));
            return imp;
        } catch (SQLException e) {
            System.err.println("Error al obtener impresiones maestras: " + e.getMessage());
            return new ModeloMaestraImpresiones();
        }
    }
}
