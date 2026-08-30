package com.saborgourmet.movil.modelo;

/**
 * Un item dentro de un pedido: un producto puntual con la cantidad
 * seleccionada por el cliente. Corresponde a "DetallePedido" en el
 * diagrama de clases (composicion de Pedido).
 */
public class DetallePedido {

    private long idProducto;
    private String nombreProducto;
    private double precioUnitario;
    private int cantidad;

    public DetallePedido() { }

    public DetallePedido(long idProducto, String nombreProducto, double precioUnitario, int cantidad) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public long getIdProducto() { return idProducto; }
    public void setIdProducto(long idProducto) { this.idProducto = idProducto; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    /** Regla de negocio: subtotal de esta linea del pedido. */
    public double getSubtotal() {
        return precioUnitario * cantidad;
    }
}
