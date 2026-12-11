// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.ApiValue;

/** Tipologia dell'immobile venduto (in alternativa alla categoria catastale). */
public enum Tipologia implements ApiValue {
    /** Appartamento */
    APPARTAMENTO("appartamento", "Appartamento"),
    /** Villa */
    VILLA("villa", "Villa"),
    /** Ufficio */
    UFFICIO("ufficio", "Ufficio"),
    /** Negozio */
    NEGOZIO("negozio", "Negozio"),
    /** Magazzino */
    MAGAZZINO("magazzino", "Magazzino"),
    /** Cantina */
    CANTINA("cantina", "Cantina"),
    /** Laboratorio */
    LABORATORIO("laboratorio", "Laboratorio"),
    /** Box */
    BOX("box", "Box"),
    /** Posto auto */
    POSTO_AUTO("posto_auto", "Posto auto"),
    /** Tettoia */
    TETTOIA("tettoia", "Tettoia"),
    /** Capannone */
    CAPANNONE("capannone", "Capannone");

    private final String value;
    private final String label;

    Tipologia(String value, String label) {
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
    public static Tipologia tryFrom(String value) {
        for (Tipologia c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return null;
    }
}
