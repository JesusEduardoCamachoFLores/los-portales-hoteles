package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.Habitacion;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class HabitacionDAO {
    private static final RowMapper<Habitacion> MAPPER = (rs, i) -> new Habitacion(
            rs.getInt("idHabitacion"), rs.getInt("idSede"), rs.getString("numero"),
            rs.getString("tipo"), rs.getBigDecimal("precioNoche"), rs.getString("estado"));

    /** Una habitación no está libre si existe una reserva vigente cuyas fechas se cruzan con el rango pedido. */
    private static final String CRUCE =
            "SELECT 1 FROM Reserva r WHERE r.idHabitacion = h.idHabitacion "
          + "AND r.estado NOT IN ('Cancelada','Finalizada') "
          + "AND r.fechaEntrada < ? AND r.fechaSalida > ?";

    private final JdbcTemplate jdbc;

    public HabitacionDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<Habitacion> obtenerPorId(int id) {
        return jdbc.query("SELECT * FROM Habitacion WHERE idHabitacion = ?", MAPPER, id).stream().findFirst();
    }

    /** Igual que obtenerPorId pero bloquea la fila (usar dentro de una transacción) para evitar doble reserva. */
    public Optional<Habitacion> obtenerPorIdBloqueando(int id) {
        return jdbc.query("SELECT * FROM Habitacion WHERE idHabitacion = ? FOR UPDATE", MAPPER, id)
                .stream().findFirst();
    }

    public boolean estaDisponible(int idHabitacion, LocalDate entrada, LocalDate salida) {
        Integer libres = jdbc.queryForObject(
                "SELECT COUNT(*) FROM Habitacion h WHERE h.idHabitacion = ? AND NOT EXISTS (" + CRUCE + ")",
                Integer.class, idHabitacion, salida, entrada);
        return libres != null && libres > 0;
    }

    public List<Habitacion> listarDisponibles(Integer idSede, LocalDate entrada, LocalDate salida) {
        String sql = "SELECT h.* FROM Habitacion h WHERE (? IS NULL OR h.idSede = ?) "
                   + "AND NOT EXISTS (" + CRUCE + ") ORDER BY h.idSede, h.numero";
        return jdbc.query(sql, MAPPER, idSede, idSede, salida, entrada);
    }

    public void actualizarEstado(int idHabitacion, String estado) {
        jdbc.update("UPDATE Habitacion SET estado = ? WHERE idHabitacion = ?", estado, idHabitacion);
    }
}
