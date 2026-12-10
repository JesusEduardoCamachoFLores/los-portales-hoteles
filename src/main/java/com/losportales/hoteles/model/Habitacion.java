package com.losportales.hoteles.model;

import java.math.BigDecimal;

public record Habitacion(Integer idHabitacion, Integer idSede, String numero,
                         String tipo, BigDecimal precioNoche, String estado) { }
