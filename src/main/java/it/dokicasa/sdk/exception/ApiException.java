package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Risposta HTTP con esito di errore: {@link #getStatus()} e' lo stato HTTP, {@link #getBody()}
 * il corpo (JSON se leggibile, altrimenti un nodo di testo).
 */
public class ApiException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final transient JsonNode body;
    private final String method;
    private final String url;

    public ApiException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode);
        this.status = status;
        this.body = body;
        this.method = method;
        this.url = url;
    }

    /** Stato HTTP della risposta. */
    public int getStatus() {
        return status;
    }

    /** Corpo della risposta: JSON decodificato, nodo di testo, oppure null se vuoto. */
    public JsonNode getBody() {
        return body;
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    /**
     * Costruisce l'eccezione giusta da una risposta HTTP non riuscita
     * (stessa mappatura degli SDK JavaScript e PHP).
     *
     * @param retryAfterSeconds valore di Retry-After gia' letto, o null
     */
    /**
     * I messaggi per campo di un 422 in una riga: "foglio: formato non valido; comune: obbligatorio".
     * La richiesta doppia ha solo il suo messaggio.
     */
    private static String fieldMessages(JsonNode body) {
        if (body == null || !body.isObject()) {
            return "";
        }
        JsonNode map = body.has("errors") ? body.get("errors") : body.get("data");
        if (map == null || !map.isObject()) {
            return "";
        }
        java.util.List<String> parts = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, JsonNode> field : map.properties()) {
            java.util.List<String> texts = new java.util.ArrayList<>();
            if (field.getValue().isArray()) {
                field.getValue().forEach(v -> {
                    if (v.isTextual()) {
                        texts.add(v.asText());
                    }
                });
            } else if (field.getValue().isTextual()) {
                texts.add(field.getValue().asText());
            }
            if (texts.isEmpty()) {
                continue;
            }
            if (field.getKey().equals("duplicate")) {
                return String.join(" ", texts);
            }
            parts.add(field.getKey() + ": " + String.join(" ", texts));
        }
        return String.join("; ", parts);
    }

    public static ApiException fromResponse(int status, JsonNode body, String method, String url, Integer retryAfterSeconds) {
        JsonNode errorNode = body != null && body.isObject() ? body.get("error") : null;
        String error = errorNode != null && errorNode.isTextual() && !errorNode.asText().isEmpty() ? errorNode.asText() : null;
        String code = error != null ? error : "HTTP_" + status;

        JsonNode messageNode = body != null && body.isObject() ? body.get("message") : null;
        String message;
        if (messageNode != null && messageNode.isTextual() && !messageNode.asText().isEmpty()) {
            message = messageNode.asText();
        } else if (error != null) {
            message = error;
        } else if (!fieldMessages(body).isEmpty()) {
            // 422 della validazione: {"data": {"foglio": ["..."]}} -> "foglio: ..."
            message = fieldMessages(body);
        } else if (body != null && body.isTextual() && !body.asText().isEmpty()) {
            message = truncate(body.asText(), 300);
        } else {
            message = String.format("Richiesta %s %s fallita con stato %d", method, url, status);
        }

        if ("AMOUNT_NOT_ENOUGH".equals(code)) {
            return new InsufficientFundsException(message, code, status, body, method, url);
        }
        if ("PENDING_CENSIMENTO".equals(code)) {
            return new CensusInProgressException(message, code, status, body, method, url);
        }
        if ("PARTNER_PRICING_REQUIRED".equals(code)) {
            return new PartnerPricingRequiredException(message, code, status, body, method, url);
        }
        if ("SISTER_FORCE_BLOCK".equals(code) || "SISTER_PROBLEM".equals(code) || "SEARCH_FAILED".equals(code) || status == 503) {
            return new ServiceUnavailableException(message, code, status, body, method, url);
        }
        if (status == 401) {
            return new AuthenticationException(message, code, status, body, method, url);
        }
        if (status == 403) {
            return new PermissionException(message, code, status, body, method, url);
        }
        if (status == 404) {
            return new NotFoundException(message, code, status, body, method, url);
        }
        if ("Tax Data not valid".equals(code)) {
            // il 500 "Tax Data not valid" e' un codice fiscale / partita IVA non valido
            ObjectNode errors = JsonNodeFactory.instance.objectNode();
            errors.putObject("errors").putArray("tax_code").add("Codice fiscale o partita IVA non valido");
            return new ValidationException(message, "INVALID_TAX_CODE", status, errors, method, url);
        }
        if (status == 422) {
            return new ValidationException(message, code, status, body, method, url);
        }
        if (status == 429) {
            return new RateLimitException(message, code, status, body, method, url, retryAfterSeconds);
        }
        if (status >= 500) {
            return new ServerException(message, code, status, body, method, url);
        }
        return new ApiException(message, code, status, body, method, url);
    }

    /** Primi {@code max} caratteri (code point), come mb_substr. */
    private static String truncate(String text, int max) {
        if (text.codePointCount(0, text.length()) <= max) {
            return text;
        }
        return text.substring(0, text.offsetByCodePoints(0, max));
    }
}
