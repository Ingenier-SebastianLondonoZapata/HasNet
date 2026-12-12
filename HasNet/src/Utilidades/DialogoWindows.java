package Utilidades;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public final class DialogoWindows {

    public enum Modo {
        GUARDAR, ABRIR, ABRIR_VARIOS, CARPETA
    }

    private DialogoWindows() {
    }

    public static boolean disponible() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    public static List<File> mostrar(Modo modo, String titulo, String nombre, String filtro, String extension, File carpetaInicial)
            throws IOException, InterruptedException {
        if (!disponible()) {
            return null;
        }

        StringBuilder script = new StringBuilder();
        script.append("$ErrorActionPreference='Stop';");
        script.append("Add-Type -AssemblyName System.Windows.Forms;");
        script.append("[System.Windows.Forms.Application]::EnableVisualStyles();");
        script.append("[Console]::OutputEncoding=New-Object System.Text.UTF8Encoding $false;");
        script.append("$d=New-Object System.Windows.Forms.").append(modo == Modo.GUARDAR ? "SaveFileDialog" : "OpenFileDialog").append(";");
        script.append("$d.Title=").append(texto(titulo)).append(";");
        script.append("$d.Filter=").append(texto(filtro)).append(";");
        if (extension != null) {
            script.append("$d.DefaultExt=").append(texto(extension)).append(";");
            script.append("$d.AddExtension=$true;");
        }
        if (modo == Modo.GUARDAR) {
            script.append("$d.OverwritePrompt=$true;");
        }
        if (modo == Modo.ABRIR_VARIOS) {
            script.append("$d.Multiselect=$true;");
        }
        if (modo == Modo.CARPETA) {
            script.append("$d.ValidateNames=$false;$d.CheckFileExists=$false;$d.CheckPathExists=$true;");
        }
        if (nombre != null && !nombre.isEmpty()) {
            script.append("$d.FileName=").append(texto(nombre)).append(";");
        }
        if (carpetaInicial != null && carpetaInicial.isDirectory()) {
            script.append("$d.InitialDirectory=").append(texto(carpetaInicial.getAbsolutePath())).append(";");
        }
        script.append("$v=New-Object System.Windows.Forms.Form -Property @{TopMost=$true;ShowInTaskbar=$false};");
        script.append("if($d.ShowDialog($v) -eq [System.Windows.Forms.DialogResult]::OK){[Console]::Out.Write('OK|'+($d.FileNames -join '|'))}else{[Console]::Out.Write('CANCELADO|')}");

        String codificado = Base64.getEncoder().encodeToString(script.toString().getBytes(StandardCharsets.UTF_16LE));
        Process proceso = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-STA", "-ExecutionPolicy", "Bypass",
                "-EncodedCommand", codificado).start();
        proceso.getOutputStream().close();
        String salida = leer(proceso.getInputStream()).replace("﻿", "");
        String errores = leer(proceso.getErrorStream());
        int codigo = proceso.waitFor();

        if (codigo != 0 || !(salida.startsWith("OK|") || salida.startsWith("CANCELADO|"))) {
            throw new IOException("PowerShell terminó con código " + codigo + ": " + errores.trim());
        }
        List<File> archivos = new ArrayList<>();
        if (salida.startsWith("OK|")) {
            for (String ruta : salida.substring(3).split("\\|")) {
                if (!ruta.trim().isEmpty()) {
                    archivos.add(new File(ruta.trim()));
                }
            }
        }
        return archivos;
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
}
