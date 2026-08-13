package co.saborgourmet.dao;

import co.saborgourmet.modelo.Pedido;
import java.util.List;
import java.util.Optional;

/** Contrato DAO para {@link Pedido} y sus detalles. Capa: Persistencia. */
public interface PedidoDAO {

    /** Guarda el pedido y sus detalles de forma transaccional (todo o nada). */
    Pedido guardarConDetalles(Pedido pedido);

    Optional<Pedido> buscarPorId(int id);

    List<Pedido> listarPorCliente(int idCliente);

    List<Pedido> listarPorRestaurante(int idRestaurante);

    /** Reporte simple de ventas totales por restaurante en un rango de fechas (yyyy-MM-dd). */
    double totalVentasPorRestaurante(int idRestaurante, String fechaInicio, String fechaFin);

    void actualizarEstado(int idPedido, String nuevoEstado);
}
