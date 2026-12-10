package com.losportales.hoteles.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Reserva(Integer idReserva, Integer idHuesped, Integer idHabitacion,
                      LocalDate fechaReserva, LocalDate fechaEntrada, LocalDate fechaSalida,
                      String estado, BigDecimal montoTotal) { }
