package co.saborgourmet.dao.impl;

import co.saborgourmet.conexion.ConexionBD;
import co.saborgourmet.dao.UsuarioDAO;
import co.saborgourmet.modelo.Usuario;

import java.sql.*;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC de {@link UsuarioDAO} para MySQL.
 *
 * Mecanismo de seguridad: todas las consultas usan PreparedStatement
 * con parámetros ligados (?) — nunca concatenación de Strings — para
 * prevenir inyección SQL.
 *
 * Capa: Persistencia
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    private static final Logger LOG = Logger.getLogger(UsuarioDAOImpl.class.getName());

    private static final String SQL_INSERT =
            "INSERT INTO usuarios (nombre, correo, password_hash, rol, activo) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_CORREO =
            "SELECT id, nombre, correo, password_hash, rol, activo FROM usuarios WHERE correo = ?";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nombre, correo, password_hash, rol, activo FROM usuarios WHERE id = ?";
    private static final String SQL_EXISTE_CORREO =
            "SELECT 1 FROM usuarios WHERE correo = ?";

    @Override
    public Usuario crear(Usuario usuario) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getPasswordHash());
            ps.setString(4, usuario.getRol());
            ps.setBoolean(5, usuario.isActivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creando usuario", e);
            throw new RuntimeException("No fue posible registrar el usuario", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_CORREO)) {

            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error buscando usuario por correo", e);
            throw new RuntimeException("Error consultando usuario", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error buscando usuario por id", e);
            throw new RuntimeException("Error consultando usuario", e);
        }
    }

    @Override
    public boolean existeCorreo(String correo) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_CORREO)) {

            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error verificando existencia de correo", e);
            throw new RuntimeException("Error consultando usuario", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setCorreo(rs.getString("correo"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(rs.getString("rol"));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
