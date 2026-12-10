package com.losportales.hoteles.dao;

import com.losportales.hoteles.model.ComprobantePago;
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
public class ComprobanteDAO {
    private static final RowMapper<ComprobantePago> MAPPER = (rs, i) -> new ComprobantePago(
            rs.getInt("idComprobante"), rs.getInt("idEstadia"), rs.getDate("fechaEmision").toLocalDate(),
            rs.getBigDecimal("monto"), rs.getString("metodoPago"), rs.getString("tipoComprobante"));

    private final JdbcTemplate jdbc;

    public ComprobanteDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int insertar(ComprobantePago c) {
        String sql = "INSERT INTO ComprobantePago (idEstadia, fechaEmision, monto, metodoPago, tipoComprobante) VALUES (?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, c.idEstadia());
            ps.setDate(2, Date.valueOf(c.fechaEmision()));
            ps.setBigDecimal(3, c.monto());
            ps.setString(4, c.metodoPago());
            ps.setString(5, c.tipoComprobante());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public Optional<ComprobantePago> buscarPorEstadia(int idEstadia) {
        return jdbc.query("SELECT * FROM ComprobantePago WHERE idEstadia = ?", MAPPER, idEstadia)
                .stream().findFirst();
    }
}
