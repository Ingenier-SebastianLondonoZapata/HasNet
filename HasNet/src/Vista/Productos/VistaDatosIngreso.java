package Vista.Productos;

import Vista.Estilos.EstiloModal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;
import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class VistaDatosIngreso extends JDialog {

    private boolean confirmado = false;
    private BooleanSupplier validacion;

    public VistaDatosIngreso(Frame parent, JPanel panelDatos, String documento, boolean solicitarConfirmacion) {
        this(parent, panelDatos, documento, solicitarConfirmacion, null, null);
    }

    public VistaDatosIngreso(Frame parent, JPanel panelDatos, String documento, boolean solicitarConfirmacion,
            JComponent etiquetaNumero, JComponent numero) {
        super(parent, "Información adicional", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);

        EstiloModal.estilizarContenido(panelDatos);
        panelDatos.setVisible(true);

        JButton btnAceptar = new JButton(solicitarConfirmacion ? "GUARDAR" : "ACEPTAR");
        cargarIcono(btnAceptar, "/imagenes/comun/guardar.png");
        EstiloModal.botonPrimario(btnAceptar);
        btnAceptar.addActionListener(e -> confirmar());

        JPanel pie;
        if (solicitarConfirmacion) {
            JButton btnCancelar = new JButton("CANCELAR");
            EstiloModal.botonSecundario(btnCancelar);
            btnCancelar.addActionListener(e -> dispose());
            pie = EstiloModal.pie(null, btnCancelar, btnAceptar);
        } else {
            pie = EstiloModal.pie(null, btnAceptar);
        }

        String seccion = solicitarConfirmacion ? "Confirme los datos antes de guardar" : "Información adicional";
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.add(EstiloModal.encabezado(seccion, documento, etiquetaNumero, numero), BorderLayout.NORTH);
        contenido.add(EstiloModal.cuerpo(panelDatos), BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);

        setContentPane(contenido);
        registrarAtajos();
        getRootPane().setDefaultButton(null);
        pack();
        setLocationRelativeTo(null);
    }

    public VistaDatosIngreso alConfirmar(BooleanSupplier validacion) {
        this.validacion = validacion;
        return this;
    }

    public boolean mostrar() {
        setVisible(true);
        return confirmado;
    }

    private void confirmar() {
        if (validacion != null && !validacion.getAsBoolean()) {
            return;
        }
        confirmado = true;
        dispose();
    }

    private void cargarIcono(JButton boton, String icono) {
        java.net.URL recurso = getClass().getResource(icono);
        if (recurso != null) {
            boton.setIcon(new ImageIcon(recurso));
        }
    }

    private void registrarAtajos() {
        JComponent raiz = getRootPane();
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        raiz.getActionMap().put("cancelar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK), "confirmar");
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "confirmar");
        raiz.getActionMap().put("confirmar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmar();
            }
        });
    }
}
