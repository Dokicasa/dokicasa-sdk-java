// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Avanzamento delle ricerche figlie (censimenti).
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class ChildrenCount extends AbstractModel {
    private ChildrenCount(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static ChildrenCount of(JsonNode raw) {
        return new ChildrenCount(raw);
    }

    /** total */
    public Long total() {
        return integer("total");
    }

    /** success */
    public Long success() {
        return integer("success");
    }

    /** error */
    public Long error() {
        return integer("error");
    }

    /** open */
    public Long open() {
        return integer("open");
    }
}
