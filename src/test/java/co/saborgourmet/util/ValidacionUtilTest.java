package co.saborgourmet.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias del mecanismo de seguridad de validación de entradas. */
@DisplayName("ValidacionUtil - validación y saneamiento de entradas")
class ValidacionUtilTest {

    @ParameterizedTest
    @ValueSource(strings = {"ana@correo.com", "juan.perez@dominio.co", "user+tag@mail.org"})
    @DisplayName("Correos con formato válido deben aceptarse")
    void correosValidos(String correo) {
        assertTrue(ValidacionUtil.esCorreoValido(correo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"sin-arroba", "falta@dominio", "@sinusuario.com", ""})
    @DisplayName("Correos con formato inválido deben rechazarse")
    void correosInvalidos(String correo) {
        assertFalse(ValidacionUtil.esCorreoValido(correo));
    }

    @Test
    @DisplayName("escaparHtml debe neutralizar etiquetas para prevenir XSS")
    void escaparHtmlPreveXss() {
        String entrada = "<script>alert('xss')</script>";
        String resultado = ValidacionUtil.escaparHtml(entrada);
        assertFalse(resultado.contains("<script>"));
        assertTrue(resultado.contains("&lt;script&gt;"));
    }

    @ParameterizedTest
    @CsvSource({"123456,true", "12345,false", "clave123,true", "'',false"})
    @DisplayName("La contraseña debe tener al menos 6 caracteres")
    void passwordSegura(String password, boolean esperado) {
        assertEquals(esperado, ValidacionUtil.esPasswordSegura(password));
    }

    @Test
    @DisplayName("esEnteroPositivo debe rechazar valores no numéricos o negativos")
    void enteroPositivo() {
        assertTrue(ValidacionUtil.esEnteroPositivo("5"));
        assertFalse(ValidacionUtil.esEnteroPositivo("-1"));
        assertFalse(ValidacionUtil.esEnteroPositivo("abc"));
    }
}
