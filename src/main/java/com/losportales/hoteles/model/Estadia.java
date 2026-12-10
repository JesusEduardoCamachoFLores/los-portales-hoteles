package com.losportales.hoteles.model;

import java.time.LocalDateTime;

public record Estadia(Integer idEstadia, Integer idReserva, LocalDateTime fechaHoraCheckIn,
                      LocalDateTime fechaHoraCheckOut, String observaciones) { }
