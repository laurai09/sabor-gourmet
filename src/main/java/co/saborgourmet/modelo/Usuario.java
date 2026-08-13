package co.saborgourmet.modelo;

import java.io.Serializable;

/**
 * Entidad de dominio que representa a un usuario del sistema Sabor Gourmet.
 * Un usuario puede tener el rol CLIENTE o ADMIN (dueño/administrador del emprendimiento).
 *
 * Capa: Modelo (Dominio)
 *
 * @author Sabor Gourmet Dev Team
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private String correo;
    /** Hash de la contraseña (nunca se almacena ni se maneja en texto plano). */
    private String passwordHash;
    private String rol; // CLIENTE | ADMIN
    private boolean activo;

    public Usuario() {
    }

    public Usuario(int id, String nombre, String correo, String passwordHash, String rol, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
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

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean esAdministrador() {
        return "ADMIN".equalsIgnoreCase(this.rol);
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre='" + nombre + "', correo='" + correo + "', rol='" + rol + "'}";
    }
}
