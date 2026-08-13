package co.saborgourmet.dao;

import co.saborgourmet.modelo.Usuario;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Usuario}.
 *
 * Patrón de diseño aplicado: DAO (Data Access Object) — separa la
 * lógica de negocio del detalle de acceso a datos (JDBC/SQL), de modo
 * que la capa de servicio dependa de una abstracción y no de una
 * implementación concreta (principio de inversión de dependencias).
 *
 * Capa: Persistencia
 */
public interface UsuarioDAO {

    Usuario crear(Usuario usuario);

    Optional<Usuario> buscarPorCorreo(String correo);

    Optional<Usuario> buscarPorId(int id);

    boolean existeCorreo(String correo);
}
