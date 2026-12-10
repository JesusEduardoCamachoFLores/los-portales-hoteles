package com.losportales.hoteles.service;

import com.losportales.hoteles.dao.ComprobanteDAO;
import com.losportales.hoteles.dao.EstadiaDAO;
import com.losportales.hoteles.dao.HabitacionDAO;
import com.losportales.hoteles.dao.ReservaDAO;
import com.losportales.hoteles.dto.CheckOutRequest;
import com.losportales.hoteles.exception.NegocioException;
import com.losportales.hoteles.model.ComprobantePago;
import com.losportales.hoteles.model.EstadoHabitacion;
import com.losportales.hoteles.model.EstadoReserva;
import com.losportales.hoteles.model.Estadia;
import com.losportales.hoteles.model.Habitacion;
import com.losportales.hoteles.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lógica de negocio de CU02 (check-in) y CU03 (check-out + comprobante de pago). */
@Service
public class EstadiaService {

    private final ReservaDAO reservaDAO;
    private final HabitacionDAO habitacionDAO;
    private final EstadiaDAO estadiaDAO;
    private final ComprobanteDAO comprobanteDAO;

    public EstadiaService(ReservaDAO reservaDAO, HabitacionDAO habitacionDAO,
                          EstadiaDAO estadiaDAO, ComprobanteDAO comprobanteDAO) {
        this.reservaDAO = reservaDAO;
        this.habitacionDAO = habitacionDAO;
        this.estadiaDAO = estadiaDAO;
        this.comprobanteDAO = comprobanteDAO;
    }

    @Transactional
    public Estadia registrarCheckIn(int idReserva) {
        Reserva r = reservaDAO.buscarPorId(idReserva)
                .orElseThrow(() -> new NegocioException("La reserva no existe.", HttpStatus.NOT_FOUND));
        if (!EstadoReserva.CONFIRMADA.equals(r.estado())) {
            throw new NegocioException("El check-in requiere una reserva Confirmada.");
        }
        // Restricción del diagrama de tiempo: {t3 >= fechaEntrada}
        if (LocalDate.now().isBefore(r.fechaEntrada())) {
            throw new NegocioException("El check-in no puede registrarse antes de la fecha de entrada reservada.");
        }
        if (estadiaDAO.buscarPorReserva(idReserva).isPresent()) {
            throw new NegocioException("La reserva ya tiene un check-in registrado.");
        }
        int idEstadia = estadiaDAO.registrarCheckIn(idReserva, LocalDateTime.now());
        habitacionDAO.actualizarEstado(r.idHabitacion(), EstadoHabitacion.OCUPADA);
        return estadiaDAO.buscarPorId(idEstadia).orElseThrow();
    }

    @Transactional
    public ComprobantePago registrarCheckOut(int idEstadia, CheckOutRequest req) {
        Estadia e = estadiaDAO.buscarPorId(idEstadia)
                .orElseThrow(() -> new NegocioException("La estadía no existe.", HttpStatus.NOT_FOUND));
        if (e.fechaHoraCheckOut() != null) {
            throw new NegocioException("La estadía ya tiene check-out registrado.");
        }
        Reserva r = reservaDAO.buscarPorId(e.idReserva()).orElseThrow();
        Habitacion h = habitacionDAO.obtenerPorId(r.idHabitacion()).orElseThrow();

        LocalDateTime salida = LocalDateTime.now();
        estadiaDAO.registrarCheckOut(idEstadia, salida, req.observaciones());

        // Consumo total: noches efectivas (mínimo 1) x precio por noche
        long noches = Math.max(1, ChronoUnit.DAYS.between(e.fechaHoraCheckIn().toLocalDate(), salida.toLocalDate()));
        BigDecimal monto = h.precioNoche().multiply(BigDecimal.valueOf(noches));
        reservaDAO.actualizarMontoTotal(r.idReserva(), monto);
        reservaDAO.actualizarEstado(r.idReserva(), EstadoReserva.FINALIZADA);
        habitacionDAO.actualizarEstado(h.idHabitacion(), EstadoHabitacion.DISPONIBLE);

        int idComprobante = comprobanteDAO.insertar(new ComprobantePago(null, idEstadia, LocalDate.now(),
                monto, req.metodoPago(), req.tipoComprobante()));
        return comprobanteDAO.buscarPorEstadia(idEstadia)
                .orElseThrow(() -> new IllegalStateException("No se generó el comprobante " + idComprobante));
    }
}
