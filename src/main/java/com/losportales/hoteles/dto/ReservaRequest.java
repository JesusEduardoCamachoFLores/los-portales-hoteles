package com.losportales.hoteles.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Datos que envía el FormularioReserva (CU01). */
public record ReservaRequest(
        @NotBlank @Size(max = 20) String documento,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @Size(max = 20) String telefono,
        @Email @Size(max = 120) String correo,
        @NotNull Integer idHabitacion,
        @NotNull LocalDate fechaEntrada,
        @NotNull LocalDate fechaSalida) { }
