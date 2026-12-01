package it.dokicasa.sdk;

import java.util.Map;

/**
 * Dati di una chiamata passati all'hook {@code onRequest}. Gli header hanno l'Authorization
 * oscurata ({@code Bearer ***}): la API key non arriva mai agli hook.
 */
public final class RequestInfo {
    private final String method;
    private final String url;
    private final int attempt;
    private final Map<String, String> headers;

    public RequestInfo(String method, String url, int attempt, Map<String, String> headers) {
        this.method = method;
        this.url = url;
        this.attempt = attempt;
        this.headers = headers;
    }

    public String method() {
        return method;
    }

    public String url() {
        return url;
    }

    /** Tentativo, da 0. */
    public int attempt() {
        return attempt;
    }

    /** Header della richiesta (copia non modificabile, Authorization oscurata). */
    public Map<String, String> headers() {
        return headers;
    }

    @Override
    public String toString() {
        return method + " " + url + " (tentativo " + attempt + ") " + headers;
    }
}
