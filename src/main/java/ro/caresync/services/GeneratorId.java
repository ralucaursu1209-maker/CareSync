package ro.caresync.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class GeneratorId {

    private final AtomicLong secventa = new AtomicLong(0);

    private final JdbcTemplate jdbcTemplate;

    public GeneratorId() {
        this.jdbcTemplate = null;
    }

    @Autowired
    public GeneratorId(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

        jdbcTemplate.execute("""
                CREATE SEQUENCE IF NOT EXISTS public.seq_caresync_id
                START WITH 1
                INCREMENT BY 1
                """);
    }

    public Long urmatorulId() {

        if (jdbcTemplate == null) {
            return secventa.incrementAndGet();
        }

        return jdbcTemplate.queryForObject(
                "SELECT nextval('public.seq_caresync_id')",
                Long.class
        );
    }
}