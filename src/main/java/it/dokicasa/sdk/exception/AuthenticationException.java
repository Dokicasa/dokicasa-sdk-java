package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 401: token mancante, scaduto o non valido.
 */
public class AuthenticationException extends ApiException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }
}
