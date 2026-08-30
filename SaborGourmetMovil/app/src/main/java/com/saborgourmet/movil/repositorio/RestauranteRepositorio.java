package com.saborgourmet.movil.repositorio;

import com.saborgourmet.movil.modelo.Producto;
import com.saborgourmet.movil.modelo.Restaurante;
import com.saborgourmet.movil.red.ApiClient;
import com.saborgourmet.movil.red.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositorio (patron Repository): intermedia entre la capa de
 * presentacion (Activities/Fragments) y la fuente de datos remota
 * (ApiService). Las Activities nunca llaman a Retrofit directamente,
 * siempre pasan por un repositorio.
 */
public class RestauranteRepositorio {

    private final ApiService api;

    public RestauranteRepositorio() {
        this.api = ApiClient.obtenerInstancia().getServicio();
    }

    public void listarRestaurantes(CallbackRepositorio<List<Restaurante>> callback) {
        api.obtenerRestaurantes().enqueue(new Callback<List<Restaurante>>() {
            @Override
            public void onResponse(Call<List<Restaurante>> call, Response<List<Restaurante>> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    callback.alExito(respuesta.body());
                } else {
                    callback.alError("No se pudieron cargar los restaurantes (codigo " + respuesta.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Restaurante>> call, Throwable t) {
                callback.alError("Error de conexion: " + t.getMessage());
            }
        });
    }

    public void obtenerMenu(long idRestaurante, CallbackRepositorio<List<Producto>> callback) {
        api.obtenerMenu(idRestaurante).enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    callback.alExito(respuesta.body());
                } else {
                    callback.alError("No se pudo cargar el menu (codigo " + respuesta.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                callback.alError("Error de conexion: " + t.getMessage());
            }
        });
    }
}
