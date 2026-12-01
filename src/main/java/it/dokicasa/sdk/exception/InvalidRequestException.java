package it.dokicasa.sdk.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Parametri di una ricerca non validi, scoperti dall'SDK PRIMA di chiamare l'API: nessuna
 * richiesta e' partita, niente e' stato addebitato.
 *
 * <pre>{@code
 * try {
 *     VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("12345").particella("45")
 *             .tipoVisura(TipoVisura.ANALITICA).build();
 * } catch (InvalidRequestException e) {
 *     e.errors();   // {foglio=Foglio: da 1 a 4 caratteri, lettere o cifre}
 * }
 * }</pre>
 */
public final class InvalidRequestException extends DokicasaException {
    private static final long serialVersionUID = 1L;

    private final String scanType;
    private final Map<String, String> errors;

    /**
     * @param scanType il tipo di ricerca (es. visura-catasto)
     * @param errors messaggio per parametro, con il nome dell'API (es. tipo_visura)
     */
    public InvalidRequestException(String scanType, Map<String, String> errors) {
        super("Parametri non validi per " + scanType + ": " + errors.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("; ")), "INVALID_REQUEST");
        this.scanType = scanType;
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    /** Il tipo di ricerca (es. visura-catasto). */
    public String scanType() {
        return scanType;
    }

    /** Messaggio per parametro, con il nome dell'API (es. tipo_visura). */
    public Map<String, String> errors() {
        return errors;
    }
}
