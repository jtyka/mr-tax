package de.jtyka.mrtax.konfiguration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Der einzige Benutzer der Anwendung. Beide Werte kommen aus Umgebungsvariablen. */
@Validated
@ConfigurationProperties("mrtax.anmeldung")
public record Anmeldung(
        @NotBlank String benutzer,
        @NotBlank @Pattern(regexp = "\\$2[aby]\\$.+", message = "muss ein BCrypt-Hash sein") String passwortHash) {}
