package co.saborgourmet.service;

import co.saborgourmet.modelo.DetallePedido;
import co.saborgourmet.modelo.Pedido;
import co.saborgourmet.modelo.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de las reglas de negocio embebidas en el modelo de dominio. */
@DisplayName("Modelo de dominio - Pedido y Producto")
class PedidoModeloTest {

    @Test
    @DisplayName("agregarDetalle debe recalcular el total automáticamente")
    void agregarDetalleRecalculaTotal() {
        Pedido pedido = new Pedido(1, 1);
        pedido.agregarDetalle(new DetallePedido(1, "Bandeja paisa", 2, BigDecimal.valueOf(22000)));
        pedido.agregarDetalle(new DetallePedido(2, "Jugo", 1, BigDecimal.valueOf(6000)));

        assertEquals(0, BigDecimal.valueOf(50000).compareTo(pedido.getTotal()));
    }

    @Test
    @DisplayName("puedeVenderse debe validar disponibilidad y stock suficiente")
    void puedeVenderseValidaStock() {
        Producto producto = new Producto(1, 1, "Arepa", "desc", BigDecimal.valueOf(3000), 3, true);

        assertTrue(producto.puedeVenderse(3));
        assertFalse(producto.puedeVenderse(4));
    }

    @Test
    @DisplayName("puedeVenderse debe ser falso si el producto no está disponible")
    void puedeVenderseFalsoSiNoDisponible() {
        Producto producto = new Producto(1, 1, "Arepa", "desc", BigDecimal.valueOf(3000), 10, false);
        assertFalse(producto.puedeVenderse(1));
    }
}
