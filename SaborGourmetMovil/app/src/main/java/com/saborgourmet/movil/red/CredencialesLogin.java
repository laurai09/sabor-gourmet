package com.saborgourmet.movil.red;

/**
 * DTO (Data Transfer Object) que se envia al backend en el cuerpo del
 * POST /auth/login. Se mantiene separado de la entidad Usuario porque
 * el login solo necesita correo y contrasena, no todos los campos del
 * usuario.
 */
public class CredencialesLogin {

    private String correo;
    private String contrasena;

    public CredencialesLogin(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }

    public String getCorreo() { return correo; }
    public String getContrasena() { return contrasena; }
}
