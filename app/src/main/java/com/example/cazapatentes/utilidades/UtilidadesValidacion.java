package com.example.cazapatentes.utilidades;

import android.util.Patterns;
import java.util.regex.Pattern;

public class UtilidadesValidacion {

    public static boolean esCorreoValido(String correo) {
        return Patterns.EMAIL_ADDRESS.matcher(correo).matches();
    }

    public static boolean esRutValido(String rut) {
        // Implementar validación de RUT chileno
        return rut != null && rut.matches("^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]$");
    }

    public static boolean esPatenteValida(String patente) {
        return patente != null && patente.matches("[A-Z]{2}\\d{3}[A-Z]{2}");
    }

    public static boolean esContrasenaFuerte(String contrasena) {
        return contrasena != null && contrasena.length() >= 6;
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.matches("^\\+?56?\\d{9}$");
    }
}