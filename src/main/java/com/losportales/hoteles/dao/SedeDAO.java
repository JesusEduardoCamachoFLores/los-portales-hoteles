package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.Sede;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class SedeDAO {
    private static final RowMapper<Sede> MAPPER = (rs, i) -> new Sede(
            rs.getInt("idSede"), rs.getString("nombre"), rs.getString("direccion"), rs.getString("ciudad"));

    private final JdbcTemplate jdbc;

    public SedeDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Sede> listar() {
        return jdbc.query("SELECT * FROM Sede ORDER BY nombre", MAPPER);
    }
}
