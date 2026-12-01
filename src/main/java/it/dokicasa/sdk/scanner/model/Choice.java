// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Una scelta proposta da una ricerca in piu' passi.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Choice extends AbstractModel {
    private Choice(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Choice of(JsonNode raw) {
        return new Choice(raw);
    }

    /** Da passare come selected_value al passo dopo, identico */
    public String value() {
        return exactStr("value");
    }

    /** Testo da mostrare */
    public String label() {
        return str("label");
    }

    /** foglio */
    public String foglio() {
        return str("foglio");
    }

    /** particella */
    public String particella() {
        return str("particella");
    }

    /** subalterno */
    public String subalterno() {
        return str("subalterno");
    }

    /** partita */
    public String partita() {
        return str("partita");
    }

    /** sezione */
    public String sezione() {
        return str("sezione");
    }
}
