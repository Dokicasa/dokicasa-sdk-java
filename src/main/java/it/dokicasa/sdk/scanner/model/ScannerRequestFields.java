// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.OwnersLookup;
import it.dokicasa.sdk.ScannerRequestStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Accessori di {@link ScannerRequest}: Una ricerca (GET /api/scanner-request/{id}).
 * Generata dalla specifica; i metodi comodi stanno in {@link ScannerRequest}.
 */
public abstract class ScannerRequestFields extends AbstractModel {
    ScannerRequestFields(JsonNode raw) {
        super(raw);
    }

    /** id */
    public Long id() {
        return integer("id");
    }

    /** type */
    public String type() {
        return str("type");
    }

    /** status */
    public ScannerRequestStatus status() {
        return enumValue(ScannerRequestStatus.class, "status");
    }

    /** percentage */
    public BigDecimal percentage() {
        return decimal("percentage");
    }

    /** Motivo tecnico di un errore (es. TIMEOUT, SISTER_PROBLEM) */
    public String details() {
        return str("details");
    }

    /** params */
    public JsonNode params() {
        return first("params");
    }

    /** Risultato grezzo: usare i metodi tipizzati per famiglia */
    public JsonNode result() {
        return first("result");
    }

    /** is esito negativo */
    public Boolean isEsitoNegativo() {
        return bool("is_esito_negativo");
    }

    /** scanner request parent id */
    public Long scannerRequestParentId() {
        return integer("scanner_request_parent_id");
    }

    /** created at */
    public OffsetDateTime createdAt() {
        return dateTime("created_at");
    }

    /** started at */
    public OffsetDateTime startedAt() {
        return dateTime("started_at");
    }

    /** finished at */
    public OffsetDateTime finishedAt() {
        return dateTime("finished_at");
    }

    /** owners lookup */
    public OwnersLookup ownersLookup() {
        return OwnersLookup.from(raw()).orElse(null);
    }
}
