// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;

/**
 * Risultato delle ricerche di unita' immobiliari: le unita' si leggono con units()/results().
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class UnitsResult extends AbstractModel {
    private UnitsResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static UnitsResult of(JsonNode raw) {
        return new UnitsResult(raw);
    }

    /** has soppressi */
    public Boolean hasSoppressi() {
        return bool("has_soppressi");
    }

    /** Passo 1 di list-addresses: chiave (address_value) -&gt; via */
    public Map<String, String> addresses() {
        return stringMap("addresses");
    }

    /** needs selection */
    public boolean needsSelection() {
        return Boolean.TRUE.equals(bool("needs_selection"));
    }

    /** Passo 1 di immobili-by-name: le persone fra cui scegliere */
    public List<Person> omonimi() {
        return listOf(Person::of, "omonimi");
    }
}
