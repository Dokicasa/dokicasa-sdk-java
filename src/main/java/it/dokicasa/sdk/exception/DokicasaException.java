package it.dokicasa.sdk.exception;

/**
 * Base di tutti gli errori dell'SDK: chi integra puo' intercettare il caso specifico
 * (es. {@link InsufficientFundsException}) o leggere {@link #getErrorCode()}.
 *
 * <p>Il codice applicativo (es. {@code AMOUNT_NOT_ENOUGH}) o tecnico (es. {@code TIMEOUT})
 * sta in {@link #getErrorCode()}. Tutte le eccezioni dell'SDK sono non controllate.
 */
public class DokicasaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public DokicasaException(String message) {
        this(message, "DOKICASA_ERROR", null);
    }

    public DokicasaException(String message, String errorCode) {
        this(message, errorCode, null);
    }

    public DokicasaException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode == null ? "DOKICASA_ERROR" : errorCode;
    }

    /** Codice dell'errore (es. AMOUNT_NOT_ENOUGH, HTTP_404, TIMEOUT, ABORTED). */
    public String getErrorCode() {
        return errorCode;
    }
}
