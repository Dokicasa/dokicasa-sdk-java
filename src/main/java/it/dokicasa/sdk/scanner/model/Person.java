// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Persona trovata.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Person extends AbstractModel {
    private Person(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Person of(JsonNode raw) {
        return new Person(raw);
    }

    /** nome */
    public String nome() {
        return str("nome");
    }

    /** cognome */
    public String cognome() {
        return str("cognome");
    }

    /** codice fiscale */
    public String codiceFiscale() {
        return str("codice_fiscale");
    }

    /** data nascita */
    public String dataNascita() {
        return str("data_nascita", "data_di_nascita");
    }

    /** luogo nascita */
    public String luogoNascita() {
        return str("luogo_nascita", "luogo_di_nascita");
    }

    /** sesso */
    public String sesso() {
        return str("sesso");
    }

    /** Da passare come selected_value al passo dopo, identico (anche con gli spazi) */
    public String value() {
        return exactStr("value");
    }
}
