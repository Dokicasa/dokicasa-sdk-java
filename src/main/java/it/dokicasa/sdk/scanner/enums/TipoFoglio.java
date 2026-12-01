// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Foglio intero o mappe limitrofe. */
public enum TipoFoglio implements ApiValue {
    /** Foglio intero */
    INTERO("INTERO", "Foglio intero"),
    /** Mappe limitrofe */
    MAPPE_LIMITROFE("MAPPE_LIMITROFE", "Mappe limitrofe");

    private final String value;
    private final String label;

    TipoFoglio(String value, String label) {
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
    public static TipoFoglio tryFrom(String value) {
        for (TipoFoglio c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
