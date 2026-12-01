package it.dokicasa.sdk.support;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.RetryConfig;
import it.dokicasa.sdk.http.TransportResponse;
import it.dokicasa.sdk.internal.Json;
import org.junit.jupiter.api.BeforeEach;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Base dei test: trasporto finto, tempo finto, ritentativi veloci.
 */
public abstract class TestBase {
    protected FakeClock clock;

    @BeforeEach
    void setUpClock() {
        clock = new FakeClock();
    }

    /** Risposta JSON; body null = corpo vuoto. headers: coppie nome, valore. */
    protected static TransportResponse json(int status, Object body, String... headers) {
        Map<String, String> h = new LinkedHashMap<>();
        h.put("Content-Type", "application/json");
        for (int i = 0; i + 1 < headers.length; i += 2) {
            h.put(headers[i], headers[i + 1]);
        }
        return TransportResponse.of(status, h, body == null ? "" : Json.encode(body));
    }

    /** Risposta testuale con il Content-Type indicato (null = nessuno). */
    protected static TransportResponse text(int status, String contentType, String body) {
        Map<String, String> h = new LinkedHashMap<>();
        if (contentType != null) {
            h.put("Content-Type", contentType);
        }
        return TransportResponse.of(status, h, body);
    }

    protected static FakeTransport fake(FakeTransport.Handler handler) {
        return new FakeTransport(handler);
    }

    protected static Params map(Object... kv) {
        return Params.of(kv);
    }

    protected static JsonNode node(Object value) {
        return Json.toTree(value);
    }

    /** Builder di prova (senza build) per i casi che devono controllare la costruzione. */
    protected DokicasaClient.Builder builder(FakeTransport http) {
        return DokicasaClient.builder()
                .apiKey("tok")
                .transport(http)
                .retry(RetryConfig.builder().maxRetries(3).baseDelayMs(1).maxDelayMs(5).build())
                .sleeper(ms -> clock.sleep(ms))
                .clock(() -> clock.now());
    }

    protected DokicasaClient client(FakeTransport http) {
        return builder(http).build();
    }

    protected DokicasaClient client(FakeTransport http, Consumer<DokicasaClient.Builder> extra) {
        DokicasaClient.Builder b = builder(http);
        extra.accept(b);
        return b.build();
    }

    /** Valore annidato: dig(node, "result", "pdf_path"); null se manca. */
    protected static JsonNode dig(JsonNode data, Object... keys) {
        JsonNode current = data;
        for (Object key : keys) {
            if (current == null) {
                return null;
            }
            current = key instanceof Integer ? current.get((Integer) key) : current.get((String) key);
        }
        return current;
    }
}
