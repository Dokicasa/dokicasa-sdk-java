package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

/**
 * Una riga dei risultati con i suoi proprietari ({@code immobile.soggetti}).
 */
public final class UnitWithOwners {
    private final JsonNode unit;
    private final List<JsonNode> owners;

    public UnitWithOwners(JsonNode unit, List<JsonNode> owners) {
        this.unit = unit;
        this.owners = owners;
    }

    /** La riga di results() cosi' com'e'. */
    public JsonNode unit() {
        return unit;
    }

    /** I proprietari (lista vuota se non ce ne sono o non sono stati cercati). */
    public List<JsonNode> owners() {
        return owners;
    }
}
