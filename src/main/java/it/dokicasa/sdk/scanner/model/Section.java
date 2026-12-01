// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Sezione del comune.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Section extends AbstractModel {
    private Section(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Section of(JsonNode raw) {
        return new Section(raw);
    }

    /** sezione */
    public String sezione() {
        return str("sezione");
    }

    /** descrizione */
    public String descrizione() {
        return str("descrizione");
    }

    /** trovata */
    public Boolean trovata() {
        return bool("trovata");
    }
}
