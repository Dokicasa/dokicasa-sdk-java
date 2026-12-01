package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 400 {@code AMOUNT_NOT_ENOUGH}: crediti o saldo insufficienti.
 */
public class InsufficientFundsException extends ApiException {
    private static final long serialVersionUID = 1L;

    public InsufficientFundsException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }

    /** Importo mancante, o null se il server non lo dice. */
    public Double missingAmount() {
        return number("missing_amount");
    }

    /** Saldo attuale del wallet, o null. */
    public Double walletBalance() {
        return number("wallet_balance");
    }

    /** Costo totale della ricerca, o null. */
    public Double totalAmount() {
        return number("total_amount");
    }

    /** Link per acquistare crediti, o null. */
    public String checkoutLink() {
        JsonNode body = getBody();
        JsonNode value = body != null && body.isObject() ? body.get("checkout_link") : null;
        return value != null && value.isTextual() ? value.asText() : null;
    }

    private Double number(String key) {
        JsonNode body = getBody();
        JsonNode value = body != null && body.isObject() ? body.get(key) : null;
        if (value == null) {
            return null;
        }
        if (value.isNumber()) {
            return value.asDouble();
        }
        if (value.isTextual()) {
            try {
                return Double.valueOf(value.asText().trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
