package com.saborgourmet.movil;

import static org.junit.Assert.assertEquals;

import com.saborgourmet.movil.modelo.DetallePedido;

import org.junit.Test;

public class DetallePedidoTest {

    @Test
    public void getSubtotal_multiplicaPrecioUnitarioPorCantidad() {
        DetallePedido detalle = new DetallePedido(1L, "Limonada de coco", 7000.0, 3);
        assertEquals(21000.0, detalle.getSubtotal(), 0.01);
    }
}
