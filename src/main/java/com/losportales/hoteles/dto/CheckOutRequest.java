package com.losportales.hoteles.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckOutRequest(@NotBlank String metodoPago, @NotBlank String tipoComprobante, String observaciones) { }
