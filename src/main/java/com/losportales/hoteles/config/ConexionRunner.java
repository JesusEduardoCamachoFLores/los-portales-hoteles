package com.losportales.hoteles.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Verifica la conexión a MySQL al iniciar la aplicación (equivalente a testConexion). */
@Component
public class ConexionRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ConexionRunner.class);
    private final JdbcTemplate jdbc;

    public ConexionRunner(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        try {
            String bd = jdbc.queryForObject("SELECT DATABASE()", String.class);
            Integer sedes = jdbc.queryForObject("SELECT COUNT(*) FROM Sede", Integer.class);
            log.info("Conexión exitosa a: {} (sedes registradas: {})", bd, sedes);
        } catch (Exception e) {
            log.error("Error de conexión: {}", e.getMessage());
        }
    }
}
