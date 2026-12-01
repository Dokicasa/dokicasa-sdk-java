// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Intestatario di un immobile.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Owner extends AbstractModel {
    private Owner(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Owner of(JsonNode raw) {
        return new Owner(raw);
    }

    /** Nome e cognome o ragione sociale */
    public String nomeCognome() {
        return str("nome_cognome");
    }

    /** codice fiscale */
    public String codiceFiscale() {
        return str("codice_fiscale");
    }

    /** Quota di possesso (es. 1/2) */
    public String quota() {
        return str("quota");
    }

    /** Diritto (es. Proprieta') */
    public String titolarita() {
        return str("titolarita");
    }

    /** data nascita */
    public String dataNascita() {
        return str("data_nascita");
    }

    /** luogo nascita */
    public String luogoNascita() {
        return str("luogo_nascita");
    }

    /** comune */
    public String comune() {
        return str("comune");
    }

    /** provincia */
    public String provincia() {
        return str("provincia");
    }
}
