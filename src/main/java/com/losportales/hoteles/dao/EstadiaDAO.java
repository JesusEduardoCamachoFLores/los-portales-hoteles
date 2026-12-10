package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.Estadia;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class EstadiaDAO {
    private static final RowMapper<Estadia> MAPPER = (rs, i) -> {
        Timestamp in = rs.getTimestamp("fechaHoraCheckIn");
        Timestamp out = rs.getTimestamp("fechaHoraCheckOut");
        return new Estadia(rs.getInt("idEstadia"), rs.getInt("idReserva"),
                in == null ? null : in.toLocalDateTime(),
                out == null ? null : out.toLocalDateTime(),
                rs.getString("observaciones"));
    };

    private final JdbcTemplate jdbc;

    public EstadiaDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Crea la estadía asociada a la reserva con la fecha y hora del check-in. */
    public int registrarCheckIn(int idReserva, LocalDateTime fechaHora) {
        String sql = "INSERT INTO Estadia (idReserva, fechaHoraCheckIn) VALUES (?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idReserva);
            ps.setTimestamp(2, Timestamp.valueOf(fechaHora));
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public void registrarCheckOut(int idEstadia, LocalDateTime fechaHora, String observaciones) {
        jdbc.update("UPDATE Estadia SET fechaHoraCheckOut = ?, observaciones = ? WHERE idEstadia = ?",
                Timestamp.valueOf(fechaHora), observaciones, idEstadia);
    }

    public Optional<Estadia> buscarPorId(int id) {
        return jdbc.query("SELECT * FROM Estadia WHERE idEstadia = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<Estadia> buscarPorReserva(int idReserva) {
        return jdbc.query("SELECT * FROM Estadia WHERE idReserva = ?", MAPPER, idReserva).stream().findFirst();
    }
}
