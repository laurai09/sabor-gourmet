package com.saborgourmet.movil.modelo;

/**
 * Representa un producto del menu de un restaurante (clase "Producto"
 * del diagrama de clases, agregada por "Restaurante").
 */
public class Producto {

    private long id;
    private long idRestaurante;
    private String nombre;
    private String descripcion;
    private double precio;
    private String urlImagen;
    private boolean disponible;

    public Producto() { }

    public Producto(long id, long idRestaurante, String nombre, String descripcion,
                     double precio, String urlImagen, boolean disponible) {
        this.id = id;
        this.idRestaurante = idRestaurante;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.urlImagen = urlImagen;
        this.disponible = disponible;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdRestaurante() { return idRestaurante; }
    public void setIdRestaurante(long idRestaurante) { this.idRestaurante = idRestaurante; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
