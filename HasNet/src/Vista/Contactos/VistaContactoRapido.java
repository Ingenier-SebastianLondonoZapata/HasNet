package Vista.Contactos;

import Consumidor.Contactos.ConsumidorContactos;
import Controlador.Alertas.ControladorAlertas;
import Dao.Terceros.DaoContactos;
import Enums.TipoContacto;
import Enums.enumTipoIdentificacion;
import Modelo.Contactos.ContactoApiDTO;
import Modelo.Contactos.ModeloConsultaContacto;
import Modelo.Contactos.ModeloContacto;
import Utilidades.Constantes;
import Utilidades.Contactos.NombreContacto;
import Utilidades.Contactos.Regiones;
import Validaciones.Contactos.SquemaContactoRapido;
import clases.Instancias;
import clases.metodosGenerales;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

public class VistaContactoRapido extends javax.swing.JDialog {

    private static final String TIPO_IDENTIFICACION_PREDETERMINADO = "Cédula de ciudadanía";
    private static final String TIPO_IDENTIFICACION_NIT = "Nit";
    private static final Color COLOR_OBLIGATORIO = new Color(255, 204, 204);

    private final SquemaContactoRapido validaciones = new SquemaContactoRapido();
    private final DaoContactos daoContactos = new DaoContactos();
    private final ConsumidorContactos consumidorContactos = new ConsumidorContactos();

    private boolean aceptado;
    private boolean contactoNuevo;
    private boolean facturaElectronica;
    private ModeloContacto contacto;

    public VistaContactoRapido(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurarNavegacion();
        this.getRootPane().registerKeyboardAction(e -> cancelar(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    public void preparar(TipoContacto tipoContacto, String busqueda, boolean facturaElectronica) {
        this.aceptado = false;
        this.contactoNuevo = true;
        this.contacto = null;
        this.facturaElectronica = facturaElectronica;

        btnConsultarApi.setVisible(facturaElectronica);

        cmbTipoContacto.setSelectedItem((tipoContacto == null ? TipoContacto.TERCERO : tipoContacto).getValor());
        Regiones.cargarDepartamentos(cmbDepartamento);
        Regiones.cargarCiudades(cmbCiudad, cmbDepartamento.getSelectedItem());
        Regiones.cargarCodigosPostales(cmbCodigoPostal, cmbDepartamento.getSelectedItem(), cmbCiudad.getSelectedItem());

        lbCorreo.setText(facturaElectronica ? "Correo electrónico:" : "Correo (opcional):");
        txtCorreo.setBackground(facturaElectronica ? COLOR_OBLIGATORIO : Color.WHITE);
        txtDireccion.setBackground(COLOR_OBLIGATORIO);

        precargarBusqueda(busqueda == null ? "" : busqueda.trim());
        actualizarCampoDireccion();
        setLocationRelativeTo(null);
    }

    private boolean requiereDireccion() {
        return facturaElectronica && TipoContacto.desdeValor(seleccion(cmbTipoContacto)) == TipoContacto.TERCERO;
    }

    private void actualizarCampoDireccion() {
        boolean visible = requiereDireccion();
        lbDireccion.setVisible(visible);
        txtDireccion.setVisible(visible);
        if (!visible) {
            txtDireccion.setText("");
        }
        pack();
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public ModeloContacto getContacto() {
        return contacto;
    }

    public boolean isContactoNuevo() {
        return contactoNuevo;
    }

    private void consultarEnApi() {
        String tipoIdentificacion = enumTipoIdentificacion.obtenerTipoIdentificacion(seleccion(cmbTipoIdentificacion));

        if (tipoIdentificacion.isEmpty()) {
            ControladorAlertas.alert("El tipo de identificación seleccionado no se puede consultar");
            cmbTipoIdentificacion.requestFocus();
            return;
        }

        if (identificacion().isEmpty()) {
            ControladorAlertas.alert("Debe ingresar el número de identificación");
            txtIdentificacion.requestFocus();
            return;
        }

        if (seleccionarSiYaExiste()) {
            return;
        }

        ContactoApiDTO datos = consumidorContactos.consultarContacto(
                new ModeloConsultaContacto(tipoIdentificacion, identificacionSinDigito()));

        if (datos == null) {
            return;
        }

        txtNombre.setText(texto(datos.getNombre()).toUpperCase());
        txtCorreo.setText(texto(datos.getEmail()));
        ControladorAlertas.alertSuccess("Datos cargados, complete la información y guarde el contacto");
        txtTelefono.requestFocus();
    }

    private boolean seleccionarSiYaExiste() {
        ModeloContacto existente = buscarExistente();

        if (existente == null) {
            return false;
        }

        ControladorAlertas.alert("El contacto ya está registrado, se seleccionará");
        contacto = existente;
        contactoNuevo = false;
        aceptado = true;
        dispose();
        return true;
    }

    private ModeloContacto buscarExistente() {
        String completa = identificacion();
        if (completa.isEmpty()) {
            return null;
        }

        ModeloContacto existente = daoContactos.consultarPorIdentificacion(completa);
        String sinDigito = identificacionSinDigito();

        if (existente == null && !sinDigito.equals(completa)) {
            existente = daoContactos.consultarPorIdentificacion(sinDigito);
        }
        return existente;
    }

    private void precargarBusqueda(String busqueda) {
        boolean esIdentificacion = busqueda.matches("[0-9][0-9\\-]*");

        txtIdentificacion.setText(esIdentificacion ? busqueda : "");
        txtNombre.setText(esIdentificacion ? "" : busqueda.toUpperCase());
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        cmbTipoIdentificacion.setSelectedItem(busqueda.contains("-") ? TIPO_IDENTIFICACION_NIT : TIPO_IDENTIFICACION_PREDETERMINADO);

        if (esIdentificacion) {
            txtNombre.requestFocus();
        } else {
            txtIdentificacion.requestFocus();
        }
    }

    private void configurarNavegacion() {
        Component[] orden = {cmbTipoContacto, cmbTipoIdentificacion, txtIdentificacion, txtNombre, txtTelefono, txtCorreo,
            txtDireccion, cmbDepartamento, cmbCiudad, cmbCodigoPostal};

        for (int i = 0; i < orden.length; i++) {
            final int posicion = i;
            orden[i].addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent evt) {
                    if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
                        return;
                    }
                    Component siguiente = siguienteVisible(orden, posicion);
                    if (siguiente == null) {
                        guardar();
                    } else {
                        siguiente.requestFocus();
                    }
                }
            });
        }

        txtTelefono.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent evt) {
                if (!Character.isDigit(evt.getKeyChar())) {
                    evt.consume();
                }
            }
        });
    }

    private Component siguienteVisible(Component[] orden, int posicion) {
        for (int i = posicion + 1; i < orden.length; i++) {
            if (orden[i].isVisible()) {
                return orden[i];
            }
        }
        return null;
    }

    private void guardar() {
        ModeloContacto capturado = leerFormulario();
        ModeloContacto existente = buscarExistente();

        if (!validaciones.validarContacto(capturado, facturaElectronica, existente)) {
            return;
        }

        if (requiereDireccion() && capturado.getDireccion().isEmpty()) {
            ControladorAlertas.alert("Debe ingresar la dirección del contacto");
            txtDireccion.requestFocus();
            return;
        }

        contacto = capturado;
        aceptado = true;
        dispose();
    }

    private void cancelar() {
        aceptado = false;
        dispose();
    }

    private ModeloContacto leerFormulario() {
        Instancias instancias = Instancias.getInstancias();
        String fecha = new metodosGenerales().fechaConsulta(metodosGenerales.fecha());
        TipoContacto tipoContacto = TipoContacto.desdeValor(seleccion(cmbTipoContacto));
        String tipoIdentificacion = seleccion(cmbTipoIdentificacion);
        boolean esNit = enumTipoIdentificacion.esNit(tipoIdentificacion);
        String nombre = txtNombre.getText().trim().toUpperCase();
        NombreContacto partes = NombreContacto.repartir(nombre);

        ModeloContacto datos = new ModeloContacto();
        datos.setIdSistema("");
        datos.setId(identificacion());
        datos.setTipo(tipoIdentificacion);
        datos.setTipoTercero(tipoContacto.getValor());
        datos.setNombre(nombre);
        datos.setCompleta(nombre);
        datos.setpNombre(partes.getPrimerNombre());
        datos.setsNombre(partes.getSegundoNombre());
        datos.setpApellido(partes.getPrimerApellido());
        datos.setsApellido(partes.getSegundoApellido());

        datos.setTelefono(txtTelefono.getText().trim());
        datos.setCelular("");
        datos.setDireccion(txtDireccion.getText().trim().toUpperCase());
        datos.setEmail(txtCorreo.getText().trim());
        datos.setDepartamento(seleccion(cmbDepartamento));
        datos.setCiudad(seleccion(cmbCiudad));
        datos.setCodigoPostal(seleccion(cmbCodigoPostal));
        datos.setPais("Colombia");

        datos.setFecha(fecha);
        datos.setNacimiento(null);
        datos.setUsuario(instancias.getUsuario());
        datos.setTerminal(instancias.getTerminal());
        datos.setActivo(false);

        datos.setNaturaleza(esNit ? "Persona juridica" : "Persona natural");
        datos.setRut(esNit ? "Si" : "No");
        datos.setResponsableIva(false);
        datos.setZona("Urbana");

        datos.setOcupacion("");
        datos.setActividad("");
        datos.setSexo("");
        datos.setEstado("");
        datos.setRegimen("");
        datos.setAfiliado("");
        datos.setTipoTrabajador("");
        datos.setSangre("");
        datos.setEps(null);
        datos.setPlazo("0");
        datos.setCupo("0");
        datos.setSalario("0");
        datos.setReferido("");
        datos.setVendedor("");
        datos.setLista("");
        datos.setNota("");
        datos.setConvenio("");
        datos.setConvenioActual("");
        datos.setReligion("");
        datos.setNombreMadre("");
        datos.setNombrePadre("");
        datos.setNombreResponsable("");
        datos.setParentescoResponsable("");
        datos.setTelefonoResponsable("");
        datos.setLugarNacimiento("");
        datos.setBarrio("");
        datos.setNombreContacto("");
        datos.setCargo("");
        datos.setPlacas("");
        datos.setTipo2("");
        datos.setRango("");
        datos.setTelefonoContacto("");
        datos.setWeb("");
        datos.setRnt("");
        datos.setTipoProveedor("");
        datos.setCodigoUsuario("");
        datos.setUsuarioAsociado("");
        datos.setArl("");
        datos.setCcf("");
        datos.setAgendar(false);

        if (tipoContacto == TipoContacto.EMPLEADO) {
            datos.setIngreso(fecha);
        }

        return datos;
    }

    private String identificacion() {
        String valor = txtIdentificacion.getText().trim().replace(" ", "");
        while (valor.endsWith("-")) {
            valor = valor.substring(0, valor.length() - 1);
        }
        if (valor.startsWith(Constantes.CLIENTE_POR_DEFECTO + "-")) {
            return Constantes.CLIENTE_POR_DEFECTO;
        }
        return valor;
    }

    private String identificacionSinDigito() {
        String valor = identificacion();
        int guion = valor.indexOf('-');
        return guion < 0 ? valor : valor.substring(0, guion);
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String seleccion(JComboBox combo) {
        Object item = combo.getSelectedItem();
        return item == null ? "" : item.toString().trim();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlContenido = new javax.swing.JPanel();
        lbTipoContacto = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoContacto = new Vista.Estilos.Componentes.CampoLista();
        lbTipoIdentificacion = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoIdentificacion = new Vista.Estilos.Componentes.CampoLista();
        lbIdentificacion = new Vista.Estilos.Componentes.Etiqueta();
        txtIdentificacion = new Vista.Estilos.Componentes.CampoTexto();
        btnConsultarApi = new Vista.Estilos.Componentes.BotonAccion();
        lbNombre = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        txtTelefono = new Vista.Estilos.Componentes.CampoTexto();
        lbCorreo = new Vista.Estilos.Componentes.Etiqueta();
        txtCorreo = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion = new Vista.Estilos.Componentes.Etiqueta();
        txtDireccion = new Vista.Estilos.Componentes.CampoTexto();
        lbDepartamento = new Vista.Estilos.Componentes.Etiqueta();
        cmbDepartamento = new Vista.Estilos.Componentes.CampoLista();
        lbCiudad = new Vista.Estilos.Componentes.Etiqueta();
        cmbCiudad = new Vista.Estilos.Componentes.CampoLista();
        lbCodigoPostal = new Vista.Estilos.Componentes.Etiqueta();
        cmbCodigoPostal = new Vista.Estilos.Componentes.CampoLista();
        btnCancelar = new Vista.Estilos.Componentes.BotonAccion();
        btnAceptar = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Nuevo contacto");
        setResizable(false);

        pnlContenido.setBackground(new java.awt.Color(251, 252, 253));

        lbTipoContacto.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTipoContacto.setText("Tipo de contacto:");

        cmbTipoContacto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbTipoContacto.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "TERCERO", "PROVEEDOR", "EMPLEADO" }));
        cmbTipoContacto.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoContactoItemStateChanged(evt);
            }
        });

        lbTipoIdentificacion.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTipoIdentificacion.setText("Tipo de identificación:");

        cmbTipoIdentificacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbTipoIdentificacion.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Cédula de ciudadanía", "Nit", "Cédula de extranjería", "Pasaporte", "Tarjeta de extranjería", "Documento de identificación extranjero", "Permiso especial de permanencia", "Permiso por protección temporal", "Nit de otro país", "Registro civil", "Tarjeta de identidad", "Adulto sin identificación", "Menor sin identificación", "Número único de identificación" }));

        lbIdentificacion.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbIdentificacion.setText("Identificación:");

        txtIdentificacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        btnConsultarApi.setText("Consultar datos");
        btnConsultarApi.setToolTipText("Consulta el nombre y el correo de la persona en el servicio de facturación electrónica");
        btnConsultarApi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarApiActionPerformed(evt);
            }
        });

        lbNombre.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNombre.setText("Nombre o razón social:");

        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbTelefono.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTelefono.setText("Teléfono:");

        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbCorreo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCorreo.setText("Correo electrónico:");

        txtCorreo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbDireccion.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbDireccion.setText("Dirección:");

        txtDireccion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbDepartamento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbDepartamento.setText("Departamento:");

        cmbDepartamento.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbDepartamento.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbDepartamentoItemStateChanged(evt);
            }
        });

        lbCiudad.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCiudad.setText("Ciudad:");

        cmbCiudad.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbCiudad.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbCiudadItemStateChanged(evt);
            }
        });

        lbCodigoPostal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCodigoPostal.setText("Código postal:");

        cmbCodigoPostal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnAceptar.setText("Guardar");
        btnAceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAceptarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlContenidoLayout.createSequentialGroup()
                        .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lbTipoContacto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTipoIdentificacion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbIdentificacion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTelefono, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCorreo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDireccion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDepartamento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCiudad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCodigoPostal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(8, 8, 8)
                        .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbTipoContacto, 0, 320, Short.MAX_VALUE)
                            .addComponent(cmbTipoIdentificacion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlContenidoLayout.createSequentialGroup()
                                .addComponent(txtIdentificacion)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnConsultarApi))
                            .addComponent(txtNombre)
                            .addComponent(txtTelefono)
                            .addComponent(txtCorreo)
                            .addComponent(txtDireccion)
                            .addComponent(cmbDepartamento, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbCiudad, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbCodigoPostal, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlContenidoLayout.createSequentialGroup()
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTipoContacto)
                    .addComponent(cmbTipoContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTipoIdentificacion)
                    .addComponent(cmbTipoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbIdentificacion)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConsultarApi, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNombre)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTelefono)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbCorreo)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbDireccion)
                    .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbDepartamento)
                    .addComponent(cmbDepartamento, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbCiudad)
                    .addComponent(cmbCiudad, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbCodigoPostal)
                    .addComponent(cmbCodigoPostal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbDepartamentoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbDepartamentoItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            Regiones.cargarCiudades(cmbCiudad, cmbDepartamento.getSelectedItem());
        }
    }//GEN-LAST:event_cmbDepartamentoItemStateChanged

    private void cmbCiudadItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbCiudadItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            Regiones.cargarCodigosPostales(cmbCodigoPostal, cmbDepartamento.getSelectedItem(), cmbCiudad.getSelectedItem());
        }
    }//GEN-LAST:event_cmbCiudadItemStateChanged

    private void cmbTipoContactoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoContactoItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            actualizarCampoDireccion();
        }
    }//GEN-LAST:event_cmbTipoContactoItemStateChanged

    private void btnConsultarApiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarApiActionPerformed
        consultarEnApi();
    }//GEN-LAST:event_btnConsultarApiActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cancelar();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAceptarActionPerformed
        guardar();
    }//GEN-LAST:event_btnAceptarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnAceptar;
    private Vista.Estilos.Componentes.BotonAccion btnCancelar;
    private Vista.Estilos.Componentes.BotonAccion btnConsultarApi;
    private Vista.Estilos.Componentes.CampoLista cmbCiudad;
    private Vista.Estilos.Componentes.CampoLista cmbCodigoPostal;
    private Vista.Estilos.Componentes.CampoLista cmbDepartamento;
    private Vista.Estilos.Componentes.CampoLista cmbTipoContacto;
    private Vista.Estilos.Componentes.CampoLista cmbTipoIdentificacion;
    private Vista.Estilos.Componentes.Etiqueta lbCiudad;
    private Vista.Estilos.Componentes.Etiqueta lbCodigoPostal;
    private Vista.Estilos.Componentes.Etiqueta lbCorreo;
    private Vista.Estilos.Componentes.Etiqueta lbDepartamento;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion;
    private Vista.Estilos.Componentes.Etiqueta lbIdentificacion;
    private Vista.Estilos.Componentes.Etiqueta lbNombre;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private Vista.Estilos.Componentes.Etiqueta lbTipoContacto;
    private Vista.Estilos.Componentes.Etiqueta lbTipoIdentificacion;
    private javax.swing.JPanel pnlContenido;
    private Vista.Estilos.Componentes.CampoTexto txtCorreo;
    private Vista.Estilos.Componentes.CampoTexto txtDireccion;
    private Vista.Estilos.Componentes.CampoTexto txtIdentificacion;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private Vista.Estilos.Componentes.CampoTexto txtTelefono;
    // End of variables declaration//GEN-END:variables
}
