package co.saborgourmet.util;

import java.util.regex.Pattern;

/**
 * Mecanismo de seguridad: validación y saneamiento básico de entradas
 * de usuario en el servidor (nunca confiar solo en la validación del
 * cliente/JavaScript). Ayuda a mitigar XSS e inyecciones.
 *
 * Capa: Utilidades transversales
 */
public final class ValidacionUtil {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private ValidacionUtil() {
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public static boolean esTextoNoVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esPasswordSegura(String password) {
        // mínimo 6 caracteres; se puede endurecer según política de la organización
        return password != null && password.length() >= 6;
    }

    /** Escapa caracteres HTML básicos para prevenir XSS al reflejar datos en JSP. */
    public static String escaparHtml(String entrada) {
        if (entrada == null) {
            return "";
        }
        return entrada
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    public static boolean esEnteroPositivo(String valor) {
        try {
            return Integer.parseInt(valor) > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
