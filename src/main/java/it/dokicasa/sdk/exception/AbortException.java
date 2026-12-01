package it.dokicasa.sdk.exception;

/**
 * Operazione annullata dal chiamante ({@code CancellationToken}, {@code onProgressWhile} che
 * restituisce false, oppure thread interrotto).
 */
public class AbortException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    public AbortException() {
        this("Operazione annullata");
    }

    public AbortException(String message) {
        this(message, null);
    }

    public AbortException(String message, Throwable cause) {
        super(message, "ABORTED", cause);
    }
}
