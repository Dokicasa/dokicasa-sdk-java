// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Stato dello scarico della nota di un atto. */
public enum NotaStatus implements ApiValue {
    /** Non richiesta (include_note false) */
    NOT_REQUESTED("NOT_REQUESTED", "Non richiesta (include_note false)"),
    /** Saltata (atto gia' trovato) */
    SKIPPED("SKIPPED", "Saltata (atto gia' trovato)"),
    /** Dati insufficienti per la nota */
    NOT_AVAILABLE("NOT_AVAILABLE", "Dati insufficienti per la nota"),
    /** In scarico */
    DISPATCHED("DISPATCHED", "In scarico"),
    /** Scaricata */
    DONE("DONE", "Scaricata"),
    /** Non scaricata */
    FAILED("FAILED", "Non scaricata");

    private final String value;
    private final String label;

    NotaStatus(String value, String label) {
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
    public static NotaStatus tryFrom(String value) {
        for (NotaStatus c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
