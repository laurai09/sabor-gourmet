package com.saborgourmet.movil.modelo;

/**
 * Entidad de dominio que representa un usuario/cliente de la plataforma
 * Sabor Gourmet. Se usa tanto para el login como para asociar los pedidos
 * realizados a la persona que los genera.
 */
public class Usuario {

    private long id;
    private String nombre;
    private String correo;
    private String telefono;
    // El token se recibe del backend luego de un login exitoso y se usa
    // para autenticar las siguientes peticiones a la API REST.
    private String token;

    public Usuario() {
        // Constructor vacio requerido por Gson al deserializar la respuesta JSON.
    }

    public Usuario(long id, String nombre, String correo, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
