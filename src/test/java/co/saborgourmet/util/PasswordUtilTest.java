package co.saborgourmet.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias del mecanismo de seguridad de contraseñas. */
@DisplayName("PasswordUtil - hashing de contraseñas")
class PasswordUtilTest {

    @Test
    @DisplayName("El hash generado nunca debe ser igual a la contraseña original")
    void hashDistintoDeOriginal() {
        String hash = PasswordUtil.generarHash("miClaveSegura1");
        assertNotEquals("miClaveSegura1", hash);
    }

    @Test
    @DisplayName("Dos hashes de la misma contraseña deben ser distintos (salt aleatoria)")
    void hashesDistintosParaMismaClave() {
        String hash1 = PasswordUtil.generarHash("claveIgual");
        String hash2 = PasswordUtil.generarHash("claveIgual");
        assertNotEquals(hash1, hash2, "Cada hash debe usar una sal distinta");
    }

    @Test
    @DisplayName("Verificar con la contraseña correcta debe retornar true")
    void verificarClaveCorrecta() {
        String hash = PasswordUtil.generarHash("claveCorrecta");
        assertTrue(PasswordUtil.verificar("claveCorrecta", hash));
    }

    @Test
    @DisplayName("Verificar con una contraseña incorrecta debe retornar false")
    void verificarClaveIncorrecta() {
        String hash = PasswordUtil.generarHash("claveCorrecta");
        assertFalse(PasswordUtil.verificar("claveEquivocada", hash));
    }
}
