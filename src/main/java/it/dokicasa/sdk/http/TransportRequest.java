package it.dokicasa.sdk.http;

import java.net.URI;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Richiesta HTTP gia' pronta (URL assoluto, header finali, corpo in byte).
 */
public final class TransportRequest {
    private final String method;
    private final URI uri;
    private final Map<String, String> headers;
    private final byte[] body;
    private final Duration timeout;

    public TransportRequest(String method, URI uri, Map<String, String> headers, byte[] body, Duration timeout) {
        this.method = method;
        this.uri = uri;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
        this.body = body;
        this.timeout = timeout;
    }

    public String method() {
        return method;
    }

    public URI uri() {
        return uri;
    }

    /** Header da inviare (non modificabili). */
    public Map<String, String> headers() {
        return headers;
    }

    /** Valore di un header, senza distinguere maiuscole e minuscole; null se assente. */
    public String header(String name) {
        for (Map.Entry<String, String> e : headers.entrySet()) {
            if (e.getKey().equalsIgnoreCase(name)) {
                return e.getValue();
            }
        }
        return null;
    }

    /** Corpo, o null se la richiesta non ne ha. */
    public byte[] body() {
        return body;
    }

    /** Timeout della chiamata. */
    public Duration timeout() {
        return timeout;
    }
}
