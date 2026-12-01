package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 429: troppe richieste. {@link #retryAfterSeconds()} dice quando riprovare (null se il server
 * non lo dice).
 */
public class RateLimitException extends ApiException {
    private static final long serialVersionUID = 1L;

    private final Integer retryAfterSeconds;

    public RateLimitException(String message, String errorCode, int status, JsonNode body, String method, String url, Integer retryAfterSeconds) {
        super(message, errorCode, status, body, method, url);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    /** Secondi da aspettare prima di riprovare, o null. */
    public Integer retryAfterSeconds() {
        return retryAfterSeconds;
    }
}
