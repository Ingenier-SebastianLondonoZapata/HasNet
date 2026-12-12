package Vista.Estilos;

import clases.convertirNumeroALetras;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.ToolTipManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

public final class TotalEnLetras {

    private static final String MARCA = "totalEnLetras";
    private static final Pattern VALOR = Pattern.compile("-?\\d[\\d.]*(,\\d+)?");

    private TotalEnLetras() {
    }

    public static void aplicar(JComponent... campos) {
        for (JComponent campo : campos) {
            if (campo == null || campo.getClientProperty(MARCA) != null) {
                continue;
            }
            campo.putClientProperty(MARCA, Boolean.TRUE);
            ToolTipManager.sharedInstance().registerComponent(campo);
            if (campo instanceof JTextComponent) {
                JTextComponent texto = (JTextComponent) campo;
                DocumentListener escucha = new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        actualizar(texto);
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        actualizar(texto);
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        actualizar(texto);
                    }
                };
                texto.getDocument().addDocumentListener(escucha);
                texto.addPropertyChangeListener("document", e -> {
                    texto.getDocument().addDocumentListener(escucha);
                    actualizar(texto);
                });
            } else {
                campo.addPropertyChangeListener("text", e -> actualizar(campo));
            }
            actualizar(campo);
        }
    }

    private static void actualizar(JComponent campo) {
        String texto = campo instanceof JTextComponent ? ((JTextComponent) campo).getText()
                : campo instanceof JLabel ? ((JLabel) campo).getText() : null;
        campo.setToolTipText(enLetras(texto));
    }

    public static String enLetras(String texto) {
        if (texto == null) {
            return null;
        }
        Matcher m = VALOR.matcher(texto);
        String numero = null;
        while (m.find()) {
            numero = m.group();
        }
        if (numero == null) {
            return null;
        }
        String entero = numero.replace("-", "").split(",")[0].replace(".", "");
        if (entero.isEmpty()) {
            return null;
        }
        try {
            String letras = new convertirNumeroALetras().Convertir(entero);
            return letras == null ? null : letras.trim().replaceAll("\\s+", " ");
        } catch (RuntimeException e) {
            return null;
        }
    }
}
