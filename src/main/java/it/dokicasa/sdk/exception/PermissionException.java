package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 403: risorsa di un altro utente, origine non abilitata, listino partner mancante.
 */
public class PermissionException extends ApiException {
    private static final long serialVersionUID = 1L;

    public PermissionException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }
}
