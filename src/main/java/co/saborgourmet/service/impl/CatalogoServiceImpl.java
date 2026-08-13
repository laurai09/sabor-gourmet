package co.saborgourmet.service.impl;

import co.saborgourmet.dao.ProductoDAO;
import co.saborgourmet.dao.RestauranteDAO;
import co.saborgourmet.dao.impl.ProductoDAOImpl;
import co.saborgourmet.dao.impl.RestauranteDAOImpl;
import co.saborgourmet.modelo.Producto;
import co.saborgourmet.modelo.Restaurante;
import co.saborgourmet.service.CatalogoService;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.util.ValidacionUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación de {@link CatalogoService}. Reutiliza los DAO de
 * Restaurante y Producto (componentes reutilizables entre módulos:
 * catálogo público de clientes y panel administrativo).
 *
 * Capa: Negocio / Servicio
 */
public class CatalogoServiceImpl implements CatalogoService {

    private final RestauranteDAO restauranteDAO;
    private final ProductoDAO productoDAO;

    public CatalogoServiceImpl() {
        this(new RestauranteDAOImpl(), new ProductoDAOImpl());
    }

    public CatalogoServiceImpl(RestauranteDAO restauranteDAO, ProductoDAO productoDAO) {
        this.restauranteDAO = restauranteDAO;
        this.productoDAO = productoDAO;
    }

    @Override
    public List<Restaurante> listarRestaurantesActivos() {
        return restauranteDAO.listarActivos();
    }

    @Override
    public List<Producto> listarProductosDeRestaurante(int idRestaurante) throws NegocioException {
        if (!restauranteDAO.buscarPorId(idRestaurante).isPresent()) {
            throw new NegocioException("El restaurante solicitado no existe.");
        }
        return productoDAO.listarPorRestaurante(idRestaurante);
    }

    @Override
    public Producto registrarProducto(int idRestaurante, String nombre, String descripcion,
                                       BigDecimal precio, int stock) throws NegocioException {
        if (!ValidacionUtil.esTextoNoVacio(nombre)) {
            throw new NegocioException("El nombre del producto es obligatorio.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("El precio debe ser mayor a cero.");
        }
        if (stock < 0) {
            throw new NegocioException("El stock inicial no puede ser negativo.");
        }
        Restaurante restaurante = restauranteDAO.buscarPorId(idRestaurante)
                .orElseThrow(() -> new NegocioException("El restaurante no existe."));

        Producto producto = new Producto(0, restaurante.getId(), nombre.trim(),
                descripcion, precio, stock, true);
        return productoDAO.crear(producto);
    }

    @Override
    public void actualizarInventario(int idProducto, int nuevoStock) throws NegocioException {
        if (nuevoStock < 0) {
            throw new NegocioException("El stock no puede ser negativo.");
        }
        productoDAO.buscarPorId(idProducto)
                .orElseThrow(() -> new NegocioException("El producto no existe."));
        productoDAO.actualizarStock(idProducto, nuevoStock);
    }
}
