// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Stato della visura di un subalterno. */
public enum AttoUnitStatus implements ApiValue {
    /** Da leggere */
    PENDING("PENDING", "Da leggere"),
    /** In lettura */
    DISPATCHED("DISPATCHED", "In lettura"),
    /** Letta */
    DONE("DONE", "Letta"),
    /** Non scaricata */
    FAILED("FAILED", "Non scaricata"),
    /** Non leggibile */
    UNREADABLE("UNREADABLE", "Non leggibile");

    private final String value;
    private final String label;

    AttoUnitStatus(String value, String label) {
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
    public static AttoUnitStatus tryFrom(String value) {
        for (AttoUnitStatus c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
