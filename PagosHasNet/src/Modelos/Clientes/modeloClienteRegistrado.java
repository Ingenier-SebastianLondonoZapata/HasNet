package Modelos.Clientes;

import Modelos.JSONCreacion.modeloCreacion;

public class modeloClienteRegistrado {

    private final String idCliente;
    private final String nombre;
    private final modeloCreacion datos;
    private final String fechaInicio;
    private final ModalidadFacturacion modalidad;
    private final String nombreDepartamento;
    private final String nombreMunicipio;

    public modeloClienteRegistrado(String idCliente, String nombre, modeloCreacion datos, String fechaInicio, ModalidadFacturacion modalidad,
            String nombreDepartamento, String nombreMunicipio) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.datos = datos;
        this.fechaInicio = fechaInicio;
        this.modalidad = modalidad;
        this.nombreDepartamento = nombreDepartamento;
        this.nombreMunicipio = nombreMunicipio;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public modeloCreacion getDatos() {
        return datos;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public ModalidadFacturacion getModalidad() {
        return modalidad;
    }

    public String getNombreDepartamento() {
        return nombreDepartamento;
    }

    public String getNombreMunicipio() {
        return nombreMunicipio;
    }
}
