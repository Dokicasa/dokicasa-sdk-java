// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Mappa attuale o storica. */
public enum MappaTipoRichiesta implements ApiValue {
    /** Attuale */
    ATTUALITA("ATTUALITA", "Attuale"),
    /** Storica */
    STORICA("STORICA", "Storica");

    private final String value;
    private final String label;

    MappaTipoRichiesta(String value, String label) {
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
    public static MappaTipoRichiesta tryFrom(String value) {
        for (MappaTipoRichiesta c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
