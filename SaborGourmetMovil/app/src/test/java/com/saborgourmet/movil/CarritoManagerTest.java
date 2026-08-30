package com.saborgourmet.movil;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.saborgourmet.movil.modelo.Producto;
import com.saborgourmet.movil.util.CarritoManager;

import org.junit.Before;
import org.junit.Test;

/**
 * Pruebas unitarias del modulo Carrito. CarritoManager no depende de
 * ningun componente de Android (Context, Activity, etc.), por eso se
 * puede probar con JUnit puro, sin necesidad de un emulador.
 */
public class CarritoManagerTest {

    private CarritoManager carrito;
    private Producto arepaConQueso;

    @Before
    public void configurar() {
        // El Singleton se reutiliza entre pruebas, asi que se vacia antes
        // de cada caso para que no queden datos de una prueba anterior.
        carrito = CarritoManager.obtenerInstancia();
        carrito.vaciar();
        arepaConQueso = new Producto(1L, 10L, "Arepa con queso", "Arepa asada rellena de queso",
                6000.0, "", true);
    }

    @Test
    public void agregarProducto_incrementaContadorDeItems() {
        carrito.agregarProducto(arepaConQueso, 2);
        assertEquals(2, carrito.contarItems());
    }

    @Test
    public void agregarMismoProductoDosVeces_sumaCantidadEnLugarDeDuplicar() {
        carrito.agregarProducto(arepaConQueso, 1);
        carrito.agregarProducto(arepaConQueso, 3);

        assertEquals(1, carrito.obtenerItems().size());
        assertEquals(4, carrito.obtenerItems().get(0).getCantidad());
    }

    @Test
    public void calcularTotal_multiplicaPrecioPorCantidad() {
        carrito.agregarProducto(arepaConQueso, 3);
        assertEquals(18000.0, carrito.calcularTotal(), 0.01);
    }

    @Test
    public void quitarProducto_loEliminaDelCarrito() {
        carrito.agregarProducto(arepaConQueso, 1);
        carrito.quitarProducto(arepaConQueso.getId());
        assertTrue(carrito.obtenerItems().isEmpty());
    }

    @Test
    public void vaciar_dejaElCarritoSinItemsYSinRestauranteAsociado() {
        carrito.setIdRestauranteActual(5L);
        carrito.agregarProducto(arepaConQueso, 1);

        carrito.vaciar();

        assertTrue(carrito.obtenerItems().isEmpty());
        assertEquals(-1L, carrito.getIdRestauranteActual());
    }
}
