package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 403 {@code PARTNER_PRICING_REQUIRED}: il partner non ha un listino per questo tipo di ricerca.
 */
public class PartnerPricingRequiredException extends PermissionException {
    private static final long serialVersionUID = 1L;

    public PartnerPricingRequiredException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }

    /** Tipo di ricerca senza listino (es. VISURA-CATASTO), o null. */
    public String scannerType() {
        JsonNode body = getBody();
        JsonNode value = body != null && body.isObject() ? body.get("scanner_type") : null;
        return value != null && value.isTextual() ? value.asText() : null;
    }
}
