// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.scanner.enums.AttoUnitStatus;
import java.math.BigDecimal;
import java.util.List;

/**
 * Un subalterno letto dalla ricerca atto da compravenduto.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class AttoUnit extends AbstractModel {
    private AttoUnit(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static AttoUnit of(JsonNode raw) {
        return new AttoUnit(raw);
    }

    /** status */
    public AttoUnitStatus status() {
        return enumValue(AttoUnitStatus.class, "status");
    }

    /** Ricerca della visura storica */
    public Long scannerRequestId() {
        return integer("scanner_request_id");
    }

    /** Somiglianza ai dati della vendita (con i dati facoltativi) */
    public BigDecimal score() {
        return decimal("score");
    }

    /** Dati della vendita che corrispondono */
    public List<String> matched() {
        return stringList("matched");
    }

    /** Atti letti nella visura storica */
    public List<Atto> atti() {
        return listOf(Atto::of, "atti");
    }

    /** error */
    public String error() {
        return str("error");
    }
}
