package it.dokicasa.sdk.exception;

/**
 * Configurazione del client non valida (API key mancante, ambiente sconosciuto).
 */
public class ConfigurationException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message, "CONFIGURATION_ERROR");
    }
}
