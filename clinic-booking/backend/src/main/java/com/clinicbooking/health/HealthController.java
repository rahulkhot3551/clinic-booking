package com.clinicbooking.health;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tiny endpoint the Angular home page calls to prove the API and database are up. */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final JdbcTemplate jdbc;

    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Map<String, Object> health() {
        OffsetDateTime dbTime = jdbc.queryForObject("select now()", OffsetDateTime.class);
        Integer schemaVersion = jdbc.queryForObject(
            "select max(installed_rank) from flyway_schema_history where success", Integer.class);
        return Map.of("status", "UP", "databaseTime", dbTime.toString(), "migrationsApplied", schemaVersion);
    }
}
