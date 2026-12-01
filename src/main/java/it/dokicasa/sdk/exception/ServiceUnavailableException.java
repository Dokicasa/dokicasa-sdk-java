package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Sister/Agenzia delle Entrate fermo, in manutenzione o sovraccarico ({@code SISTER_FORCE_BLOCK}, {@code SISTER_PROBLEM}, {@code SEARCH_FAILED}, 503, {@code checkHealth}).
 */
public class ServiceUnavailableException extends ApiException {
    private static final long serialVersionUID = 1L;

    public ServiceUnavailableException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }
}
