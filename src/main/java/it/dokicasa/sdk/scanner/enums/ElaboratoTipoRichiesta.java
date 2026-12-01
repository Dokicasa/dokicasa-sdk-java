// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Cosa chiedere dell'elaborato planimetrico. */
public enum ElaboratoTipoRichiesta implements ApiValue {
    /** Elenco subalterni */
    ELENCO_SUBALTERNI("ELENCO_SUBALTERNI", "Elenco subalterni"),
    /** Elaborato planimetrico */
    ELABORATO_PLANIMETRICO("ELABORATO_PLANIMETRICO", "Elaborato planimetrico");

    private final String value;
    private final String label;

    ElaboratoTipoRichiesta(String value, String label) {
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
    public static ElaboratoTipoRichiesta tryFrom(String value) {
        for (ElaboratoTipoRichiesta c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
