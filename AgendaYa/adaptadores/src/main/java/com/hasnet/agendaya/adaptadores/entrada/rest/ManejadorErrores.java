package com.hasnet.agendaya.adaptadores.entrada.rest;

import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.DemasiadasSolicitudes;
import com.hasnet.agendaya.aplicacion.comun.NoAutenticado;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.licencia.LicenciaNoEncontrada;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(LicenciaNoEncontrada.class)
    public ResponseEntity<Map<String, String>> licenciaNoEncontrada(LicenciaNoEncontrada e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoEncontrado.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoEncontrado e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoAutenticado.class)
    public ResponseEntity<Map<String, String>> noAutenticado(NoAutenticado e) {
        return respuesta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(AccesoDenegado.class)
    public ResponseEntity<Map<String, String>> accesoDenegado(AccesoDenegado e) {
        return respuesta(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(DemasiadasSolicitudes.class)
    public ResponseEntity<Map<String, String>> demasiadas(DemasiadasSolicitudes e) {
        return respuesta(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaNegocio(ReglaNegocioException e) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> solicitudInvalida(Exception e) {
        return respuesta(HttpStatus.BAD_REQUEST, "La solicitud no tiene el formato esperado");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflicto(DataIntegrityViolationException e) {
        LOG.warn("Conflicto de datos: {}", e.getMostSpecificCause().getMessage());
        return respuesta(HttpStatus.CONFLICT, "Los datos entran en conflicto con un registro existente");
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> datosInconsistentes(IllegalStateException e) {
        LOG.error("Datos inconsistentes", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Los datos de la empresa no son válidos, comuníquese con el proveedor");
    }

    private static ResponseEntity<Map<String, String>> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", mensaje));
    }
}
