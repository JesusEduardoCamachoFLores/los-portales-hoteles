package com.losportales.hoteles.controller;

import com.losportales.hoteles.dao.HabitacionDAO;
import com.losportales.hoteles.dao.SedeDAO;
import com.losportales.hoteles.model.Habitacion;
import com.losportales.hoteles.model.Sede;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consultas de solo lectura (disponibilidad y sedes). */
@RestController
@RequestMapping("/api")
public class HabitacionController {

    private final HabitacionDAO habitacionDAO;
    private final SedeDAO sedeDAO;

    public HabitacionController(HabitacionDAO habitacionDAO, SedeDAO sedeDAO) {
        this.habitacionDAO = habitacionDAO;
        this.sedeDAO = sedeDAO;
    }

    @GetMapping("/sedes")
    public List<Sede> sedes() {
        return sedeDAO.listar();
    }

    @GetMapping("/habitaciones/disponibles")
    public List<Habitacion> disponibles(
            @RequestParam(required = false) Integer idSede,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida) {
        return habitacionDAO.listarDisponibles(idSede, entrada, salida);
    }
}
