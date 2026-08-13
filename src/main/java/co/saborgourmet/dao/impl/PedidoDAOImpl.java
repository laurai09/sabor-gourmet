package co.saborgourmet.dao.impl;

import co.saborgourmet.conexion.ConexionBD;
import co.saborgourmet.dao.PedidoDAO;
import co.saborgourmet.modelo.DetallePedido;
import co.saborgourmet.modelo.Pedido;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC de {@link PedidoDAO}.
 *
 * El guardado de pedido + detalles se realiza dentro de una única
 * TRANSACCIÓN (commit/rollback manual) para garantizar consistencia:
 * si falla el registro de un detalle, se revierte todo el pedido.
 *
 * Capa: Persistencia
 */
public class PedidoDAOImpl implements PedidoDAO {

    private static final Logger LOG = Logger.getLogger(PedidoDAOImpl.class.getName());

    private static final String SQL_INSERT_PEDIDO =
            "INSERT INTO pedidos (id_cliente, id_restaurante, fecha, estado, total) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_DETALLE =
            "INSERT INTO detalle_pedido (id_pedido, id_producto, nombre_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_STOCK =
            "UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?";
    private static final String SQL_PEDIDO_POR_ID =
            "SELECT id, id_cliente, id_restaurante, fecha, estado, total FROM pedidos WHERE id = ?";
    private static final String SQL_DETALLES_POR_PEDIDO =
            "SELECT id, id_pedido, id_producto, nombre_producto, cantidad, precio_unitario FROM detalle_pedido WHERE id_pedido = ?";
    private static final String SQL_POR_CLIENTE =
            "SELECT id, id_cliente, id_restaurante, fecha, estado, total FROM pedidos WHERE id_cliente = ? ORDER BY fecha DESC";
    private static final String SQL_POR_RESTAURANTE =
            "SELECT id, id_cliente, id_restaurante, fecha, estado, total FROM pedidos WHERE id_restaurante = ? ORDER BY fecha DESC";
    private static final String SQL_TOTAL_VENTAS =
            "SELECT COALESCE(SUM(total),0) AS total_ventas FROM pedidos WHERE id_restaurante = ? " +
            "AND estado <> 'CANCELADO' AND DATE(fecha) BETWEEN ? AND ?";
    private static final String SQL_UPDATE_ESTADO =
            "UPDATE pedidos SET estado = ? WHERE id = ?";

    @Override
    public Pedido guardarConDetalles(Pedido pedido) {
        Connection con = null;
        try {
            con = ConexionBD.getInstancia().obtenerConexion();
            con.setAutoCommit(false); // INICIO DE TRANSACCIÓN

            try (PreparedStatement psPedido = con.prepareStatement(SQL_INSERT_PEDIDO, Statement.RETURN_GENERATED_KEYS)) {
                psPedido.setInt(1, pedido.getIdCliente());
                psPedido.setInt(2, pedido.getIdRestaurante());
                psPedido.setTimestamp(3, Timestamp.valueOf(pedido.getFecha() != null ? pedido.getFecha() : LocalDateTime.now()));
                psPedido.setString(4, pedido.getEstado());
                psPedido.setBigDecimal(5, pedido.getTotal());
                psPedido.executeUpdate();

                try (ResultSet rs = psPedido.getGeneratedKeys()) {
                    if (rs.next()) {
                        pedido.setId(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement psDetalle = con.prepareStatement(SQL_INSERT_DETALLE);
                 PreparedStatement psStock = con.prepareStatement(SQL_UPDATE_STOCK)) {

                for (DetallePedido d : pedido.getDetalles()) {
                    psDetalle.setInt(1, pedido.getId());
                    psDetalle.setInt(2, d.getIdProducto());
                    psDetalle.setString(3, d.getNombreProducto());
                    psDetalle.setInt(4, d.getCantidad());
                    psDetalle.setBigDecimal(5, d.getPrecioUnitario());
                    psDetalle.addBatch();

                    // Descuenta inventario de forma atómica (evita condiciones de carrera con "stock >= ?")
                    psStock.setInt(1, d.getCantidad());
                    psStock.setInt(2, d.getIdProducto());
                    psStock.setInt(3, d.getCantidad());
                    int filas = psStock.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("Stock insuficiente para el producto id=" + d.getIdProducto());
                    }
                }
                psDetalle.executeBatch();
            }

            con.commit(); // CONFIRMA TRANSACCIÓN
            return pedido;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // REVIERTE TODO ANTE CUALQUIER ERROR
                } catch (SQLException ex) {
                    LOG.log(Level.SEVERE, "Error haciendo rollback", ex);
                }
            }
            LOG.log(Level.SEVERE, "Error guardando pedido con detalles", e);
            throw new RuntimeException("No fue posible registrar el pedido: " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    LOG.log(Level.WARNING, "Error cerrando conexión", ex);
                }
            }
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(int id) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_PEDIDO_POR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido pedido = mapearPedido(rs);
                    pedido.setDetalles(cargarDetalles(con, pedido.getId()));
                    return Optional.of(pedido);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error buscando pedido", e);
            throw new RuntimeException("Error consultando pedido", e);
        }
    }

    @Override
    public List<Pedido> listarPorCliente(int idCliente) {
        return listarConQuery(SQL_POR_CLIENTE, idCliente);
    }

    @Override
    public List<Pedido> listarPorRestaurante(int idRestaurante) {
        return listarConQuery(SQL_POR_RESTAURANTE, idRestaurante);
    }

    private List<Pedido> listarConQuery(String sql, int parametro) {
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPedido(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listando pedidos", e);
            throw new RuntimeException("Error consultando pedidos", e);
        }
    }

    @Override
    public double totalVentasPorRestaurante(int idRestaurante, String fechaInicio, String fechaFin) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_TOTAL_VENTAS)) {

            ps.setInt(1, idRestaurante);
            ps.setString(2, fechaInicio);
            ps.setString(3, fechaFin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("total_ventas") : 0.0;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error calculando reporte de ventas", e);
            throw new RuntimeException("Error generando reporte", e);
        }
    }

    @Override
    public void actualizarEstado(int idPedido, String nuevoEstado) {
        try (Connection con = ConexionBD.getInstancia().obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE_ESTADO)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error actualizando estado del pedido", e);
            throw new RuntimeException("Error actualizando pedido", e);
        }
    }

    private List<DetallePedido> cargarDetalles(Connection con, int idPedido) throws SQLException {
        List<DetallePedido> detalles = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SQL_DETALLES_POR_PEDIDO)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setId(rs.getInt("id"));
                    d.setIdPedido(rs.getInt("id_pedido"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setNombreProducto(rs.getString("nombre_producto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    detalles.add(d);
                }
            }
        }
        return detalles;
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setIdRestaurante(rs.getInt("id_restaurante"));
        Timestamp ts = rs.getTimestamp("fecha");
        p.setFecha(ts != null ? ts.toLocalDateTime() : null);
        p.setEstado(rs.getString("estado"));
        p.setTotal(rs.getBigDecimal("total"));
        return p;
    }
}
