package com.saborgourmet.movil.util;

/**
 * Constantes globales de la aplicacion: claves de SharedPreferences,
 * nombres de extras usados al pasar datos entre Activities, etc.
 * Centralizarlas evita "cadenas magicas" repetidas en el codigo.
 */
public final class Constantes {

    private Constantes() { }

    public static final String PREFERENCIAS = "sabor_gourmet_prefs";
    public static final String CLAVE_TOKEN = "clave_token";
    public static final String CLAVE_ID_USUARIO = "clave_id_usuario";
    public static final String CLAVE_NOMBRE_USUARIO = "clave_nombre_usuario";

    public static final String EXTRA_RESTAURANTE = "extra_restaurante";
    public static final String EXTRA_ID_RESTAURANTE = "extra_id_restaurante";
    public static final String EXTRA_NOMBRE_RESTAURANTE = "extra_nombre_restaurante";
    public static final String EXTRA_ID_PEDIDO = "extra_id_pedido";
}
