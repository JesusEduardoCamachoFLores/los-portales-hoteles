package com.losportales.hoteles.controller;

import com.losportales.hoteles.dto.ReservaRequest;
import com.losportales.hoteles.dto.ReservaResponse;
import com.losportales.hoteles.model.Reserva;
import com.losportales.hoteles.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> registrar(@Valid @RequestBody ReservaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.registrarReserva(req));
    }

    @GetMapping("/{id}")
    public Reserva obtener(@PathVariable int id) {
        return reservaService.obtener(id);
    }

    @PutMapping("/{id}/confirmar")
    public Reserva confirmar(@PathVariable int id) {
        return reservaService.confirmarReserva(id);
    }

    @PutMapping("/{id}/cancelar")
    public Reserva cancelar(@PathVariable int id) {
        return reservaService.cancelarReserva(id);
    }
}
