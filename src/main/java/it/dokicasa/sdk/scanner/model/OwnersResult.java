// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * Risultato di intestatari-catasto.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class OwnersResult extends AbstractModel {
    private OwnersResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static OwnersResult of(JsonNode raw) {
        return new OwnersResult(raw);
    }

    /** intestatari */
    public List<Owner> intestatari() {
        return listOf(Owner::of, "intestatari");
    }
}
