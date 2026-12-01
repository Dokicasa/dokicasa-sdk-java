// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * Risultato di mappa-sezioni.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class SectionsResult extends AbstractModel {
    private SectionsResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static SectionsResult of(JsonNode raw) {
        return new SectionsResult(raw);
    }

    /** has sezioni */
    public Boolean hasSezioni() {
        return bool("has_sezioni");
    }

    /** trovata */
    public Boolean trovata() {
        return bool("trovata");
    }

    /** sezioni */
    public List<Section> sezioni() {
        return listOf(Section::of, "sezioni");
    }
}
