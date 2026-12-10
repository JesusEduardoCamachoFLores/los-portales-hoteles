package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.Reserva;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ReservaDAO {
    private static final RowMapper<Reserva> MAPPER = (rs, i) -> new Reserva(
            rs.getInt("idReserva"), rs.getInt("idHuesped"), rs.getInt("idHabitacion"),
            rs.getDate("fechaReserva").toLocalDate(), rs.getDate("fechaEntrada").toLocalDate(),
            rs.getDate("fechaSalida").toLocalDate(), rs.getString("estado"), rs.getBigDecimal("montoTotal"));

    private final JdbcTemplate jdbc;

    public ReservaDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int insertar(Reserva r) {
        String sql = "INSERT INTO Reserva (idHuesped, idHabitacion, fechaReserva, fechaEntrada, fechaSalida, estado, montoTotal) "
                   + "VALUES (?,?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, r.idHuesped());
            ps.setInt(2, r.idHabitacion());
            ps.setDate(3, Date.valueOf(r.fechaReserva()));
            ps.setDate(4, Date.valueOf(r.fechaEntrada()));
            ps.setDate(5, Date.valueOf(r.fechaSalida()));
            ps.setString(6, r.estado());
            ps.setBigDecimal(7, r.montoTotal());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public Optional<Reserva> buscarPorId(int id) {
        return jdbc.query("SELECT * FROM Reserva WHERE idReserva = ?", MAPPER, id).stream().findFirst();
    }

    public void actualizarEstado(int idReserva, String estado) {
        jdbc.update("UPDATE Reserva SET estado = ? WHERE idReserva = ?", estado, idReserva);
    }

    public void actualizarMontoTotal(int idReserva, BigDecimal monto) {
        jdbc.update("UPDATE Reserva SET montoTotal = ? WHERE idReserva = ?", monto, idReserva);
    }

    public void cancelar(int idReserva) {
        actualizarEstado(idReserva, "Cancelada");
    }
}
