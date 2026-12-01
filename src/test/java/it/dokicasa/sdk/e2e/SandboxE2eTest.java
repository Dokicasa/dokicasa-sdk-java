package it.dokicasa.sdk.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Environment;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.PollingConfig;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prove contro la sandbox vera (api-dev.dokicasa.it): dati di esempio, nessun costo.
 * Mai la produzione: l'ambiente e' fissato a sandbox. Saltate se manca la chiave.
 *
 * <pre>DOKICASA_E2E_API_KEY=... ./mvnw -B test -Dtest=SandboxE2eTest</pre>
 */
@EnabledIfEnvironmentVariable(named = "DOKICASA_E2E_API_KEY", matches = ".+")
class SandboxE2eTest {
    private DokicasaClient dk;

    @BeforeEach
    void setUp() {
        dk = DokicasaClient.builder()
                .apiKey(System.getenv("DOKICASA_E2E_API_KEY"))
                .environment(Environment.SANDBOX)
                .polling(PollingConfig.builder().intervalMs(1500).maxIntervalMs(8000).build())
                .build();
        assertEquals("https://api-dev.dokicasa.it", dk.config().baseUrl());
    }

    @Test
    void systemAndAccount() {
        assertTrue(dk.system().health().get("accepting_requests").isBoolean());
        assertTrue(dk.system().services().size() > 5);
        assertTrue(dk.system().heartbeat().get("has_sister_problems").isBoolean());
        assertTrue(dk.account().wallet().has("wallet"));
    }

    @Test
    void catastoSearchUntilTheEnd() {
        List<String> progress = new ArrayList<>();
        JsonNode res = dk.scanner().run("catasto", Params.of(
                "comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)),
                "search_catasto_type", "F"),
                ScanOptions.builder().timeoutMs(240_000).onProgress(p -> progress.add(p.status())).build());
        assertEquals("SUCCESS", res.get("status").asText());
        assertFalse(progress.isEmpty());
    }

    @Test
    void validationErrorsAreTyped() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> dk.scanner().create("visura-catasto", Params.of("comune", "Roma")));
        assertFalse(e.fields().isEmpty());
    }
}
