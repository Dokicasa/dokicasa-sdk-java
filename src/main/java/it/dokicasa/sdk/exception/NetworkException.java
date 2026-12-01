package it.dokicasa.sdk.exception;

/**
 * La richiesta HTTP non e' arrivata (rete, DNS, TLS...).
 */
public class NetworkException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    public NetworkException(String message, Throwable cause) {
        super(message, "NETWORK_ERROR", cause);
    }
}
