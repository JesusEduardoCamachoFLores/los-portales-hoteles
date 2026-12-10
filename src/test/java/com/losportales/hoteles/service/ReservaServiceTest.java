package com.losportales.hoteles.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.losportales.hoteles.dao.HabitacionDAO;
import com.losportales.hoteles.dao.HuespedDAO;
import com.losportales.hoteles.dao.ReservaDAO;
import com.losportales.hoteles.dto.ReservaRequest;
import com.losportales.hoteles.dto.ReservaResponse;
import com.losportales.hoteles.exception.NegocioException;
import com.losportales.hoteles.model.Habitacion;
import com.losportales.hoteles.model.Huesped;
import com.losportales.hoteles.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservaServiceTest {

    private HabitacionDAO habitacionDAO;
    private HuespedDAO huespedDAO;
    private ReservaDAO reservaDAO;
    private ReservaService service;

    private final LocalDate entrada = LocalDate.now().plusDays(1);
    private final LocalDate salida = LocalDate.now().plusDays(4);

    @BeforeEach
    void preparar() {
        habitacionDAO = mock(HabitacionDAO.class);
        huespedDAO = mock(HuespedDAO.class);
        reservaDAO = mock(ReservaDAO.class);
        service = new ReservaService(habitacionDAO, huespedDAO, reservaDAO);
        when(habitacionDAO.obtenerPorIdBloqueando(1)).thenReturn(Optional.of(
                new Habitacion(1, 1, "101", "Simple", new BigDecimal("120.00"), "Disponible")));
    }

    private ReservaRequest request(LocalDate in, LocalDate out) {
        return new ReservaRequest("12345678", "Ana", "Pérez", "999111222", "ana@mail.com", 1, in, out);
    }

    @Test
    void registraReservaYCalculaMontoPorNoches() {
        when(habitacionDAO.estaDisponible(1, entrada, salida)).thenReturn(true);
        when(huespedDAO.buscarPorDocumento("12345678")).thenReturn(Optional.empty());
        when(huespedDAO.insertar(any(Huesped.class))).thenReturn(7);
        when(reservaDAO.insertar(any(Reserva.class))).thenReturn(10);

        ReservaResponse r = service.registrarReserva(request(entrada, salida));

        assertEquals(10, r.codigoReserva());
        assertEquals(new BigDecimal("360.00"), r.montoTotal()); // 3 noches x 120
        verify(habitacionDAO).actualizarEstado(1, "Reservada");
    }

    @Test
    void rechazaCuandoNoHayDisponibilidad() {
        when(habitacionDAO.estaDisponible(1, entrada, salida)).thenReturn(false);

        assertThrows(NegocioException.class, () -> service.registrarReserva(request(entrada, salida)));
        verify(reservaDAO, never()).insertar(any());
    }

    @Test
    void rechazaFechaSalidaNoPosterior() {
        assertThrows(NegocioException.class, () -> service.registrarReserva(request(salida, entrada)));
        verify(habitacionDAO, never()).estaDisponible(anyInt(), any(), any());
    }
}
