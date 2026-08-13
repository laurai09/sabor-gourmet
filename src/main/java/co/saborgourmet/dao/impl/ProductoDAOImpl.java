package co.saborgourmet.dao.impl;

import co.saborgourmet.conexion.ConexionBD;
import co.saborgourmet.dao.ProductoDAO;
import co.saborgourmet.modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Implementación JDBC de {@link ProductoDAO} para MySQL. Capa: Persistencia. */
public class ProductoDAOImpl implements ProductoDAO {

    private static final Logger LOG = Logger.getLogger(ProductoDAOImpl.class.getName());

    private static final String SQL_INSERT =
            "INSERT INTO productos (id_restaurante, nombre, descripcion, precio, stock, disponible) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_POR_RESTAURANTE =
            "SELECT id, id_restaurante, nombre, descripcion, precio, stock, disponible FROM productos WHERE id_restaurante = ? ORDER BY nombre";
    private static final String SQL_POR_ID =
            "SELECT id, id_restaurante, nombre, descripcion, precio, stock, disponible FROM productos WHERE id = ?";
    private static final String SQL_UPDATE_STOCK =
            "UPDATE productos SET stock = ? WHERE id = ?";
    private static final String SQL_UPDATE =
            "UPDATE productos SET nombre=?, descripcion=?, precio=?, stock=?, disponible=? WHERE id=?";

    @Override
    public Producto crear(Producto p) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdRestaurante());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setBoolean(6, p.isDisponible());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
            return p;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creando producto", e);
            throw new RuntimeException("No fue posible registrar el producto", e);
        }
    }

    @Override
    public List<Producto> listarPorRestaurante(int idRestaurante) {
        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_RESTAURANTE)) {

            ps.setInt(1, idRestaurante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listando productos", e);
            throw new RuntimeException("Error consultando productos", e);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int id) {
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
            LOG.log(Level.SEVERE, "Error buscando producto", e);
            throw new RuntimeException("Error consultando producto", e);
        }
    }

    @Override
    public void actualizarStock(int idProducto, int nuevoStock) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE_STOCK)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error actualizando stock", e);
            throw new RuntimeException("Error actualizando inventario", e);
        }
    }

    @Override
    public void actualizar(Producto p) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setBoolean(5, p.isDisponible());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error actualizando producto", e);
            throw new RuntimeException("Error actualizando producto", e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setIdRestaurante(rs.getInt("id_restaurante"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setStock(rs.getInt("stock"));
        p.setDisponible(rs.getBoolean("disponible"));
        return p;
    }
}
