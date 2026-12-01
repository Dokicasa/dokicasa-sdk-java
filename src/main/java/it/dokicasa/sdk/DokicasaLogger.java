package it.dokicasa.sdk;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Log dell'SDK (ritentativi, errori passeggeri durante le attese). Di default non scrive nulla.
 * La API key non compare mai nei messaggi ne' nel contesto.
 *
 * <pre>{@code
 * DokicasaClient.builder().logger(DokicasaLogger.jul()).build();             // java.util.logging
 * DokicasaClient.builder().logger((level, msg, ctx) -> slf4j.warn("{} {}", msg, ctx)).build();
 * }</pre>
 */
@FunctionalInterface
public interface DokicasaLogger {
    /** Nessun log. */
    DokicasaLogger NONE = (level, message, context) -> {
    };

    /**
     * @param level   livello (FINE per il debug, WARNING per ritentativi ed errori passeggeri)
     * @param message messaggio, sempre con il prefisso [dokicasa]
     * @param context dati utili (metodo, url, tentativo...), mai la API key
     */
    void log(Level level, String message, Map<String, Object> context);

    /** Log su java.util.logging, logger "it.dokicasa.sdk". */
    static DokicasaLogger jul() {
        return jul(Logger.getLogger("it.dokicasa.sdk"));
    }

    /** Log sul logger java.util.logging indicato. */
    static DokicasaLogger jul(Logger logger) {
        return (level, message, context) -> {
            if (logger.isLoggable(level)) {
                logger.log(level, message + (context == null || context.isEmpty() ? "" : " " + context));
            }
        };
    }
}
