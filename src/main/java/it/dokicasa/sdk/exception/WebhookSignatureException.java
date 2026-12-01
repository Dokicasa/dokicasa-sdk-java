package it.dokicasa.sdk.exception;

/**
 * Webhook con firma mancante o non valida ({@code INVALID_SIGNATURE}), o con un corpo che non
 * e' JSON ({@code INVALID_PAYLOAD}).
 */
public class WebhookSignatureException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    public WebhookSignatureException() {
        this("Firma del webhook non valida", "INVALID_SIGNATURE");
    }

    public WebhookSignatureException(String message, String errorCode) {
        super(message, errorCode);
    }
}
