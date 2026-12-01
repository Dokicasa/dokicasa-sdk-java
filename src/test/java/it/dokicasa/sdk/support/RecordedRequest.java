package it.dokicasa.sdk.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;
import it.dokicasa.sdk.http.TransportRequest;
import it.dokicasa.sdk.internal.Json;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Richiesta registrata dal trasporto finto. */
public final class RecordedRequest {
    public final String method;
    public final String url;
    public final String path;
    /** Query decodificata (es. "filters[foglio][]=12"). */
    public final String query;
    public final Map<String, String> headers;
    public final String rawBody;
    public final JsonNode body;

    private RecordedRequest(TransportRequest request) {
        URI uri = request.uri();
        this.method = request.method();
        this.url = uri.toString();
        this.path = uri.getRawPath();
        this.query = uri.getRawQuery() == null ? "" : URLDecoder.decode(uri.getRawQuery().replace("+", "%2B"), StandardCharsets.UTF_8);
        Map<String, String> h = new LinkedHashMap<>();
        request.headers().forEach((k, v) -> h.put(k.toLowerCase(Locale.ROOT), v));
        this.headers = h;
        this.rawBody = request.body() == null ? "" : new String(request.body(), StandardCharsets.UTF_8);
        JsonNode parsed = null;
        if (!rawBody.isEmpty()) {
            try {
                parsed = Json.decode(rawBody);
            } catch (Exception e) {
                parsed = TextNode.valueOf(rawBody);
            }
        }
        this.body = parsed;
    }

    public static RecordedRequest from(TransportRequest request) {
        return new RecordedRequest(request);
    }

    public String header(String name) {
        return headers.get(name.toLowerCase(Locale.ROOT));
    }

    /** Valore di un parametro semplice della query (decodificato), o null. */
    public String queryParam(String name) {
        for (String part : query.split("&")) {
            int eq = part.indexOf('=');
            if (eq > 0 && part.substring(0, eq).equals(name)) {
                return part.substring(eq + 1);
            }
        }
        return null;
    }
}
