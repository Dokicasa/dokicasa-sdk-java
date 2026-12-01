package it.dokicasa.sdk.http;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Risposta HTTP: stato, header e corpo come stream (letto a blocchi nei download).
 * Va chiusa: la chiude l'SDK dopo averla letta.
 */
public final class TransportResponse implements Closeable {
    private final int status;
    private final Map<String, List<String>> headers;
    private final InputStream body;

    public TransportResponse(int status, Map<String, List<String>> headers, InputStream body) {
        this.status = status;
        TreeMap<String, List<String>> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (headers != null) {
            for (Map.Entry<String, List<String>> e : headers.entrySet()) {
                if (e.getKey() != null) {
                    map.put(e.getKey(), e.getValue());
                }
            }
        }
        this.headers = Collections.unmodifiableMap(map);
        this.body = body != null ? body : new ByteArrayInputStream(new byte[0]);
    }

    /** Risposta in memoria (comoda per trasporti finti e test). */
    public static TransportResponse of(int status, Map<String, String> headers, byte[] body) {
        TreeMap<String, List<String>> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (headers != null) {
            headers.forEach((k, v) -> map.put(k, Collections.singletonList(v)));
        }
        return new TransportResponse(status, map, new ByteArrayInputStream(body != null ? body : new byte[0]));
    }

    /** Risposta in memoria con corpo testuale UTF-8. */
    public static TransportResponse of(int status, Map<String, String> headers, String body) {
        return of(status, headers, body != null ? body.getBytes(StandardCharsets.UTF_8) : null);
    }

    public int status() {
        return status;
    }

    /** Header (nomi senza distinzione tra maiuscole e minuscole). */
    public Map<String, List<String>> headers() {
        return headers;
    }

    /** Valori di un header uniti da ", " (come getHeaderLine di PSR-7), o null se assente. */
    public String header(String name) {
        List<String> values = headers.get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        String line = String.join(", ", values);
        return line.isEmpty() ? null : line;
    }

    public InputStream body() {
        return body;
    }

    /** Lunghezza dichiarata (Content-Length), o null. */
    public Long contentLength() {
        String value = header("Content-Length");
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void close() throws IOException {
        body.close();
    }
}
