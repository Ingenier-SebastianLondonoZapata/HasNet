package Utilidades;

import Controlador.Alertas.ControladorAlertas;
import java.awt.Component;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class SelectorArchivos {

    private static final Logger LOGGER = Logger.getLogger(SelectorArchivos.class.getName());
    private static File ultimaCarpeta;

    private SelectorArchivos() {
    }

    public static File guardar(Component padre, String titulo, String nombreSugerido, String descripcion, String extension) {
        String filtro = descripcion + " (*." + extension + ")|*." + extension;
        try {
            Resultado resultado = nativo(true, titulo, nombreSugerido, filtro, extension);
            if (resultado.disponible) {
                return recordar(resultado.archivo);
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo abrir el selector de Windows, se usa el de Java", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }

        JFileChooser selector = selector(titulo, descripcion, extension);
        selector.setSelectedFile(new File(selector.getCurrentDirectory(), nombreSugerido));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File destino = selector.getSelectedFile().getAbsoluteFile();
        if (!destino.getName().toLowerCase().endsWith("." + extension)) {
            destino = new File(destino.getPath() + "." + extension);
        }
        if (destino.exists() && !ControladorAlertas.option("El archivo " + destino.getName() + " ya existe. ¿Desea reemplazarlo?")) {
            return null;
        }
        return recordar(destino);
    }

    public static File abrir(Component padre, String titulo, String descripcion, String... extensiones) {
        StringBuilder patrones = new StringBuilder();
        for (String extension : extensiones) {
            patrones.append(patrones.length() == 0 ? "" : ";").append("*.").append(extension);
        }
        String filtro = descripcion + " (" + patrones.toString().replace(";", ", ") + ")|" + patrones;
        try {
            Resultado resultado = nativo(false, titulo, "", filtro, extensiones[0]);
            if (resultado.disponible) {
                return recordar(resultado.archivo);
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo abrir el selector de Windows, se usa el de Java", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }

        JFileChooser selector = selector(titulo, descripcion, extensiones);
        if (selector.showOpenDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return recordar(selector.getSelectedFile().getAbsoluteFile());
    }

    private static JFileChooser selector(String titulo, String descripcion, String... extensiones) {
        JFileChooser selector = ultimaCarpeta == null ? new JFileChooser() : new JFileChooser(ultimaCarpeta);
        selector.setDialogTitle(titulo);
        selector.setFileFilter(new FileNameExtensionFilter(descripcion, extensiones));
        return selector;
    }

    private static File recordar(File archivo) {
        if (archivo != null && archivo.getParentFile() != null) {
            ultimaCarpeta = archivo.getParentFile();
        }
        return archivo;
    }

    private static Resultado nativo(boolean guardar, String titulo, String nombre, String filtro, String extension) throws IOException, InterruptedException {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return Resultado.NO_DISPONIBLE;
        }

        StringBuilder script = new StringBuilder();
        script.append("$ErrorActionPreference='Stop';");
        script.append("Add-Type -AssemblyName System.Windows.Forms;");
        script.append("[System.Windows.Forms.Application]::EnableVisualStyles();");
        script.append("[Console]::OutputEncoding=New-Object System.Text.UTF8Encoding $false;");
        script.append("$d=New-Object System.Windows.Forms.").append(guardar ? "SaveFileDialog" : "OpenFileDialog").append(";");
        script.append("$d.Title=").append(texto(titulo)).append(";");
        script.append("$d.Filter=").append(texto(filtro)).append(";");
        script.append("$d.DefaultExt=").append(texto(extension)).append(";");
        script.append("$d.AddExtension=$true;");
        if (guardar) {
            script.append("$d.OverwritePrompt=$true;");
            script.append("$d.FileName=").append(texto(nombre)).append(";");
        }
        if (ultimaCarpeta != null && ultimaCarpeta.isDirectory()) {
            script.append("$d.InitialDirectory=").append(texto(ultimaCarpeta.getAbsolutePath())).append(";");
        }
        script.append("$v=New-Object System.Windows.Forms.Form -Property @{TopMost=$true;ShowInTaskbar=$false};");
        script.append("if($d.ShowDialog($v) -eq [System.Windows.Forms.DialogResult]::OK){[Console]::Out.Write('OK|'+$d.FileName)}else{[Console]::Out.Write('CANCELADO|')}");

        String codificado = Base64.getEncoder().encodeToString(script.toString().getBytes(StandardCharsets.UTF_16LE));
        Process proceso = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-STA", "-ExecutionPolicy", "Bypass",
                "-EncodedCommand", codificado).redirectErrorStream(false).start();
        proceso.getOutputStream().close();
        String salida = leer(proceso.getInputStream()).replace("﻿", "");
        String errores = leer(proceso.getErrorStream());
        int codigo = proceso.waitFor();

        if (codigo != 0 || !(salida.startsWith("OK|") || salida.startsWith("CANCELADO|"))) {
            throw new IOException("PowerShell terminó con código " + codigo + ": " + errores.trim());
        }
        if (salida.startsWith("CANCELADO|")) {
            return new Resultado(true, null);
        }
        return new Resultado(true, new File(salida.substring(3).trim()));
    }

    private static String texto(String valor) {
        return "'" + (valor == null ? "" : valor.replace("'", "''")) + "'";
    }

    private static String leer(InputStream entrada) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] bloque = new byte[4096];
        int leidos;
        while ((leidos = entrada.read(bloque)) > 0) {
            bytes.write(bloque, 0, leidos);
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static final class Resultado {

        static final Resultado NO_DISPONIBLE = new Resultado(false, null);

        final boolean disponible;
        final File archivo;

        Resultado(boolean disponible, File archivo) {
            this.disponible = disponible;
            this.archivo = archivo;
        }
    }
}
