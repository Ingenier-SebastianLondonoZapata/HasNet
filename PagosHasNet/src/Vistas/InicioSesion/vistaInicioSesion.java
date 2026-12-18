package Vistas.InicioSesion;

import Controlador.Alertas.controladorAlertas;
import Modelos.Usuario.modeloUsuario;
import Vistas.Menu.vistaMenu;
import clases.ContrasenasSeguras;
import clases.ControlIntentosSesion;
import clases.Instancias;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.border.Border;

public class vistaInicioSesion extends javax.swing.JFrame {

    private static final Color COLOR_BORDE = new Color(189, 195, 199);
    private static final Color COLOR_FOCO = new Color(93, 173, 226);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(110, 110, 110);
    private static final char CARACTER_OCULTO = '•';
    private static final String MENSAJE_DATOS_INCORRECTOS = "Usuario o contraseña incorrectos";
    private static final char[] CONTRASENA_FICTICIA = "hasnet-pagos".toCharArray();

    private static final Instancias instancias = Instancias.getInstancias();
    private static String hashFicticio;

    private Point inicioArrastre;

    public vistaInicioSesion() {
        initComponents();
        aplicarEstilo();
        pack();
        this.setLocationRelativeTo(null);
        txtUsuario.requestFocusInWindow();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFondo = new javax.swing.JPanel();
        btnCerrar = new javax.swing.JLabel();
        lbLogo = new javax.swing.JLabel();
        lbTitulo = new javax.swing.JLabel();
        lbSubtitulo = new javax.swing.JLabel();
        lbUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lbContrasena = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        chkMostrar = new javax.swing.JCheckBox();
        lbBloqMayus = new javax.swing.JLabel();
        btnIngresar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("HasNet Pagos - Iniciar sesión");
        setUndecorated(true);
        setResizable(false);
        setIconImage(new ImageIcon(getClass().getResource("/imagenes/icono.png")).getImage());

        pnlFondo.setBackground(new java.awt.Color(255, 255, 255));

        btnCerrar.setFont(new java.awt.Font("Arial", 0, 20)); // NOI18N
        btnCerrar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        btnCerrar.setText("×");
        btnCerrar.setToolTipText("Salir");
        btnCerrar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCerrarMouseClicked(evt);
            }
        });

        lbLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lbTitulo.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lbTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbTitulo.setText("Bienvenido a HasNet Pagos");

        lbSubtitulo.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lbSubtitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbSubtitulo.setText("Ingrese sus credenciales para continuar");

        lbUsuario.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbUsuario.setText("Usuario");

        txtUsuario.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtUsuarioKeyPressed(evt);
            }
        });

        lbContrasena.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbContrasena.setText("Contraseña");

        txtPassword.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtPassword.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPasswordKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPasswordKeyReleased(evt);
            }
        });

        chkMostrar.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        chkMostrar.setText("Mostrar contraseña");
        chkMostrar.setOpaque(false);
        chkMostrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkMostrarActionPerformed(evt);
            }
        });

        lbBloqMayus.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbBloqMayus.setForeground(new java.awt.Color(192, 57, 43));
        lbBloqMayus.setText("Bloq Mayús activado");

        btnIngresar.setBackground(new java.awt.Color(46, 204, 113));
        btnIngresar.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnIngresar.setForeground(new java.awt.Color(255, 255, 255));
        btnIngresar.setText("Ingresar");
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFondoLayout = new javax.swing.GroupLayout(pnlFondo);
        pnlFondo.setLayout(pnlFondoLayout);
        pnlFondoLayout.setHorizontalGroup(
            pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFondoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
            .addGroup(pnlFondoLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbContrasena, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFondoLayout.createSequentialGroup()
                        .addComponent(chkMostrar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbBloqMayus))
                    .addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40))
        );
        pnlFondoLayout.setVerticalGroup(
            pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFondoLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(lbLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lbTitulo)
                .addGap(4, 4, 4)
                .addComponent(lbSubtitulo)
                .addGap(24, 24, 24)
                .addComponent(lbUsuario)
                .addGap(4, 4, 4)
                .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lbContrasena)
                .addGap(4, 4, 4)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addGroup(pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkMostrar)
                    .addComponent(lbBloqMayus))
                .addGap(20, 20, 20)
                .addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFondo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFondo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCerrarMouseClicked
        System.exit(0);
    }//GEN-LAST:event_btnCerrarMouseClicked

    private void txtUsuarioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUsuarioKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPassword.requestFocusInWindow();
        }
    }//GEN-LAST:event_txtUsuarioKeyPressed

    private void txtPasswordKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPasswordKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            ingresar();
        }
    }//GEN-LAST:event_txtPasswordKeyPressed

    private void txtPasswordKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPasswordKeyReleased
        actualizarAvisoMayusculas();
    }//GEN-LAST:event_txtPasswordKeyReleased

    private void chkMostrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkMostrarActionPerformed
        txtPassword.setEchoChar(chkMostrar.isSelected() ? (char) 0 : CARACTER_OCULTO);
        txtPassword.requestFocusInWindow();
    }//GEN-LAST:event_chkMostrarActionPerformed

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        ingresar();
    }//GEN-LAST:event_btnIngresarActionPerformed

    private void ingresar() {
        if (!btnIngresar.isEnabled()) {
            return;
        }
        btnIngresar.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        char[] contrasena = txtPassword.getPassword();
        try {
            if (validarCredenciales(txtUsuario.getText(), contrasena)) {
                txtPassword.setText("");
                vistaMenu formularioInicial = new vistaMenu();
                formularioInicial.setExtendedState(JFrame.MAXIMIZED_BOTH);
                formularioInicial.setVisible(true);
                dispose();
                return;
            }
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } finally {
            Arrays.fill(contrasena, ' ');
            setCursor(Cursor.getDefaultCursor());
            btnIngresar.setEnabled(true);
        }
    }

    private boolean validarCredenciales(String usuario, char[] contrasena) {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (usuarioLimpio.isEmpty() || contrasena.length == 0) {
            controladorAlertas.alert("Ingrese el usuario y la contraseña");
            return false;
        }

        long minutosBloqueo = ControlIntentosSesion.minutosBloqueoRestantes(usuarioLimpio);
        if (minutosBloqueo > 0) {
            controladorAlertas.alertFail("Demasiados intentos fallidos. Intente de nuevo en " + minutosBloqueo + " minuto(s)");
            return false;
        }

        modeloUsuario usuarioRegistrado = instancias.getSql().getDatosUsuario(usuarioLimpio);
        boolean existe = usuarioRegistrado != null && usuarioRegistrado.getIdUsuario() != null;
        boolean coincide;
        if (existe) {
            coincide = ContrasenasSeguras.verificar(contrasena, usuarioRegistrado.getPassword());
        } else {
            ContrasenasSeguras.verificar(contrasena, hashFicticio());
            coincide = false;
        }

        if (!coincide) {
            int restantes = ControlIntentosSesion.registrarFallo(usuarioLimpio);
            controladorAlertas.alertFail(restantes == 0 ? "Demasiados intentos fallidos. El usuario queda bloqueado por 5 minutos"
                    : MENSAJE_DATOS_INCORRECTOS);
            return false;
        }

        ControlIntentosSesion.registrarExito(usuarioLimpio);
        if (ContrasenasSeguras.necesitaActualizacion(usuarioRegistrado.getPassword())) {
            instancias.getSql().actualizarPasswordUsuario(usuarioRegistrado.getIdUsuario(),
                    ContrasenasSeguras.generarHash(contrasena), usuarioRegistrado.getPassword());
        }
        return true;
    }

    private static synchronized String hashFicticio() {
        if (hashFicticio == null) {
            hashFicticio = ContrasenasSeguras.generarHash(CONTRASENA_FICTICIA);
        }
        return hashFicticio;
    }

    private void aplicarEstilo() {
        pnlFondo.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        lbSubtitulo.setForeground(COLOR_TEXTO_SECUNDARIO);
        btnCerrar.setForeground(COLOR_TEXTO_SECUNDARIO);
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnIngresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorderPainted(false);
        btnIngresar.setOpaque(true);
        txtPassword.setEchoChar(CARACTER_OCULTO);
        lbBloqMayus.setVisible(false);
        estiloCampo(txtUsuario);
        estiloCampo(txtPassword);

        java.net.URL imagen = getClass().getResource("/imagenes/calculadora.png");
        if (imagen != null) {
            lbLogo.setIcon(new ImageIcon(new ImageIcon(imagen).getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH)));
        }

        MouseAdapter arrastre = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                inicioArrastre = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (inicioArrastre != null) {
                    Point actual = getLocation();
                    setLocation(actual.x + e.getX() - inicioArrastre.x, actual.y + e.getY() - inicioArrastre.y);
                }
            }
        };
        pnlFondo.addMouseListener(arrastre);
        pnlFondo.addMouseMotionListener(arrastre);
    }

    private void estiloCampo(JComponent campo) {
        Border relleno = BorderFactory.createEmptyBorder(4, 10, 4, 10);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDE), relleno));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_FOCO, 2),
                        BorderFactory.createEmptyBorder(3, 9, 3, 9)));
                if (campo == txtPassword) {
                    actualizarAvisoMayusculas();
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDE), relleno));
            }
        });
    }

    private void actualizarAvisoMayusculas() {
        try {
            lbBloqMayus.setVisible(Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK));
        } catch (UnsupportedOperationException ex) {
            lbBloqMayus.setVisible(false);
        }
    }

    public static void main(String args[]) {
        Vistas.Estilos.FuenteGlobal.aplicar();
        java.awt.EventQueue.invokeLater(() -> new vistaInicioSesion().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnCerrar;
    private javax.swing.JButton btnIngresar;
    private javax.swing.JCheckBox chkMostrar;
    private javax.swing.JLabel lbBloqMayus;
    private javax.swing.JLabel lbContrasena;
    private javax.swing.JLabel lbLogo;
    private javax.swing.JLabel lbSubtitulo;
    private javax.swing.JLabel lbTitulo;
    private javax.swing.JLabel lbUsuario;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
