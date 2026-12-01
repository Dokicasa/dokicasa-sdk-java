package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Ricerca terminata in ERROR ({@code SCAN_FAILED}) o CANCELLED ({@code SCAN_CANCELLED}) mentre
 * la si aspettava. {@link #getRequest()} contiene la richiesta completa.
 */
public class ScanFailedException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    private final transient JsonNode request;

    /**
     * @param request la richiesta completa (GET /api/scanner-request/{id})
     */
    public ScanFailedException(JsonNode request) {
        super(message(request), "CANCELLED".equals(text(request, "status")) ? "SCAN_CANCELLED" : "SCAN_FAILED");
        this.request = request;
    }

    /** La richiesta completa, con status e details. */
    public JsonNode getRequest() {
        return request;
    }

    private static String message(JsonNode request) {
        String id = text(request, "id");
        String status = text(request, "status");
        String details = text(request, "details");
        return String.format("Ricerca #%s terminata con stato %s%s",
                id == null ? "?" : id,
                status == null ? "ERROR" : status,
                details == null || details.isEmpty() ? "" : " (" + details + ")");
    }

    private static String text(JsonNode node, String key) {
        if (node == null) {
            return null;
        }
        JsonNode value = node.get(key);
        return value != null && value.isValueNode() && !value.isNull() ? value.asText() : null;
    }
}
