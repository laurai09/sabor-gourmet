package com.saborgourmet.movil;

import static org.junit.Assert.assertEquals;

import com.saborgourmet.movil.modelo.DetallePedido;
import com.saborgourmet.movil.modelo.Pedido;

import org.junit.Test;

/**
 * Pruebas unitarias de la regla de negocio recalcularTotal() de la
 * clase Pedido, la misma logica que existe en el backend web.
 */
public class PedidoTest {

    @Test
    public void recalcularTotal_sumaElSubtotalDeTodosLosDetalles() {
        Pedido pedido = new Pedido();
        pedido.getDetalles().add(new DetallePedido(1L, "Bandeja paisa", 22000.0, 1));
        pedido.getDetalles().add(new DetallePedido(2L, "Jugo de mora", 5000.0, 2));

        double total = pedido.recalcularTotal();

        // 22000 + (5000 * 2) = 32000
        assertEquals(32000.0, total, 0.01);
        assertEquals(32000.0, pedido.getTotal(), 0.01);
    }

    @Test
    public void recalcularTotal_conListaVacia_devuelveCero() {
        Pedido pedido = new Pedido();
        assertEquals(0.0, pedido.recalcularTotal(), 0.01);
    }
}
