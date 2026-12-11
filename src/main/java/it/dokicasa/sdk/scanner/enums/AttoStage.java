// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Fase della ricerca atto da compravenduto. */
public enum AttoStage implements ApiValue {
    /** Elenco dei subalterni */
    LISTING("LISTING", "Elenco dei subalterni"),
    /** Lettura delle visure storiche */
    VISURE("VISURE", "Lettura delle visure storiche"),
    /** Scarico dell'atto */
    NOTES("NOTES", "Scarico dell'atto"),
    /** Conclusa */
    DONE("DONE", "Conclusa");

    private final String value;
    private final String label;

    AttoStage(String value, String label) {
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
    public static AttoStage tryFrom(String value) {
        for (AttoStage c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
