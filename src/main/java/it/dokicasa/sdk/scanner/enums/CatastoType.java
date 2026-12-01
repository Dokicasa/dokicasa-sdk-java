// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Catasto da interrogare. */
public enum CatastoType implements ApiValue {
    /** Fabbricati */
    FABBRICATI("F", "Fabbricati"),
    /** Terreni */
    TERRENI("T", "Terreni");

    private final String value;
    private final String label;

    CatastoType(String value, String label) {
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
    public static CatastoType tryFrom(String value) {
        for (CatastoType c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
