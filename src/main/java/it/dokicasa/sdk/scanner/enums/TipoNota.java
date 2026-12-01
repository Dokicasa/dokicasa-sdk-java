// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Tipo di nota. */
public enum TipoNota implements ApiValue {
    /** Trascrizioni */
    TRASCRIZIONI("TRASCRIZIONI", "Trascrizioni"),
    /** Iscrizioni */
    ISCRIZIONI("ISCRIZIONI", "Iscrizioni"),
    /** Annotazioni */
    ANNOTAZIONI("ANNOTAZIONI", "Annotazioni"),
    /** Privilegi agrari */
    PRIVILEGI_AGRARI("PRIVILEGI_AGRARI", "Privilegi agrari"),
    /** Privilegi speciali */
    PRIVILEGI_SPECIALI("PRIVILEGI_SPECIALI", "Privilegi speciali"),
    /** Privilegi minerari */
    PRIVILEGI_MINERARI("PRIVILEGI_MINERARI", "Privilegi minerari");

    private final String value;
    private final String label;

    TipoNota(String value, String label) {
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
    public static TipoNota tryFrom(String value) {
        for (TipoNota c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
