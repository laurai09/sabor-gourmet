package co.saborgourmet.dao;

import co.saborgourmet.modelo.Restaurante;
import java.util.List;
import java.util.Optional;

/** Contrato DAO para {@link Restaurante}. Capa: Persistencia. */
public interface RestauranteDAO {

    Restaurante crear(Restaurante restaurante);

    List<Restaurante> listarActivos();

    Optional<Restaurante> buscarPorId(int id);

    List<Restaurante> listarPorPropietario(int idPropietario);
}
