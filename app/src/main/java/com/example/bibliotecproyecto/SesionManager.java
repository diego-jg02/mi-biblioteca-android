package com.example.bibliotecproyecto;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bibliotecproyecto.modelo.Usuario;

/**
 * Sesión local sencilla. Conserva el usuario que devolvió la API para que todas
 * las pantallas puedan consultar su id y rol sin pasarlos por cada Intent.
 */
public class SesionManager {
    private static final String PREFS = "sesion_bibliotec";
    private final SharedPreferences prefs;

    public SesionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void guardar(Usuario usuario) {
        prefs.edit()
                .putInt("id", usuario.id)
                .putString("nombre", usuario.nombre)
                .putString("email", usuario.email)
                .putString("rol", usuario.rol)
                .apply();
    }

    public Usuario obtenerUsuario() {
        if (!haySesion()) return null;
        return new Usuario(
                prefs.getInt("id", 0),
                prefs.getString("nombre", ""),
                prefs.getString("email", ""),
                prefs.getString("rol", "lector")
        );
    }

    public boolean haySesion() {
        return prefs.getInt("id", 0) > 0;
    }

    public boolean esAdmin() {
        return "admin".equals(prefs.getString("rol", "lector"));
    }

    public void cerrar() {
        prefs.edit().clear().apply();
    }
}
