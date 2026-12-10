package com.losportales.hoteles.service;

import com.losportales.hoteles.dao.HabitacionDAO;
import com.losportales.hoteles.dao.HuespedDAO;
import com.losportales.hoteles.dao.ReservaDAO;
import com.losportales.hoteles.dto.ReservaRequest;
import com.losportales.hoteles.dto.ReservaResponse;
import com.losportales.hoteles.exception.NegocioException;
import com.losportales.hoteles.model.EstadoHabitacion;
import com.losportales.hoteles.model.EstadoReserva;
import com.losportales.hoteles.model.Habitacion;
import com.losportales.hoteles.model.Huesped;
import com.losportales.hoteles.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Capa de lógica de negocio del CU01 - Registrar reserva del cliente. */
@Service
public class ReservaService {

    private final HabitacionDAO habitacionDAO;
    private final HuespedDAO huespedDAO;
    private final ReservaDAO reservaDAO;

    public ReservaService(HabitacionDAO habitacionDAO, HuespedDAO huespedDAO, ReservaDAO reservaDAO) {
        this.habitacionDAO = habitacionDAO;
        this.huespedDAO = huespedDAO;
        this.reservaDAO = reservaDAO;
    }

    @Transactional
    public ReservaResponse registrarReserva(ReservaRequest req) {
        if (!req.fechaSalida().isAfter(req.fechaEntrada())) {
            throw new NegocioException("La fecha de salida debe ser posterior a la de entrada.", HttpStatus.BAD_REQUEST);
        }
        if (req.fechaEntrada().isBefore(LocalDate.now())) {
            throw new NegocioException("La fecha de entrada no puede ser anterior a hoy.", HttpStatus.BAD_REQUEST);
        }

        // Bloquea la habitación para que dos recepcionistas no la reserven a la vez
        Habitacion hab = habitacionDAO.obtenerPorIdBloqueando(req.idHabitacion())
                .orElseThrow(() -> new NegocioException("La habitación no existe.", HttpStatus.NOT_FOUND));

        // Mensaje 3 del diagrama de comunicación: verificarDisponibilidad(fechas)
        if (!habitacionDAO.estaDisponible(hab.idHabitacion(), req.fechaEntrada(), req.fechaSalida())) {
            throw new NegocioException("No hay disponibilidad para las fechas solicitadas.");
        }

        // Mensaje 4: buscarORegistrarHuesped(datos)
        int idHuesped = huespedDAO.buscarPorDocumento(req.documento())
                .map(h -> {
                    huespedDAO.actualizar(new Huesped(h.idHuesped(), req.nombres(), req.apellidos(),
                            h.documento(), req.telefono(), req.correo()));
                    return h.idHuesped();
                })
                .orElseGet(() -> huespedDAO.insertar(new Huesped(null, req.nombres(), req.apellidos(),
                        req.documento(), req.telefono(), req.correo())));

        long noches = ChronoUnit.DAYS.between(req.fechaEntrada(), req.fechaSalida());
        BigDecimal monto = hab.precioNoche().multiply(BigDecimal.valueOf(noches));

        // Mensaje 5: crearReserva(datos)
        int idReserva = reservaDAO.insertar(new Reserva(null, idHuesped, hab.idHabitacion(), LocalDate.now(),
                req.fechaEntrada(), req.fechaSalida(), EstadoReserva.PENDIENTE, monto));
        habitacionDAO.actualizarEstado(hab.idHabitacion(), EstadoHabitacion.RESERVADA);

        // Mensaje 6: mostrarConfirmacion(codigoReserva)
        return new ReservaResponse(idReserva, EstadoReserva.PENDIENTE, monto,
                "Reserva registrada correctamente. A la espera de confirmación del huésped.");
    }

    @Transactional
    public Reserva confirmarReserva(int idReserva) {
        Reserva r = obtener(idReserva);
        if (!EstadoReserva.PENDIENTE.equals(r.estado())) {
            throw new NegocioException("Solo se puede confirmar una reserva en estado Pendiente.");
        }
        reservaDAO.actualizarEstado(idReserva, EstadoReserva.CONFIRMADA);
        return obtener(idReserva);
    }

    @Transactional
    public Reserva cancelarReserva(int idReserva) {
        Reserva r = obtener(idReserva);
        if (!EstadoReserva.PENDIENTE.equals(r.estado()) && !EstadoReserva.CONFIRMADA.equals(r.estado())) {
            throw new NegocioException("Solo se pueden cancelar reservas Pendientes o Confirmadas.");
        }
        reservaDAO.cancelar(idReserva);
        habitacionDAO.actualizarEstado(r.idHabitacion(), EstadoHabitacion.DISPONIBLE);
        return obtener(idReserva);
    }

    public Reserva obtener(int idReserva) {
        return reservaDAO.buscarPorId(idReserva)
                .orElseThrow(() -> new NegocioException("La reserva no existe.", HttpStatus.NOT_FOUND));
    }
}
