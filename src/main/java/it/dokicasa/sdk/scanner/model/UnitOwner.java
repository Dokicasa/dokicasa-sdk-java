// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Proprietario di un'unita' (with_owners).
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class UnitOwner extends AbstractModel {
    private UnitOwner(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static UnitOwner of(JsonNode raw) {
        return new UnitOwner(raw);
    }

    /** nome */
    public String nome() {
        return str("nome");
    }

    /** cognome */
    public String cognome() {
        return str("cognome");
    }

    /** denominazione */
    public String denominazione() {
        return str("denominazione");
    }

    /** nome cognome */
    public String nomeCognome() {
        return str("nome_cognome");
    }

    /** codice fiscale */
    public String codiceFiscale() {
        return str("codice_fiscale");
    }

    /** partita iva */
    public String partitaIva() {
        return str("partita_iva");
    }

    /** quota */
    public String quota() {
        return str("pivot.quota", "quota");
    }

    /** titolarita */
    public String titolarita() {
        return str("pivot.titolarita", "titolarita");
    }
}
