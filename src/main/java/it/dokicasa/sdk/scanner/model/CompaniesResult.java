// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * Risultato di search-company.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class CompaniesResult extends AbstractModel {
    private CompaniesResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static CompaniesResult of(JsonNode raw) {
        return new CompaniesResult(raw);
    }

    /** anagrafiche */
    public List<Company> anagrafiche() {
        return listOf(Company::of, "anagrafiche");
    }
}
