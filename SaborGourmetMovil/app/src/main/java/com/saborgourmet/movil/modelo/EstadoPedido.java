package com.saborgourmet.movil.modelo;

/**
 * Enumeracion con los posibles estados de un pedido durante su ciclo de
 * vida, replicando las transiciones de estado ya definidas en el backend.
 */
public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    EN_PREPARACION,
    EN_CAMINO,
    ENTREGADO,
    CANCELADO
}
