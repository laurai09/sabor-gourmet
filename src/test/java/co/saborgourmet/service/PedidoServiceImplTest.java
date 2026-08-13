package co.saborgourmet.service;

import co.saborgourmet.dao.PedidoDAO;
import co.saborgourmet.dao.ProductoDAO;
import co.saborgourmet.modelo.Pedido;
import co.saborgourmet.modelo.Producto;
import co.saborgourmet.service.impl.PedidoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del módulo de pedidos/carrito (PedidoService).
 * Valida las reglas de negocio críticas: verificación de stock,
 * cálculo de totales a partir del precio real en BD, y que nunca se
 * mezclen productos de restaurantes distintos en un mismo pedido.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PedidoService - módulo de carrito y pedidos")
class PedidoServiceImplTest {

    @Mock
    private PedidoDAO pedidoDAO;
    @Mock
    private ProductoDAO productoDAO;

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoServiceImpl(pedidoDAO, productoDAO);
    }

    private Producto productoDisponible(int id, int idRestaurante, String nombre, double precio, int stock) {
        return new Producto(id, idRestaurante, nombre, "desc", BigDecimal.valueOf(precio), stock, true);
    }

    @Test
    @DisplayName("Registrar pedido con stock suficiente calcula el total correctamente")
    void registrarPedidoConStockSuficiente() throws Exception {
        Producto bandeja = productoDisponible(1, 10, "Bandeja paisa", 22000, 5);
        when(productoDAO.buscarPorId(1)).thenReturn(Optional.of(bandeja));
        when(pedidoDAO.guardarConDetalles(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(100);
            return p;
        });

        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        carrito.put(1, 2); // 2 bandejas paisas

        Pedido pedido = pedidoService.registrarPedido(7, 10, carrito);

        assertEquals(100, pedido.getId());
        assertEquals(0, BigDecimal.valueOf(44000).compareTo(pedido.getTotal()));
        verify(pedidoDAO, times(1)).guardarConDetalles(any(Pedido.class));
    }

    @Test
    @DisplayName("Registrar pedido con stock insuficiente debe lanzar NegocioException")
    void registrarPedidoConStockInsuficiente() {
        Producto ajiaco = productoDisponible(2, 10, "Ajiaco", 18000, 1);
        when(productoDAO.buscarPorId(2)).thenReturn(Optional.of(ajiaco));

        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        carrito.put(2, 5); // pide 5, solo hay 1

        NegocioException ex = assertThrows(NegocioException.class, () ->
                pedidoService.registrarPedido(7, 10, carrito));
        assertTrue(ex.getMessage().toLowerCase().contains("stock"));
        verify(pedidoDAO, never()).guardarConDetalles(any());
    }

    @Test
    @DisplayName("Registrar pedido con carrito vacío debe lanzar NegocioException")
    void registrarPedidoConCarritoVacio() {
        assertThrows(NegocioException.class, () ->
                pedidoService.registrarPedido(7, 10, new LinkedHashMap<>()));
        verifyNoInteractions(pedidoDAO);
    }

    @Test
    @DisplayName("No se puede mezclar productos de restaurantes distintos en un mismo pedido")
    void noPermiteMezclarRestaurantes() {
        Producto deOtroRestaurante = productoDisponible(3, 99, "Pizza", 30000, 10);
        when(productoDAO.buscarPorId(3)).thenReturn(Optional.of(deOtroRestaurante));

        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        carrito.put(3, 1);

        NegocioException ex = assertThrows(NegocioException.class, () ->
                pedidoService.registrarPedido(7, 10, carrito));
        assertTrue(ex.getMessage().toLowerCase().contains("distintos restaurantes"));
    }

    @Test
    @DisplayName("Cambiar a un estado inválido debe lanzar NegocioException")
    void cambiarEstadoInvalido() {
        assertThrows(NegocioException.class, () ->
                pedidoService.cambiarEstado(1, "ESTADO_QUE_NO_EXISTE"));
        verify(pedidoDAO, never()).actualizarEstado(anyInt(), anyString());
    }

    @Test
    @DisplayName("Cambiar a un estado válido debe delegar en el DAO")
    void cambiarEstadoValido() throws Exception {
        pedidoService.cambiarEstado(1, Pedido.ESTADO_CONFIRMADO);
        verify(pedidoDAO, times(1)).actualizarEstado(1, Pedido.ESTADO_CONFIRMADO);
    }
}
