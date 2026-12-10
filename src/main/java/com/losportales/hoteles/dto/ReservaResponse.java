package com.losportales.hoteles.dto;

import java.math.BigDecimal;

public record ReservaResponse(Integer codigoReserva, String estado, BigDecimal montoTotal, String mensaje) { }
