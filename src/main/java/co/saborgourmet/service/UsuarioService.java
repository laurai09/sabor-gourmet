package co.saborgourmet.service;

import co.saborgourmet.modelo.Usuario;

/**
 * Servicio de negocio para autenticación y registro de usuarios.
 * Capa: Negocio / Servicio (entre Presentación y Persistencia).
 */
public interface UsuarioService {

    Usuario registrar(String nombre, String correo, String password, String rol) throws NegocioException;

    Usuario autenticar(String correo, String password) throws NegocioException;
}
