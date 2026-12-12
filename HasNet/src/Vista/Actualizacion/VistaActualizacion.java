package Vista.Actualizacion;

import javax.swing.SwingUtilities;

public class VistaActualizacion extends javax.swing.JFrame {

    public VistaActualizacion() {
        initComponents();
        Utilidades.IconoAplicacion.aplicar(this);
        lbTitulo.setText("Iniciando HasNet");
        lbMensaje.setText("Buscando actualizaciones...");
        lbDetalle.setText(" ");
        barraProgreso.setIndeterminate(true);
        setAlwaysOnTop(true);
    }

    public VistaActualizacion(String version) {
        this();
        mostrarVersion(version);
    }

    public void mostrarVersion(String version) {
        SwingUtilities.invokeLater(() -> {
            lbTitulo.setText("Actualizando HasNet a la versión " + version);
            lbDetalle.setText("No cierre el sistema mientras se actualiza.");
        });
    }

    public void mostrarMensaje(String mensaje) {
        SwingUtilities.invokeLater(() -> lbMensaje.setText(mensaje));
    }

    public void mostrarIndeterminado(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            lbMensaje.setText(mensaje);
            barraProgreso.setIndeterminate(true);
            barraProgreso.setStringPainted(false);
        });
    }

    public void mostrarProgreso(long actual, long total) {
        SwingUtilities.invokeLater(() -> {
            if (total <= 0) {
                barraProgreso.setIndeterminate(true);
                return;
            }
            int porcentaje = (int) Math.min(100, actual * 100 / total);
            barraProgreso.setIndeterminate(false);
            barraProgreso.setStringPainted(true);
            barraProgreso.setValue(porcentaje);
            barraProgreso.setString(porcentaje + " %");
            lbDetalle.setText(megas(actual) + " de " + megas(total) + " MB descargados. No cierre el sistema mientras se actualiza.");
        });
    }

    private static String megas(long bytes) {
        return String.format(java.util.Locale.US, "%.1f", bytes / 1048576.0);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFondo = new javax.swing.JPanel();
        lbTitulo = new javax.swing.JLabel();
        lbMensaje = new javax.swing.JLabel();
        barraProgreso = new javax.swing.JProgressBar();
        lbDetalle = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("HasNet - Actualización");
        setUndecorated(true);
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(255, 255, 255));
        pnlFondo.setBorder(javax.swing.BorderFactory.createMatteBorder(6, 1, 1, 1, new java.awt.Color(46, 176, 94)));

        lbTitulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbTitulo.setForeground(new java.awt.Color(44, 62, 80));
        lbTitulo.setText("Actualizando HasNet");

        lbMensaje.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lbMensaje.setForeground(new java.awt.Color(52, 73, 94));
        lbMensaje.setText("Preparando la actualización...");

        barraProgreso.setForeground(new java.awt.Color(46, 176, 94));

        lbDetalle.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lbDetalle.setForeground(new java.awt.Color(127, 140, 141));
        lbDetalle.setText("No cierre el sistema mientras se actualiza.");

        javax.swing.GroupLayout pnlFondoLayout = new javax.swing.GroupLayout(pnlFondo);
        pnlFondo.setLayout(pnlFondoLayout);
        pnlFondoLayout.setHorizontalGroup(
            pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFondoLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbMensaje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(barraProgreso, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE)
                    .addComponent(lbDetalle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        pnlFondoLayout.setVerticalGroup(
            pnlFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFondoLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lbTitulo)
                .addGap(8, 8, 8)
                .addComponent(lbMensaje)
                .addGap(14, 14, 14)
                .addComponent(barraProgreso, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lbDetalle)
                .addGap(20, 20, 20))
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
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barraProgreso;
    private javax.swing.JLabel lbDetalle;
    private javax.swing.JLabel lbMensaje;
    private javax.swing.JLabel lbTitulo;
    private javax.swing.JPanel pnlFondo;
    // End of variables declaration//GEN-END:variables
}
