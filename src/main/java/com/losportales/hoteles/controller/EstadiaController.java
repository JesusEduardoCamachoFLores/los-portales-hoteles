package com.losportales.hoteles.controller;

import com.losportales.hoteles.dto.CheckOutRequest;
import com.losportales.hoteles.model.ComprobantePago;
import com.losportales.hoteles.model.Estadia;
import com.losportales.hoteles.service.EstadiaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadias")
public class EstadiaController {

    private final EstadiaService estadiaService;

    public EstadiaController(EstadiaService estadiaService) {
        this.estadiaService = estadiaService;
    }

    @PostMapping("/checkin/{idReserva}")
    public ResponseEntity<Estadia> checkIn(@PathVariable int idReserva) {
        return ResponseEntity.status(HttpStatus.CREATED).body(estadiaService.registrarCheckIn(idReserva));
    }

    @PostMapping("/{idEstadia}/checkout")
    public ComprobantePago checkOut(@PathVariable int idEstadia, @Valid @RequestBody CheckOutRequest req) {
        return estadiaService.registrarCheckOut(idEstadia, req);
    }
}
