// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Modalita' del censimento. */
public enum SearchMode implements ApiValue {
    /** Proprietari degli immobili */
    PROPERTY_OWNERS("PROPERTY_OWNERS", "Proprietari degli immobili"),
    /** Piu' vie in una ricerca */
    MULTI_ADDRESS("MULTI_ADDRESS", "Piu' vie in una ricerca");

    private final String value;
    private final String label;

    SearchMode(String value, String label) {
        this.value = value;
        this.label = label;
    }

    /** Il valore dell'API. */
    @Override
    @JsonValue
    public String value() {
        return value;
    }

    /** Etichetta leggibile, in italiano. */
    public String label() {
        return label;
    }

    /** Dal valore dell'API (maiuscole o minuscole), o null se sconosciuto. */
    public static SearchMode tryFrom(String value) {
        for (SearchMode c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
