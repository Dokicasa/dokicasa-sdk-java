// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.ScannerRequestStatus;
import java.time.OffsetDateTime;

/**
 * Risposta al lancio di una ricerca.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class ScanCreated extends AbstractModel {
    private ScanCreated(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static ScanCreated of(JsonNode raw) {
        return new ScanCreated(raw);
    }

    /** status */
    public ScannerRequestStatus status() {
        return enumValue(ScannerRequestStatus.class, "status");
    }

    /** scanner request id */
    public Long id() {
        return integer("scanner_request_id");
    }

    /** type */
    public String type() {
        return str("type");
    }

    /** polling url */
    public String pollingUrl() {
        return str("polling_url");
    }

    /** reused */
    public boolean reused() {
        return Boolean.TRUE.equals(bool("reused"));
    }

    /** reused at */
    public OffsetDateTime reusedAt() {
        return dateTime("reused_at");
    }

    /** response */
    public JsonNode response() {
        return first("response");
    }
}
