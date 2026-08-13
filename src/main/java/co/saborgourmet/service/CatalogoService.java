package co.saborgourmet.service;

import co.saborgourmet.modelo.Producto;
import co.saborgourmet.modelo.Restaurante;
import java.util.List;

/**
 * Servicio de negocio para el módulo de catálogo: restaurantes y
 * productos (incluye control de inventario).
 * Capa: Negocio / Servicio.
 */
public interface CatalogoService {

    List<Restaurante> listarRestaurantesActivos();

    List<Producto> listarProductosDeRestaurante(int idRestaurante) throws NegocioException;

    Producto registrarProducto(int idRestaurante, String nombre, String descripcion,
                                java.math.BigDecimal precio, int stock) throws NegocioException;

    void actualizarInventario(int idProducto, int nuevoStock) throws NegocioException;
}
