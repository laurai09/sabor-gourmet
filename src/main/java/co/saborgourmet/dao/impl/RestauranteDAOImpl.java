package co.saborgourmet.dao.impl;

import co.saborgourmet.conexion.ConexionBD;
import co.saborgourmet.dao.RestauranteDAO;
import co.saborgourmet.modelo.Restaurante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Implementación JDBC de {@link RestauranteDAO} para MySQL. Capa: Persistencia. */
public class RestauranteDAOImpl implements RestauranteDAO {

    private static final Logger LOG = Logger.getLogger(RestauranteDAOImpl.class.getName());

    private static final String SQL_INSERT =
            "INSERT INTO restaurantes (nombre, categoria, direccion, telefono, id_propietario, activo) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR_ACTIVOS =
            "SELECT id, nombre, categoria, direccion, telefono, id_propietario, activo FROM restaurantes WHERE activo = TRUE ORDER BY nombre";
    private static final String SQL_POR_ID =
            "SELECT id, nombre, categoria, direccion, telefono, id_propietario, activo FROM restaurantes WHERE id = ?";
    private static final String SQL_POR_PROPIETARIO =
            "SELECT id, nombre, categoria, direccion, telefono, id_propietario, activo FROM restaurantes WHERE id_propietario = ?";

    @Override
    public Restaurante crear(Restaurante r) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getNombre());
            ps.setString(2, r.getCategoria());
            ps.setString(3, r.getDireccion());
            ps.setString(4, r.getTelefono());
            ps.setInt(5, r.getIdPropietario());
            ps.setBoolean(6, r.isActivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId(rs.getInt(1));
                }
            }
            return r;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creando restaurante", e);
            throw new RuntimeException("No fue posible registrar el restaurante", e);
        }
    }

    @Override
    public List<Restaurante> listarActivos() {
        List<Restaurante> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listando restaurantes", e);
            throw new RuntimeException("Error consultando restaurantes", e);
        }
    }

    @Override
    public Optional<Restaurante> buscarPorId(int id) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error buscando restaurante por id", e);
            throw new RuntimeException("Error consultando restaurante", e);
        }
    }

    @Override
    public List<Restaurante> listarPorPropietario(int idPropietario) {
        List<Restaurante> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_PROPIETARIO)) {

            ps.setInt(1, idPropietario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listando restaurantes por propietario", e);
            throw new RuntimeException("Error consultando restaurantes", e);
        }
    }

    private Restaurante mapear(ResultSet rs) throws SQLException {
        Restaurante r = new Restaurante();
        r.setId(rs.getInt("id"));
        r.setNombre(rs.getString("nombre"));
        r.setCategoria(rs.getString("categoria"));
        r.setDireccion(rs.getString("direccion"));
        r.setTelefono(rs.getString("telefono"));
        r.setIdPropietario(rs.getInt("id_propietario"));
        r.setActivo(rs.getBoolean("activo"));
        return r;
    }
}
