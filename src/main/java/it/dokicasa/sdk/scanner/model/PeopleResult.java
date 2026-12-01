// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * Risultato di search-fiscal-code.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class PeopleResult extends AbstractModel {
    private PeopleResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static PeopleResult of(JsonNode raw) {
        return new PeopleResult(raw);
    }

    /** anagrafiche */
    public List<Person> anagrafiche() {
        return listOf(Person::of, "anagrafiche");
    }
}
