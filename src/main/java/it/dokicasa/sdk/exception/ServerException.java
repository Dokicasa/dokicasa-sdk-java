package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Errore lato server (5xx) dopo eventuali ritentativi.
 */
public class ServerException extends ApiException {
    private static final long serialVersionUID = 1L;

    public ServerException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }
}
