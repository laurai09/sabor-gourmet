package com.saborgourmet.movil.repositorio;

import com.saborgourmet.movil.modelo.Usuario;
import com.saborgourmet.movil.red.ApiClient;
import com.saborgourmet.movil.red.ApiService;
import com.saborgourmet.movil.red.CredencialesLogin;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Repositorio de autenticacion: envuelve el endpoint de login. */
public class SesionRepositorio {

    private final ApiService api;

    public SesionRepositorio() {
        this.api = ApiClient.obtenerInstancia().getServicio();
    }

    public void iniciarSesion(String correo, String contrasena, CallbackRepositorio<Usuario> callback) {
        CredencialesLogin credenciales = new CredencialesLogin(correo, contrasena);
        api.login(credenciales).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    callback.alExito(respuesta.body());
                } else if (respuesta.code() == 401) {
                    callback.alError("Correo o contrasena incorrectos");
                } else {
                    callback.alError("No fue posible iniciar sesion (codigo " + respuesta.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                callback.alError("Error de conexion: " + t.getMessage());
            }
        });
    }
}
