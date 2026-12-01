// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Azienda trovata.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Company extends AbstractModel {
    private Company(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Company of(JsonNode raw) {
        return new Company(raw);
    }

    /** denominazione */
    public String denominazione() {
        return str("denominazione");
    }

    /** sede */
    public String sede() {
        return str("sede");
    }

    /** codice fiscale */
    public String codiceFiscale() {
        return str("codice_fiscale");
    }

    /** Da passare come selected_value a visura-tax-data, identico */
    public String value() {
        return exactStr("value");
    }
}
