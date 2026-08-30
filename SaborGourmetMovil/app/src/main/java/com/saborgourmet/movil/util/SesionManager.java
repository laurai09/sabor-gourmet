package com.saborgourmet.movil.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Administra la sesion del usuario autenticado usando SharedPreferences
 * como almacenamiento local ligero. Se usa el patron Singleton para que
 * cualquier pantalla de la app consulte el mismo estado de sesion.
 */
public class SesionManager {

    private static SesionManager instancia;
    private final SharedPreferences preferencias;

    private SesionManager(Context contexto) {
        this.preferencias = contexto.getApplicationContext()
                .getSharedPreferences(Constantes.PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public static synchronized SesionManager obtenerInstancia(Context contexto) {
        if (instancia == null) {
            instancia = new SesionManager(contexto);
        }
        return instancia;
    }

    public void guardarSesion(long idUsuario, String nombre, String token) {
        preferencias.edit()
                .putLong(Constantes.CLAVE_ID_USUARIO, idUsuario)
                .putString(Constantes.CLAVE_NOMBRE_USUARIO, nombre)
                .putString(Constantes.CLAVE_TOKEN, token)
                .apply();
    }

    public String obtenerToken() {
        return preferencias.getString(Constantes.CLAVE_TOKEN, null);
    }

    public String obtenerTokenConEsquema() {
        String token = obtenerToken();
        return token == null ? null : "Bearer " + token;
    }

    public long obtenerIdUsuario() {
        return preferencias.getLong(Constantes.CLAVE_ID_USUARIO, -1);
    }

    public String obtenerNombreUsuario() {
        return preferencias.getString(Constantes.CLAVE_NOMBRE_USUARIO, "");
    }

    public boolean haySesionActiva() {
        return obtenerToken() != null;
    }

    public void cerrarSesion() {
        preferencias.edit().clear().apply();
    }
}
