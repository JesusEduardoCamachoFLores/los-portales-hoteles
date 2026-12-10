package com.losportales.hoteles.exception;

import org.springframework.http.HttpStatus;

public class NegocioException extends RuntimeException {
    private final HttpStatus estado;

    public NegocioException(String mensaje) { this(mensaje, HttpStatus.CONFLICT); }

    public NegocioException(String mensaje, HttpStatus estado) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() { return estado; }
}
