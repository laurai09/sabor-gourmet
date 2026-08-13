package co.saborgourmet.dao;

import co.saborgourmet.modelo.Producto;
import java.util.List;
import java.util.Optional;

/** Contrato DAO para {@link Producto} (catálogo e inventario). Capa: Persistencia. */
public interface ProductoDAO {

    Producto crear(Producto producto);

    List<Producto> listarPorRestaurante(int idRestaurante);

    Optional<Producto> buscarPorId(int id);

    void actualizarStock(int idProducto, int nuevoStock);

    void actualizar(Producto producto);
}
