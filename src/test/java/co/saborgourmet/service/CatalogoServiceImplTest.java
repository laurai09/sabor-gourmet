package co.saborgourmet.service;

import co.saborgourmet.dao.ProductoDAO;
import co.saborgourmet.dao.RestauranteDAO;
import co.saborgourmet.modelo.Restaurante;
import co.saborgourmet.service.impl.CatalogoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Pruebas unitarias del módulo de catálogo e inventario (CatalogoService). */
@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogoService - módulo de catálogo e inventario")
class CatalogoServiceImplTest {

    @Mock
    private RestauranteDAO restauranteDAO;
    @Mock
    private ProductoDAO productoDAO;

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        catalogoService = new CatalogoServiceImpl(restauranteDAO, productoDAO);
    }

    @Test
    @DisplayName("Registrar producto con precio negativo debe lanzar NegocioException")
    void registrarProductoConPrecioInvalido() {
        NegocioException ex = assertThrows(NegocioException.class, () ->
                catalogoService.registrarProducto(1, "Jugo", "Jugo natural", BigDecimal.valueOf(-500), 10));
        assertTrue(ex.getMessage().toLowerCase().contains("precio"));
        verifyNoInteractions(productoDAO);
    }

    @Test
    @DisplayName("Registrar producto sin nombre debe lanzar NegocioException")
    void registrarProductoSinNombre() {
        assertThrows(NegocioException.class, () ->
                catalogoService.registrarProducto(1, "", "desc", BigDecimal.TEN, 5));
    }

    @Test
    @DisplayName("Registrar producto para un restaurante inexistente debe lanzar NegocioException")
    void registrarProductoRestauranteInexistente() {
        when(restauranteDAO.buscarPorId(99)).thenReturn(Optional.empty());

        assertThrows(NegocioException.class, () ->
                catalogoService.registrarProducto(99, "Postre", "desc", BigDecimal.TEN, 5));
    }

    @Test
    @DisplayName("Registrar producto válido debe delegar la creación al DAO")
    void registrarProductoValido() throws Exception {
        Restaurante restaurante = new Restaurante(1, "La Casa", "Restaurante", "Calle 1", "300", 1, true);
        when(restauranteDAO.buscarPorId(1)).thenReturn(Optional.of(restaurante));

        catalogoService.registrarProducto(1, "Postre", "desc", BigDecimal.valueOf(5000), 8);

        verify(productoDAO, times(1)).crear(any());
    }

    @Test
    @DisplayName("Actualizar inventario con stock negativo debe lanzar NegocioException")
    void actualizarInventarioNegativo() {
        assertThrows(NegocioException.class, () ->
                catalogoService.actualizarInventario(1, -3));
        verifyNoInteractions(productoDAO);
    }
}
