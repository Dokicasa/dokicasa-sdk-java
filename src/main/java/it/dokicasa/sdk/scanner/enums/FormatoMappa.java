// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Formato della mappa (A4 non ammesso con il foglio intero). */
public enum FormatoMappa implements ApiValue {
    /** A3 */
    A3("A3", "A3"),
    /** A4 */
    A4("A4", "A4"),
    /** Scala originaria */
    SCALA_ORIGINARIA("SCALA_ORIGINARIA", "Scala originaria");

    private final String value;
    private final String label;

    FormatoMappa(String value, String label) {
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
    public static FormatoMappa tryFrom(String value) {
        for (FormatoMappa c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
