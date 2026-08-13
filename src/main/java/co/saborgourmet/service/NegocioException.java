package co.saborgourmet.service;

/**
 * Excepción de negocio (checked) usada por la capa de servicios para
 * comunicar reglas incumplidas (credenciales inválidas, stock
 * insuficiente, correo duplicado, etc.) de forma explícita hacia los
 * Servlets, que la traducen en mensajes legibles para el usuario.
 *
 * Buenas prácticas: separar errores de negocio (esperados) de errores
 * técnicos (RuntimeException/SQLException) para no exponer detalles
 * internos al usuario final.
 */
public class NegocioException extends Exception {

    public NegocioException(String mensaje) {
        super(mensaje);
    }

    public NegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
