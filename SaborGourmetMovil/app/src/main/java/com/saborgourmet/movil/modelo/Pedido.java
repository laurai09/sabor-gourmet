package com.saborgourmet.movil.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Agrega una lista de DetallePedido y encapsula la regla de negocio
 * recalcularTotal(), igual que en el diagrama de clases del backend web.
 * Esta clase viaja serializada como JSON al crear un pedido nuevo (POST)
 * y al consultar su estado (GET).
 */
public class Pedido {

    private long id;
    private long idRestaurante;
    private long idUsuario;
    private List<DetallePedido> detalles;
    private double total;
    private EstadoPedido estado;
    private String direccionEntrega;
    private String fechaCreacion;

    public Pedido() {
        this.detalles = new ArrayList<>();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdRestaurante() { return idRestaurante; }
    public void setIdRestaurante(long idRestaurante) { this.idRestaurante = idRestaurante; }

    public long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(long idUsuario) { this.idUsuario = idUsuario; }

    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }

    public double getTotal() { return total; }

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }

    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    /**
     * Recalcula el total del pedido sumando el subtotal de cada detalle.
     * Se invoca cada vez que se agrega, elimina o modifica un item del
     * carrito antes de enviar el pedido al backend.
     */
    public double recalcularTotal() {
        double suma = 0.0;
        for (DetallePedido detalle : detalles) {
            suma += detalle.getSubtotal();
        }
        this.total = suma;
        return this.total;
    }
}
