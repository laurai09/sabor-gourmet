package co.saborgourmet.modelo;

import java.io.Serializable;

/**
 * Entidad de dominio que representa un emprendimiento gastronómico
 * (restaurante, cafetería, venta de comida casera, etc.) registrado en la plataforma.
 *
 * Capa: Modelo (Dominio)
 */
public class Restaurante implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private String categoria;      // ej: Restaurante, Comida rápida, Venta casera, Cafetería
    private String direccion;
    private String telefono;
    private int idPropietario;     // FK -> Usuario.id (rol ADMIN)
    private boolean activo;

    public Restaurante() {
    }

    public Restaurante(int id, String nombre, String categoria, String direccion,
                        String telefono, int idPropietario, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.direccion = direccion;
        this.telefono = telefono;
        this.idPropietario = idPropietario;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getIdPropietario() {
        return idPropietario;
    }

    public void setIdPropietario(int idPropietario) {
        this.idPropietario = idPropietario;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
