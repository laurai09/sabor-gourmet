package com.saborgourmet.movil.modelo;

/**
 * Representa un emprendimiento/restaurante afiliado a la plataforma
 * Sabor Gourmet. Corresponde a la clase "Restaurante" del diagrama de
 * clases del proyecto (capa Modelo).
 */
public class Restaurante {

    private long id;
    private String nombre;
    private String categoria;      // Ej: comida rapida, tipica, postres...
    private String direccion;
    private String urlImagen;
    private double calificacion;
    private boolean abierto;

    public Restaurante() { }

    public Restaurante(long id, String nombre, String categoria, String direccion,
                        String urlImagen, double calificacion, boolean abierto) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.direccion = direccion;
        this.urlImagen = urlImagen;
        this.calificacion = calificacion;
        this.abierto = abierto;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public double getCalificacion() { return calificacion; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }

    public boolean isAbierto() { return abierto; }
    public void setAbierto(boolean abierto) { this.abierto = abierto; }
}
