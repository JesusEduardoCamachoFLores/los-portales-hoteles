package com.losportales.hoteles.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ComprobantePago(Integer idComprobante, Integer idEstadia, LocalDate fechaEmision,
                              BigDecimal monto, String metodoPago, String tipoComprobante) { }
