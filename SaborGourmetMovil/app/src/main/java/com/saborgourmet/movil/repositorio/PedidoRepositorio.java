package com.saborgourmet.movil.repositorio;

import com.saborgourmet.movil.modelo.Pedido;
import com.saborgourmet.movil.red.ApiClient;
import com.saborgourmet.movil.red.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositorio encargado de la creacion y consulta de pedidos contra el
 * backend real de Sabor Gourmet.
 */
public class PedidoRepositorio {

    private final ApiService api;

    public PedidoRepositorio() {
        this.api = ApiClient.obtenerInstancia().getServicio();
    }

    public void crearPedido(String token, Pedido pedido, CallbackRepositorio<Pedido> callback) {
        pedido.recalcularTotal();
        api.crearPedido(token, pedido).enqueue(new Callback<Pedido>() {
            @Override
            public void onResponse(Call<Pedido> call, Response<Pedido> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    callback.alExito(respuesta.body());
                } else {
                    callback.alError("No se pudo registrar el pedido (codigo " + respuesta.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Pedido> call, Throwable t) {
                callback.alError("Error de conexion: " + t.getMessage());
            }
        });
    }

    public void consultarPedido(String token, long idPedido, CallbackRepositorio<Pedido> callback) {
        api.consultarPedido(token, idPedido).enqueue(new Callback<Pedido>() {
            @Override
            public void onResponse(Call<Pedido> call, Response<Pedido> respuesta) {
                if (respuesta.isSuccessful() && respuesta.body() != null) {
                    callback.alExito(respuesta.body());
                } else {
                    callback.alError("No se pudo consultar el pedido (codigo " + respuesta.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Pedido> call, Throwable t) {
                callback.alError("Error de conexion: " + t.getMessage());
            }
        });
    }
}
