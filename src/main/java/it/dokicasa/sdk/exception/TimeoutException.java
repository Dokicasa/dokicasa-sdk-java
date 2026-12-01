package it.dokicasa.sdk.exception;

/**
 * Tempo scaduto: della singola chiamata HTTP o dell'attesa di una ricerca.
 */
public class TimeoutException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    public TimeoutException(String message) {
        this(message, null);
    }

    public TimeoutException(String message, Throwable cause) {
        super(message, "TIMEOUT", cause);
    }
}
