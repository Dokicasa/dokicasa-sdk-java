package it.dokicasa.sdk;

import com.fasterxml.jackson.annotation.JsonValue;
import it.dokicasa.sdk.exception.ConfigurationException;

/**
 * Ambienti ufficiali (valori pubblici di docs.dokicasa.it).
 */
public enum Environment implements ApiValue {
    /** Produzione: ricerche vere, a pagamento. */
    PRODUCTION("production", "https://api.dokicasa.it"),
    /** Sandbox: stesse API, dati di esempio, nessun costo. */
    SANDBOX("sandbox", "https://api-dev.dokicasa.it");

    private final String value;
    private final String baseUrl;

    Environment(String value, String baseUrl) {
        this.value = value;
        this.baseUrl = baseUrl;
    }

    @Override
    @JsonValue
    public String value() {
        return value;
    }

    /** URL dell'API per questo ambiente. */
    public String baseUrl() {
        return baseUrl;
    }

    /**
     * Ambiente dal nome ("production" o "sandbox"); null vale production.
     *
     * @throws ConfigurationException se il nome e' sconosciuto
     */
    public static Environment resolve(String value) {
        if (value == null) {
            return PRODUCTION;
        }
        for (Environment env : values()) {
            if (env.value.equals(value)) {
                return env;
            }
        }
        throw new ConfigurationException(String.format("Ambiente sconosciuto: %s (usa 'production' o 'sandbox')", value));
    }
}
