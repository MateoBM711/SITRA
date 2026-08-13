package com.sitra.sitra.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClienteSchemaMigration {

    private final JdbcTemplate jdbcTemplate;

    public ClienteSchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void migrarUnicidadDeCuit() {
        List<String> restriccionesAnteriores = jdbcTemplate.queryForList("""
                SELECT tc.CONSTRAINT_NAME
                FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
                JOIN INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE ccu
                  ON tc.CONSTRAINT_NAME = ccu.CONSTRAINT_NAME
                 AND tc.TABLE_NAME = ccu.TABLE_NAME
                WHERE tc.TABLE_NAME = 'CLIENTES'
                  AND tc.CONSTRAINT_TYPE = 'UNIQUE'
                GROUP BY tc.CONSTRAINT_NAME
                HAVING COUNT(*) = 1 AND MIN(ccu.COLUMN_NAME) = 'CUIT'
                """, String.class);

        restriccionesAnteriores.forEach(nombre ->
                jdbcTemplate.execute("ALTER TABLE CLIENTES DROP CONSTRAINT " + nombre));

        jdbcTemplate.execute("""
                ALTER TABLE CLIENTES
                ADD CONSTRAINT IF NOT EXISTS uk_clientes_usuario_cuit UNIQUE (usuario_id, cuit)
                """);
    }
}
