package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.scanner.enums.CatastoType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Un'unita' immobiliare trovata da una ricerca. Gli accessori dei campi sono in
 * {@link UnitFields}, generata dalla specifica; qui le letture comode.
 */
public final class Unit extends UnitFields {

    private Unit(JsonNode raw) {
        super(raw);
    }

    /** Da una riga di /results o di {@code result.immobili}. */
    public static Unit of(JsonNode raw) {
        return new Unit(raw);
    }

    /** Fabbricati o terreni. */
    public CatastoType catastoType() {
        String value = catasto() == null ? "" : catasto().toUpperCase(Locale.ROOT);
        for (CatastoType type : CatastoType.values()) {
            if (type.value().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /** L'unita' non esiste piu' (partita "soppressa"). */
    public boolean isSuppressed() {
        return "soppressa".equalsIgnoreCase(partita());
    }

    /** Foglio, particella e subalterno in una riga: "Fg. 123 Part. 45 Sub. 7". */
    public String cadastralReference() {
        List<String> parts = new ArrayList<>();
        if (foglio() != null) {
            parts.add("Fg. " + foglio());
        }
        if (particella() != null) {
            parts.add("Part. " + particella());
        }
        if (subalterno() != null) {
            parts.add("Sub. " + subalterno());
        }
        return String.join(" ", parts);
    }

    /** Ha i proprietari (ricerca con with_owners). */
    public boolean hasOwners() {
        return !owners().isEmpty();
    }
}
