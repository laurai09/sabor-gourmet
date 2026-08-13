package co.saborgourmet.service.impl;

import co.saborgourmet.dao.PedidoDAO;
import co.saborgourmet.dao.ProductoDAO;
import co.saborgourmet.dao.impl.PedidoDAOImpl;
import co.saborgourmet.dao.impl.ProductoDAOImpl;
import co.saborgourmet.modelo.DetallePedido;
import co.saborgourmet.modelo.Pedido;
import co.saborgourmet.modelo.Producto;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.PedidoService;

import java.util.List;
import java.util.Map;

/**
 * Implementación de {@link PedidoService}: orquesta {@link ProductoDAO}
 * (para validar stock y precio real) y {@link PedidoDAO} (para
 * persistir el pedido). Encapsula la regla de negocio central del
 * módulo de ventas.
 *
 * Capa: Negocio / Servicio
 */
public class PedidoServiceImpl implements PedidoService {

    private final PedidoDAO pedidoDAO;
    private final ProductoDAO productoDAO;

    public PedidoServiceImpl() {
        this(new PedidoDAOImpl(), new ProductoDAOImpl());
    }

    public PedidoServiceImpl(PedidoDAO pedidoDAO, ProductoDAO productoDAO) {
        this.pedidoDAO = pedidoDAO;
        this.productoDAO = productoDAO;
    }

    @Override
    public Pedido registrarPedido(int idCliente, int idRestaurante, Map<Integer, Integer> carrito) throws NegocioException {
        if (carrito == null || carrito.isEmpty()) {
            throw new NegocioException("El carrito está vacío.");
        }

        Pedido pedido = new Pedido(idCliente, idRestaurante);

        for (Map.Entry<Integer, Integer> item : carrito.entrySet()) {
            int idProducto = item.getKey();
            int cantidad = item.getValue();

            if (cantidad <= 0) {
                throw new NegocioException("La cantidad de un producto debe ser mayor a cero.");
            }

            Producto producto = productoDAO.buscarPorId(idProducto)
                    .orElseThrow(() -> new NegocioException("Un producto del carrito ya no existe."));

            if (producto.getIdRestaurante() != idRestaurante) {
                throw new NegocioException("No se pueden mezclar productos de distintos restaurantes en un mismo pedido.");
            }
            if (!producto.puedeVenderse(cantidad)) {
                throw new NegocioException("Stock insuficiente para: " + producto.getNombre());
            }

            // El precio se toma SIEMPRE de la base de datos, nunca del formulario/cliente
            DetallePedido detalle = new DetallePedido(producto.getId(), producto.getNombre(),
                    cantidad, producto.getPrecio());
            pedido.agregarDetalle(detalle);
        }

        try {
            return pedidoDAO.guardarConDetalles(pedido);
        } catch (RuntimeException e) {
            throw new NegocioException("No fue posible procesar el pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pedido> historialCliente(int idCliente) {
        return pedidoDAO.listarPorCliente(idCliente);
    }

    @Override
    public List<Pedido> pedidosDelRestaurante(int idRestaurante) {
        return pedidoDAO.listarPorRestaurante(idRestaurante);
    }

    @Override
    public void cambiarEstado(int idPedido, String nuevoEstado) throws NegocioException {
        List<String> validos = List.of(
                Pedido.ESTADO_PENDIENTE, Pedido.ESTADO_CONFIRMADO, Pedido.ESTADO_EN_PREPARACION,
                Pedido.ESTADO_ENTREGADO, Pedido.ESTADO_CANCELADO);
        if (!validos.contains(nuevoEstado)) {
            throw new NegocioException("Estado de pedido no válido.");
        }
        pedidoDAO.actualizarEstado(idPedido, nuevoEstado);
    }

    @Override
    public double reporteVentas(int idRestaurante, String fechaInicio, String fechaFin) {
        return pedidoDAO.totalVentasPorRestaurante(idRestaurante, fechaInicio, fechaFin);
    }
}
