package com.saborgourmet.movil.util;

import com.saborgourmet.movil.modelo.DetallePedido;
import com.saborgourmet.movil.modelo.Producto;

import java.util.ArrayList;
import java.util.List;

/**
 * Mantiene en memoria el carrito de compras mientras el usuario navega
 * por el menu de un restaurante. Implementado como Singleton para que
 * la pantalla de Menu y la de Carrito compartan el mismo estado sin
 * pasar listas completas entre Activities.
 *
 * Esta clase se prueba de forma aislada con pruebas unitarias (ver
 * CarritoManagerTest) porque no depende de ningun componente de Android.
 */
public class CarritoManager {

    private static CarritoManager instancia;
    private final List<DetallePedido> items;
    private long idRestauranteActual = -1;

    private CarritoManager() {
        this.items = new ArrayList<>();
    }

    public static synchronized CarritoManager obtenerInstancia() {
        if (instancia == null) {
            instancia = new CarritoManager();
        }
        return instancia;
    }

    /**
     * Agrega un producto al carrito. Si ya existe, incrementa la cantidad
     * en lugar de duplicar la linea (regla de negocio del carrito).
     */
    public void agregarProducto(Producto producto, int cantidad) {
        for (DetallePedido item : items) {
            if (item.getIdProducto() == producto.getId()) {
                item.setCantidad(item.getCantidad() + cantidad);
                return;
            }
        }
        items.add(new DetallePedido(producto.getId(), producto.getNombre(),
                producto.getPrecio(), cantidad));
    }

    public void quitarProducto(long idProducto) {
        items.removeIf(item -> item.getIdProducto() == idProducto);
    }

    public List<DetallePedido> obtenerItems() {
        return items;
    }

    public double calcularTotal() {
        double total = 0.0;
        for (DetallePedido item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int contarItems() {
        int total = 0;
        for (DetallePedido item : items) {
            total += item.getCantidad();
        }
        return total;
    }

    public void vaciar() {
        items.clear();
        idRestauranteActual = -1;
    }

    public long getIdRestauranteActual() { return idRestauranteActual; }
    public void setIdRestauranteActual(long idRestauranteActual) { this.idRestauranteActual = idRestauranteActual; }
}
