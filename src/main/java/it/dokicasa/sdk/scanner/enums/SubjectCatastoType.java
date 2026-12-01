// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Catasto da interrogare per un soggetto. */
public enum SubjectCatastoType implements ApiValue {
    /** Entrambi */
    ENTRAMBI("E", "Entrambi"),
    /** Fabbricati */
    FABBRICATI("F", "Fabbricati"),
    /** Terreni */
    TERRENI("T", "Terreni");

    private final String value;
    private final String label;

    SubjectCatastoType(String value, String label) {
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
    public static SubjectCatastoType tryFrom(String value) {
        for (SubjectCatastoType c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
