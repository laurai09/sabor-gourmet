package com.saborgourmet.movil.red;

import com.saborgourmet.movil.modelo.Pedido;
import com.saborgourmet.movil.modelo.Producto;
import com.saborgourmet.movil.modelo.Restaurante;
import com.saborgourmet.movil.modelo.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * Contrato de la API REST que expone el backend de Sabor Gourmet.
 * Cada metodo mapea un endpoint real del servidor (ver seccion
 * "Configuracion de servidor y acceso a datos" del documento tecnico).
 *
 * Retrofit genera automaticamente la implementacion de esta interfaz
 * en tiempo de ejecucion (patron Proxy).
 */
public interface ApiService {

    /** Autenticacion del cliente. Devuelve el usuario junto con su token. */
    @POST("auth/login")
    Call<Usuario> login(@Body CredencialesLogin credenciales);

    /** Lista de restaurantes activos, para la pantalla principal. */
    @GET("restaurantes")
    Call<List<Restaurante>> obtenerRestaurantes();

    /** Menu (productos) de un restaurante especifico. */
    @GET("restaurantes/{idRestaurante}/productos")
    Call<List<Producto>> obtenerMenu(@Path("idRestaurante") long idRestaurante);

    /** Envia un pedido nuevo al backend para su procesamiento. */
    @POST("pedidos")
    Call<Pedido> crearPedido(@Header("Authorization") String token, @Body Pedido pedido);

    /** Consulta el estado actual de un pedido (para seguimiento). */
    @GET("pedidos/{idPedido}")
    Call<Pedido> consultarPedido(@Header("Authorization") String token, @Path("idPedido") long idPedido);
}
