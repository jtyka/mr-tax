package de.jtyka.mrtax.status;

import jakarta.validation.constraints.NotNull;
import java.security.Principal;
import org.springframework.boot.info.BuildProperties;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StatusController {

    private final BuildProperties build;
    private final JdbcClient datenbank;

    StatusController(BuildProperties build, JdbcClient datenbank) {
        this.build = build;
        this.datenbank = datenbank;
    }

    @GetMapping("/api/status")
    Status status(Principal wer) {
        String schema = datenbank
                .sql("select version from flyway_schema_history where success order by installed_rank desc limit 1")
                .query(String.class)
                .single();
        return new Status(wer.getName(), build.getVersion(), schema);
    }

    record Status(@NotNull String benutzer, @NotNull String version, @NotNull String datenbankSchema) {}
}
