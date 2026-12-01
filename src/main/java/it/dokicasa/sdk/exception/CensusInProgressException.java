package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 400 {@code PENDING_CENSIMENTO}: c'e' gia' un censimento in corso per l'utente.
 */
public class CensusInProgressException extends ApiException {
    private static final long serialVersionUID = 1L;

    public CensusInProgressException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }
}
