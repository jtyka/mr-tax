package de.jtyka.mrtax.konfiguration;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * Beträge stehen im JSON immer als String. JavaScript würde Zahlen als Gleitkomma lesen und könnte Cents verfälschen.
 * Zahlen in Anfragen werden deshalb abgelehnt.
 */
@Component
public class GeldbetragModul extends SimpleModule {

    public GeldbetragModul() {
        super("Geldbetrag");
        addSerializer(BigDecimal.class, new Ausgabe());
        addDeserializer(BigDecimal.class, new Eingabe());
    }

    private static class Ausgabe extends ValueSerializer<BigDecimal> {
        @Override
        public void serialize(BigDecimal wert, JsonGenerator json, SerializationContext kontext) {
            json.writeString(wert.toPlainString());
        }
    }

    private static class Eingabe extends ValueDeserializer<BigDecimal> {
        @Override
        public BigDecimal deserialize(JsonParser json, DeserializationContext kontext) {
            if (json.currentToken() != JsonToken.VALUE_STRING) {
                return kontext.reportInputMismatch(BigDecimal.class, "Beträge müssen als String übergeben werden");
            }
            String text = json.getString();
            if (!text.matches("-?\\d{1,12}(\\.\\d{1,2})?")) {
                return kontext.reportInputMismatch(BigDecimal.class, "Kein gültiger Betrag: Format 1234.56");
            }
            return new BigDecimal(text);
        }
    }
}
