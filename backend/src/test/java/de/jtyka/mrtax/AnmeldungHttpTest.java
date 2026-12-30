package de.jtyka.mrtax;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Meldet sich wie ein Browser an: CSRF-Token aus dem Cookie lesen und als Header zurückschicken. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
    "mrtax.anmeldung.benutzer=test",
    // Passwort: geheim
    "mrtax.anmeldung.passwort-hash=$2b$04$D2wD6S4aHUTmWQAgM78dxeyjwt4.FVT9qEqD9zbm3mB5suoTzUA6W"
})
class AnmeldungHttpTest {

    @LocalServerPort
    int port;

    private final CookieManager cookies = new CookieManager();
    private final HttpClient browser = HttpClient.newBuilder().cookieHandler(cookies).build();

    @Test
    void anmeldenUndAbmelden() throws Exception {
        assertThat(sende(anfrage("/api/status").GET())).isEqualTo(401);
        assertThat(sende(anfrage("/api/login")
                .header("X-XSRF-TOKEN", csrfToken())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("username=test&password=geheim")))).isEqualTo(204);
        assertThat(sende(anfrage("/api/status").GET())).isEqualTo(200);
        assertThat(sende(anfrage("/api/logout")
                .header("X-XSRF-TOKEN", csrfToken())
                .POST(HttpRequest.BodyPublishers.noBody()))).isEqualTo(204);
        assertThat(sende(anfrage("/api/status").GET())).isEqualTo(401);
    }

    private HttpRequest.Builder anfrage(String pfad) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + pfad));
    }

    private int sende(HttpRequest.Builder anfrage) throws Exception {
        return browser.send(anfrage.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private String csrfToken() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("XSRF-TOKEN"))
                .findFirst().orElseThrow().getValue();
    }
}
