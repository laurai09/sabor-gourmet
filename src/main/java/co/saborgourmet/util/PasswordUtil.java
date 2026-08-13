package co.saborgourmet.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Mecanismo de seguridad: manejo de contraseñas con hash + salt (SHA-256).
 *
 * Nunca se almacena ni se compara la contraseña en texto plano. Cada
 * contraseña usa una "sal" aleatoria distinta para evitar ataques de
 * diccionario / rainbow tables.
 *
 * Formato almacenado: SALT_BASE64:HASH_BASE64
 *
 * Capa: Utilidades transversales (usada por Service y Servlet)
 */
public final class PasswordUtil {

    private static final String ALGORITMO = "SHA-256";
    private static final int TAMANO_SALT = 16;

    private PasswordUtil() {
        // clase de utilidades, no instanciable
    }

    public static String generarHash(String passwordPlano) {
        try {
            byte[] salt = new byte[TAMANO_SALT];
            new SecureRandom().nextBytes(salt);

            MessageDigest md = MessageDigest.getInstance(ALGORITMO);
            md.update(salt);
            byte[] hash = md.digest(passwordPlano.getBytes("UTF-8"));

            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Error generando hash de contraseña", e);
        }
    }

    public static boolean verificar(String passwordPlano, String hashAlmacenado) {
        try {
            if (hashAlmacenado == null || !hashAlmacenado.contains(":")) {
                return false;
            }
            String[] partes = hashAlmacenado.split(":");
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);

            MessageDigest md = MessageDigest.getInstance(ALGORITMO);
            md.update(salt);
            byte[] hashCalculado = md.digest(passwordPlano.getBytes("UTF-8"));

            return MessageDigest.isEqual(hashCalculado, hashEsperado);
        } catch (Exception e) {
            return false;
        }
    }
}
