package it.dokicasa.sdk;

import it.dokicasa.sdk.exception.DokicasaException;

import java.util.Map;

/**
 * Esito di una chiamata passato all'hook {@code onResponse}: stato HTTP (0 se la chiamata non
 * e' arrivata), durata ed eventuale errore di rete o timeout.
 */
public final class ResponseInfo {
    private final RequestInfo request;
    private final int status;
    private final long durationMs;
    private final DokicasaException error;

    public ResponseInfo(RequestInfo request, int status, long durationMs, DokicasaException error) {
        this.request = request;
        this.status = status;
        this.durationMs = durationMs;
        this.error = error;
    }

    public String method() {
        return request.method();
    }

    public String url() {
        return request.url();
    }

    public int attempt() {
        return request.attempt();
    }

    /** Header inviati (Authorization oscurata). */
    public Map<String, String> headers() {
        return request.headers();
    }

    /** Stato HTTP, 0 se la chiamata non e' arrivata. */
    public int status() {
        return status;
    }

    public long durationMs() {
        return durationMs;
    }

    /** Errore di rete o timeout, altrimenti null. */
    public DokicasaException error() {
        return error;
    }

    @Override
    public String toString() {
        return method() + " " + url() + " -> " + status + " in " + durationMs + " ms";
    }
}
