package de.jtyka.mrtax;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Läuft gegen eine echte PostgreSQL, siehe compose.test.yaml. */
@SpringBootTest(properties = {
    "mrtax.anmeldung.benutzer=test",
    // Passwort: geheim
    "mrtax.anmeldung.passwort-hash=$2b$04$D2wD6S4aHUTmWQAgM78dxeyjwt4.FVT9qEqD9zbm3mB5suoTzUA6W"
})
@AutoConfigureMockMvc
class AnwendungTest {

    private static final Path OPENAPI = Path.of("../frontend/openapi.json");

    @Autowired
    MockMvc mvc;

    @Test
    void ohneAnmeldungGibtEsKeineDaten() throws Exception {
        mvc.perform(get("/api/status")).andExpect(status().isUnauthorized());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/gibt-es-nicht")).andExpect(status().isUnauthorized());
    }

    @Test
    void anmeldenStatusLesenAbmelden() throws Exception {
        var sitzung = (MockHttpSession) mvc.perform(post("/api/login").param("username", "test").param("password", "geheim").with(csrf()))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();

        mvc.perform(get("/api/status").session(sitzung))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.benutzer").value("test"))
                .andExpect(jsonPath("$.datenbankSchema").value("1"));

        mvc.perform(post("/api/logout").session(sitzung).with(csrf())).andExpect(status().isNoContent());
        assertThat(sitzung.isInvalid()).isTrue();
    }

    @Test
    void falschesPasswortUndFehlendesCsrfTokenWerdenAbgelehnt() throws Exception {
        mvc.perform(post("/api/login").param("username", "test").param("password", "falsch").with(csrf())).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/login").param("username", "test").param("password", "geheim")).andExpect(status().isForbidden());
    }

    /** Aktualisieren mit: scripts/typen.sh */
    @Test
    void openApiDateiPasstZumBackend() throws Exception {
        var json = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .build();
        String antwort = mvc.perform(get("/v3/api-docs").with(user("test"))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String aktuell = json.writeValueAsString(json.readValue(antwort, java.util.TreeMap.class)) + "\n";
        if (Boolean.getBoolean("openapi.schreiben")) {
            Files.writeString(OPENAPI, aktuell);
        }
        assertThat(OPENAPI).hasContent(aktuell);
    }
}
