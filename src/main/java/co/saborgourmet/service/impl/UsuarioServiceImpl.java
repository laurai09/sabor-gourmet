package co.saborgourmet.service.impl;

import co.saborgourmet.dao.UsuarioDAO;
import co.saborgourmet.dao.impl.UsuarioDAOImpl;
import co.saborgourmet.modelo.Usuario;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.UsuarioService;
import co.saborgourmet.util.PasswordUtil;
import co.saborgourmet.util.ValidacionUtil;

import java.util.Optional;

/**
 * Implementación de {@link UsuarioService}.
 *
 * Reúne las reglas de negocio del módulo de autenticación:
 * validación de datos, verificación de duplicados, hash de
 * contraseñas y verificación de credenciales. Depende de la
 * ABSTRACCIÓN {@link UsuarioDAO}, no de su implementación concreta,
 * lo que permite sustituirla fácilmente en pruebas unitarias
 * (inyección de dependencias por constructor).
 *
 * Capa: Negocio / Servicio
 */
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDAO usuarioDAO;

    /** Constructor por defecto: usa la implementación JDBC en producción. */
    public UsuarioServiceImpl() {
        this(new UsuarioDAOImpl());
    }

    /** Constructor para inyección de dependencias (usado en pruebas unitarias con mocks). */
    public UsuarioServiceImpl(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Usuario registrar(String nombre, String correo, String password, String rol) throws NegocioException {
        if (!ValidacionUtil.esTextoNoVacio(nombre)) {
            throw new NegocioException("El nombre es obligatorio.");
        }
        if (!ValidacionUtil.esCorreoValido(correo)) {
            throw new NegocioException("El correo electrónico no es válido.");
        }
        if (!ValidacionUtil.esPasswordSegura(password)) {
            throw new NegocioException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (usuarioDAO.existeCorreo(correo)) {
            throw new NegocioException("Ya existe una cuenta registrada con ese correo.");
        }

        String rolFinal = ("ADMIN".equalsIgnoreCase(rol)) ? "ADMIN" : "CLIENTE";
        String hash = PasswordUtil.generarHash(password);

        Usuario nuevo = new Usuario(0, nombre.trim(), correo.trim().toLowerCase(), hash, rolFinal, true);
        return usuarioDAO.crear(nuevo);
    }

    @Override
    public Usuario autenticar(String correo, String password) throws NegocioException {
        if (!ValidacionUtil.esTextoNoVacio(correo) || !ValidacionUtil.esTextoNoVacio(password)) {
            throw new NegocioException("Debe ingresar correo y contraseña.");
        }

        Optional<Usuario> encontrado = usuarioDAO.buscarPorCorreo(correo.trim().toLowerCase());
        if (!encontrado.isPresent()) {
            // Mensaje genérico a propósito: no revelar si el correo existe o no (seguridad)
            throw new NegocioException("Credenciales inválidas.");
        }

        Usuario usuario = encontrado.get();
        if (!usuario.isActivo()) {
            throw new NegocioException("La cuenta se encuentra inactiva. Contacte al administrador.");
        }
        if (!PasswordUtil.verificar(password, usuario.getPasswordHash())) {
            throw new NegocioException("Credenciales inválidas.");
        }

        return usuario;
    }
}
