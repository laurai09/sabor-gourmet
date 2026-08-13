package co.saborgourmet.service;

import co.saborgourmet.dao.UsuarioDAO;
import co.saborgourmet.modelo.Usuario;
import co.saborgourmet.service.impl.UsuarioServiceImpl;
import co.saborgourmet.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del módulo de autenticación (UsuarioService).
 *
 * Se usa Mockito para simular {@link UsuarioDAO} y aislar la capa de
 * negocio de la base de datos real, permitiendo probar las reglas de
 * negocio de forma rápida, repetible y sin infraestructura externa.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService - módulo de autenticación")
class UsuarioServiceImplTest {

    @Mock
    private UsuarioDAO usuarioDAO;

    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioServiceImpl(usuarioDAO);
    }

    @Test
    @DisplayName("Registrar un usuario válido debe generar un hash y guardarlo")
    void registrarUsuarioValido() throws Exception {
        when(usuarioDAO.existeCorreo("nuevo@correo.com")).thenReturn(false);
        when(usuarioDAO.crear(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1);
            return u;
        });

        Usuario resultado = usuarioService.registrar("Ana Pérez", "nuevo@correo.com", "clave123", "CLIENTE");

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("CLIENTE", resultado.getRol());
        assertNotEquals("clave123", resultado.getPasswordHash(), "La contraseña nunca debe guardarse en texto plano");
        verify(usuarioDAO, times(1)).crear(any(Usuario.class));
    }

    @Test
    @DisplayName("Registrar con correo ya existente debe lanzar NegocioException")
    void registrarConCorreoDuplicado() {
        when(usuarioDAO.existeCorreo("repetido@correo.com")).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () ->
                usuarioService.registrar("Carlos", "repetido@correo.com", "clave123", "CLIENTE"));

        assertTrue(ex.getMessage().toLowerCase().contains("ya existe"));
        verify(usuarioDAO, never()).crear(any());
    }

    @Test
    @DisplayName("Registrar con correo inválido debe lanzar NegocioException")
    void registrarConCorreoInvalido() {
        assertThrows(NegocioException.class, () ->
                usuarioService.registrar("Carlos", "correo-no-valido", "clave123", "CLIENTE"));
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    @DisplayName("Registrar con contraseña corta debe lanzar NegocioException")
    void registrarConPasswordCorta() {
        assertThrows(NegocioException.class, () ->
                usuarioService.registrar("Carlos", "carlos@correo.com", "123", "CLIENTE"));
    }

    @Test
    @DisplayName("Autenticar con credenciales correctas debe retornar el usuario")
    void autenticarCredencialesCorrectas() throws Exception {
        String hash = PasswordUtil.generarHash("miclave123");
        Usuario usuario = new Usuario(5, "Luisa", "luisa@correo.com", hash, "CLIENTE", true);
        when(usuarioDAO.buscarPorCorreo("luisa@correo.com")).thenReturn(Optional.of(usuario));

        Usuario autenticado = usuarioService.autenticar("luisa@correo.com", "miclave123");

        assertEquals(5, autenticado.getId());
    }

    @Test
    @DisplayName("Autenticar con contraseña incorrecta debe lanzar NegocioException")
    void autenticarConPasswordIncorrecta() {
        String hash = PasswordUtil.generarHash("claveCorrecta");
        Usuario usuario = new Usuario(5, "Luisa", "luisa@correo.com", hash, "CLIENTE", true);
        when(usuarioDAO.buscarPorCorreo("luisa@correo.com")).thenReturn(Optional.of(usuario));

        assertThrows(NegocioException.class, () ->
                usuarioService.autenticar("luisa@correo.com", "claveIncorrecta"));
    }

    @Test
    @DisplayName("Autenticar con correo inexistente debe lanzar NegocioException")
    void autenticarConCorreoInexistente() {
        when(usuarioDAO.buscarPorCorreo(anyString())).thenReturn(Optional.empty());

        assertThrows(NegocioException.class, () ->
                usuarioService.autenticar("noexiste@correo.com", "cualquierClave"));
    }

    @Test
    @DisplayName("Autenticar una cuenta inactiva debe lanzar NegocioException")
    void autenticarCuentaInactiva() {
        String hash = PasswordUtil.generarHash("clave123");
        Usuario usuario = new Usuario(9, "Pedro", "pedro@correo.com", hash, "CLIENTE", false);
        when(usuarioDAO.buscarPorCorreo("pedro@correo.com")).thenReturn(Optional.of(usuario));

        NegocioException ex = assertThrows(NegocioException.class, () ->
                usuarioService.autenticar("pedro@correo.com", "clave123"));
        assertTrue(ex.getMessage().toLowerCase().contains("inactiva"));
    }
}
