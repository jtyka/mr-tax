package de.jtyka.mrtax.konfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class GeldbetragModulTest {

    record Posten(BigDecimal betrag) {}

    private final JsonMapper json = JsonMapper.builder().addModule(new GeldbetragModul()).build();

    @Test
    void schreibtBetraegeAlsStringMitAllenStellen() {
        assertThat(json.writeValueAsString(new Posten(new BigDecimal("1000.50")))).isEqualTo("{\"betrag\":\"1000.50\"}");
    }

    @Test
    void liestBetraegeOhneVerlust() {
        assertThat(json.readValue("{\"betrag\":\"-0.10\"}", Posten.class).betrag()).isEqualTo(new BigDecimal("-0.10"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1000.50", "1000", "\"1e3\"", "\"1.234\"", "\"1000,50\"", "\"\"", "true"})
    void lehntAllesAndereAb(String wert) {
        assertThatThrownBy(() -> json.readValue("{\"betrag\":" + wert + "}", Posten.class)).isInstanceOf(JacksonException.class);
    }
}
