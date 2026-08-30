package com.saborgourmet.movil.red;

import com.saborgourmet.movil.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente unico de acceso a la API REST (patron de diseno Singleton):
 * toda la app comparte la misma instancia de Retrofit/OkHttp en lugar
 * de crear una conexion nueva por cada pantalla, lo que ahorra recursos
 * y centraliza la configuracion de red (URL base, timeouts, logging).
 */
public final class ApiClient {

    private static ApiClient instancia;
    private final ApiService servicio;

    private ApiClient() {
        HttpLoggingInterceptor interceptorLog = new HttpLoggingInterceptor();
        interceptorLog.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient clienteHttp = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(interceptorLog)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(clienteHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.servicio = retrofit.create(ApiService.class);
    }

    public static synchronized ApiClient obtenerInstancia() {
        if (instancia == null) {
            instancia = new ApiClient();
        }
        return instancia;
    }

    public ApiService getServicio() {
        return servicio;
    }
}
