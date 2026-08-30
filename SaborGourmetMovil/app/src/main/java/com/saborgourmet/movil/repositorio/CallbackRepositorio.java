package com.saborgourmet.movil.repositorio;

/**
 * Callback generico usado por los repositorios para devolver el resultado
 * de una operacion asincrona (llamada de red) hacia la capa de UI, sin
 * exponer detalles de Retrofit en las Activities.
 */
public interface CallbackRepositorio<T> {
    void alExito(T resultado);
    void alError(String mensajeError);
}
