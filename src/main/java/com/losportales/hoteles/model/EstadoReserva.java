package com.losportales.hoteles.model;

/** Estados definidos en el diagrama de tiempo (3.8.3). */
public final class EstadoReserva {
    public static final String PENDIENTE = "Pendiente";
    public static final String CONFIRMADA = "Confirmada";
    public static final String FINALIZADA = "Finalizada";
    public static final String CANCELADA = "Cancelada";
    private EstadoReserva() { }
}
