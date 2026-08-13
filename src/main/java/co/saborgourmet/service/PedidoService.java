package co.saborgourmet.service;

import co.saborgourmet.modelo.Pedido;
import java.util.List;
import java.util.Map;

/**
 * Servicio de negocio para el módulo de carrito de compras y pedidos.
 * Capa: Negocio / Servicio.
 */
public interface PedidoService {

    /**
     * Registra un pedido a partir de un carrito representado como
     * mapa idProducto -&gt; cantidad. Valida stock y calcula el total
     * a partir de los precios reales almacenados en BD (nunca se
     * confía en precios enviados desde el cliente/JSP).
     */
    Pedido registrarPedido(int idCliente, int idRestaurante, Map<Integer, Integer> carrito) throws NegocioException;

    List<Pedido> historialCliente(int idCliente);

    List<Pedido> pedidosDelRestaurante(int idRestaurante);

    void cambiarEstado(int idPedido, String nuevoEstado) throws NegocioException;

    double reporteVentas(int idRestaurante, String fechaInicio, String fechaFin);
}
