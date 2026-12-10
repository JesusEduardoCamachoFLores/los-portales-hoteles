package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.Huesped;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class HuespedDAO {
    private static final RowMapper<Huesped> MAPPER = (rs, i) -> new Huesped(
            rs.getInt("idHuesped"), rs.getString("nombres"), rs.getString("apellidos"),
            rs.getString("documento"), rs.getString("telefono"), rs.getString("correo"));

    private final JdbcTemplate jdbc;

    public HuespedDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<Huesped> buscarPorDocumento(String documento) {
        return jdbc.query("SELECT * FROM Huesped WHERE documento = ?", MAPPER, documento)
                .stream().findFirst();
    }

    public int insertar(Huesped h) {
        String sql = "INSERT INTO Huesped (nombres, apellidos, documento, telefono, correo) VALUES (?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, h.nombres());
            ps.setString(2, h.apellidos());
            ps.setString(3, h.documento());
            ps.setString(4, h.telefono());
            ps.setString(5, h.correo());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public void actualizar(Huesped h) {
        jdbc.update("UPDATE Huesped SET nombres=?, apellidos=?, telefono=?, correo=? WHERE idHuesped=?",
                h.nombres(), h.apellidos(), h.telefono(), h.correo(), h.idHuesped());
    }
}
