package com.example.vente_tu_inmueble;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Guarda y valida los datos del usuario registrado usando SharedPreferences.
 * Es una versión simplificada pensada para un proyecto de práctica: solo
 * conserva un único usuario registrado a la vez.
 */
public class UsuarioRepositorio {

    private static final String PREFS_NAME = "vente_tu_inmueble_prefs";
    private static final String KEY_NOMBRE = "usuario_nombre";
    private static final String KEY_EMAIL = "usuario_email";
    private static final String KEY_PASSWORD = "usuario_password";

    private final SharedPreferences preferencias;

    public UsuarioRepositorio(Context context) {
        preferencias = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void registrarUsuario(String nombre, String email, String password) {
        preferencias.edit()
                .putString(KEY_NOMBRE, nombre)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .apply();
    }

    public boolean existeUsuarioRegistrado() {
        return preferencias.contains(KEY_EMAIL);
    }

    public boolean validarCredenciales(String email, String password) {
        String emailGuardado = preferencias.getString(KEY_EMAIL, null);
        String passwordGuardada = preferencias.getString(KEY_PASSWORD, null);
        return emailGuardado != null
                && emailGuardado.equalsIgnoreCase(email)
                && passwordGuardada != null
                && passwordGuardada.equals(password);
    }

    public String obtenerNombreUsuario() {
        return preferencias.getString(KEY_NOMBRE, "");
    }
}
