// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.ScannerRequestStatus;
import java.math.BigDecimal;

/**
 * Stato di una ricerca (GET /api/scanner-request/{id}/status).
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class ScanStatusInfo extends AbstractModel {
    private ScanStatusInfo(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static ScanStatusInfo of(JsonNode raw) {
        return new ScanStatusInfo(raw);
    }

    /** id */
    public Long id() {
        return integer("id");
    }

    /** status */
    public ScannerRequestStatus status() {
        return enumValue(ScannerRequestStatus.class, "status");
    }

    /** percentage */
    public BigDecimal percentage() {
        return decimal("percentage");
    }

    /** children */
    public ChildrenCount children() {
        return model(ChildrenCount::of, "children");
    }
}
