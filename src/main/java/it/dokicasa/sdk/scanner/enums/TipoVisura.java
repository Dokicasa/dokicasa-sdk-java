// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Tipo di visura. */
public enum TipoVisura implements ApiValue {
    /** Analitica */
    ANALITICA("ANALITICA", "Analitica"),
    /** Sintetica */
    SINTETICA("SINTETICA", "Sintetica"),
    /** Completa */
    COMPLETA("COMPLETA", "Completa");

    private final String value;
    private final String label;

    TipoVisura(String value, String label) {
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
    public static TipoVisura tryFrom(String value) {
        for (TipoVisura c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
