package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.RecordedRequest;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnersLookupTest extends TestBase {
    private static final Params ADDRESS = Params.of("comune", "Roma", "provincia", "RM", "address_value", "VIA ROMA", "numero_civico", "10");

    private static final Params DONE = Params.of("status", "DONE", "units_total", 19, "done", 15, "reused", 3, "failed", 1,
            "running", 0, "max_units", 50, "error", null, "completed_at", "2026-12-01T15:02:11+01:00");

    /**
     * Server finto: la ricerca va a SUCCESS dopo scanSteps controlli di stato; la richiesta
     * completa porta, a ogni lettura, il successivo owners_lookup di owners (poi resta
     * sull'ultimo). Con owners = null la richiesta non ha owners_lookup (ricerca senza with_owners).
     */
    private static FakeTransport ownersServer(List<Params> owners, int scanSteps) {
        AtomicInteger s = new AtomicInteger();
        AtomicInteger g = new AtomicInteger();
        return fake(req -> {
            if (req.method.equals("POST")) {
                return json(201, map("status", "ENQUEUED", "scanner_request_id", 42));
            }
            if (req.path.equals("/api/scanner-request/42/status")) {
                return json(200, s.incrementAndGet() >= scanSteps
                        ? map("id", 42, "status", "SUCCESS", "percentage", 100)
                        : map("id", 42, "status", "SCANNING", "percentage", 50));
            }
            if (req.path.equals("/api/scanner-request/42")) {
                Params request = map("id", 42, "status", "SUCCESS", "percentage", 100);
                if (owners != null) {
                    request.put("owners_lookup", owners.get(Math.min(g.getAndIncrement(), owners.size() - 1)));
                }
                return json(200, request);
            }
            return json(404, map("message", "not found"));
        });
    }

    private static FakeTransport ownersServer(List<Params> owners) {
        return ownersServer(owners, 2);
    }

    private static List<String> methods(FakeTransport http) {
        return http.calls.stream().map(c -> c.method).collect(Collectors.toList());
    }

    @Test
    void paramsAreSentAsIs() {
        FakeTransport http = ownersServer(List.of(DONE));
        DokicasaClient dk = client(http);
        dk.scanner().run(ScanType.LIST_ADDRESSES, ADDRESS.merge(map("with_owners", true, "owners_max_units", 120)));
        dk.scanner().create("catasto", map("comune", "Roma", "foglio", "1", "particella", "2", "with_owners", true));

        List<RecordedRequest> posts = http.byMethod("POST");
        assertEquals("/api/scanner/list-addresses", posts.get(0).path);
        assertTrue(dig(posts.get(0).body, "with_owners").asBoolean());
        assertEquals(120, dig(posts.get(0).body, "owners_max_units").asInt());
        assertEquals("/api/scanner/catasto", posts.get(1).path);
        assertTrue(dig(posts.get(1).body, "with_owners").asBoolean());
    }

    @Test
    void waitContinuesAfterSuccessUntilDone() {
        FakeTransport http = ownersServer(List.of(map("status", "PENDING"), map("status", "RUNNING", "done", 4, "running", 15),
                map("status", "RUNNING", "done", 4, "running", 15), DONE));
        List<String> progress = new ArrayList<>();
        JsonNode res = client(http).scanner().run("list-addresses", ADDRESS.merge(map("with_owners", true)),
                ScanOptions.builder().onProgress(p -> {
                    JsonNode s = p.ownersLookup() == null ? null : p.ownersLookup().get("status");
                    progress.add(p.status() + (s != null ? "/" + s.asText() : ""));
                }).build());

        assertEquals("DONE", dig(res, "owners_lookup", "status").asText());
        // stati uguali consecutivi non si ripetono, neanche per i proprietari
        assertEquals(List.of("SCANNING", "SUCCESS", "SUCCESS/RUNNING", "SUCCESS/DONE"), progress);
        // stesso polling che rallenta: 2 s (scansione), poi 3, 4.5, 6.75 s per i proprietari
        assertEquals(List.of(2000L, 3000L, 4500L, 6750L), clock.sleeps);

        OwnersLookup owners = client(http).scanner().ownersLookup(res).orElseThrow();
        assertTrue(owners.isDone());
        assertEquals(Arrays.asList(19, 15, 3, 1, 0, 50),
                Arrays.asList(owners.unitsTotal(), owners.done(), owners.reused(), owners.failed(), owners.running(), owners.maxUnits()));
        assertEquals("2026-12-01T15:02:11+01:00", owners.completedAt());
        assertEquals(OwnersLookupStatus.DONE, owners.statusEnum());
        assertNull(owners.error());
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOO_MANY_UNITS", "INSUFFICIENT_FUNDS", "NO_UNITS"})
    void waitStopsOnTheOtherFinalStatusesWithoutThrowing(String status) {
        String error = status.equals("NO_UNITS") ? null : "motivo";
        FakeTransport http = ownersServer(List.of(map("status", "PENDING"), map("status", status, "error", error)));
        JsonNode res = client(http).scanner().waitFor(42);

        assertEquals("SUCCESS", res.get("status").asText());
        OwnersLookup owners = OwnersLookup.from(res).orElseThrow();
        assertTrue(owners.isFinal());
        assertFalse(owners.isDone());
        assertEquals(status, owners.status());
        assertEquals(error, owners.error());
        assertEquals(!status.equals("NO_UNITS"), owners.isRejected());
        // una lettura a SUCCESS (PENDING), una con lo stato finale, poi basta
        assertEquals(2, http.calls.stream().filter(c -> c.path.equals("/api/scanner-request/42")).count());
    }

    @Test
    void waitForOwnersFalseResolvesAtSuccess() {
        FakeTransport http = ownersServer(List.of(map("status", "PENDING"), DONE));
        JsonNode res = client(http).scanner().run("list-addresses", ADDRESS.merge(map("with_owners", true)),
                ScanOptions.builder().waitForOwners(false).build());
        assertEquals("PENDING", dig(res, "owners_lookup", "status").asText());
        assertEquals(List.of(2000L), clock.sleeps);
    }

    @Test
    void nothingChangesWithoutWithOwners() {
        FakeTransport http = ownersServer(null);
        JsonNode res = client(http).scanner().run("list-addresses", ADDRESS);
        assertEquals(node(map("id", 42, "status", "SUCCESS", "percentage", 100)), res);
        assertTrue(client(http).scanner().ownersLookup(res).isEmpty());
        // POST, 2 controlli di stato, 1 lettura della richiesta: come prima
        assertEquals(List.of("POST", "GET", "GET", "GET"), methods(http));
        assertEquals(List.of(2000L), clock.sleeps);
    }

    @Test
    void withOwnersInTheFirstPhaseWithoutOwnersLookupReturnsAtSuccess() {
        // list-addresses senza address_value: il server non mette owners_lookup
        FakeTransport http = ownersServer(null);
        JsonNode res = client(http).scanner().run("list-addresses", map("comune", "Roma", "provincia", "RM", "indirizzo", "Via Roma", "with_owners", true));
        assertEquals("SUCCESS", res.get("status").asText());
        assertFalse(res.has("owners_lookup"));
        assertEquals(List.of("POST", "GET", "GET", "GET"), methods(http));
        assertEquals(List.of(2000L), clock.sleeps);
    }

    @Test
    void alreadyFinalOwnersLookupReturnsImmediately() {
        FakeTransport http = ownersServer(List.of(DONE));
        JsonNode res = client(http).scanner().waitFor(42);
        assertEquals("DONE", dig(res, "owners_lookup", "status").asText());
        assertEquals(1, http.calls.stream().filter(c -> c.path.equals("/api/scanner-request/42")).count());
    }

    @Test
    void timeoutWhileOwnersAreRunning() {
        FakeTransport http = ownersServer(List.of(map("status", "RUNNING", "done", 1)));
        TimeoutException e = assertThrows(TimeoutException.class, () -> client(http).scanner().waitFor(42, ScanOptions.builder().timeoutMs(30_000).build()));
        assertEquals("TIMEOUT", e.getErrorCode());
        assertTrue(e.getMessage().contains("proprietari"));
        assertTrue(e.getMessage().contains("#42"));
        assertEquals(30_000L, clock.elapsed());
    }

    @Test
    void transientErrorsWhileWaitingForOwnersAreTolerated() {
        AtomicInteger g = new AtomicInteger();
        FakeTransport http = fake(req -> {
            if (req.path.endsWith("/status")) {
                return json(200, map("id", 42, "status", "SUCCESS", "percentage", 100));
            }
            int n = g.incrementAndGet();
            if (n == 1) {
                return json(200, map("id", 42, "status", "SUCCESS", "owners_lookup", map("status", "PENDING")));
            }
            if (n == 2) {
                return json(503, map("message", "riavvio"));
            }
            return json(200, map("id", 42, "status", "SUCCESS", "owners_lookup", DONE));
        });
        JsonNode res = client(http, DokicasaClient.Builder::disableRetry).scanner().waitFor(42);
        assertEquals("DONE", dig(res, "owners_lookup", "status").asText());
    }

    @Test
    void unitsWithOwnersAndOwnersOf() {
        FakeTransport http = fake(req -> {
            int page = req.queryParam("page") == null ? 1 : Integer.parseInt(req.queryParam("page"));
            List<Params> rows = page == 1
                    ? List.of(map("id", 1, "immobile", map("id", 10, "soggetti", List.of(map("id", 100, "nome", "MARIO ROSSI"), map("id", 101, "nome", "ANNA BIANCHI")))))
                    : List.of(map("id", 2, "immobile", map("id", 20)));
            return json(200, map("data", rows, "current_page", page, "last_page", 2, "total", 2, "owners_lookup", DONE));
        });
        DokicasaClient dk = client(http);

        List<UnitWithOwners> units = new ArrayList<>();
        dk.scanner().unitsWithOwners(42).forEach(units::add);
        assertEquals(2, units.size());
        assertEquals(List.of("MARIO ROSSI", "ANNA BIANCHI"), units.get(0).owners().stream().map(o -> o.get("nome").asText()).collect(Collectors.toList()));
        assertTrue(units.get(1).owners().isEmpty());
        assertEquals(2, units.get(1).unit().get("id").asInt());

        // dalla pagina dei risultati si legge owners_lookup al primo livello
        assertTrue(dk.scanner().ownersLookup(dk.scanner().results(42)).map(OwnersLookup::isDone).orElse(false));
        // ownersOf accetta anche l'immobile stesso
        assertEquals(1, dk.scanner().ownersOf(node(map("soggetti", List.of(map("id", 1))))).size());
        assertTrue(dk.scanner().ownersOf(node(map())).isEmpty());
        assertTrue(dk.scanner().ownersOf(null).isEmpty());
    }

    @Test
    void webhookLegacyShape() {
        JsonNode payload = node(map("scanner_request", map("id", 42, "status", "SUCCESS")));
        assertEquals(Webhook.EVENT_SCANNER_COMPLETED, Webhook.eventType(payload).orElseThrow());
        assertFalse(Webhook.expectsOwnersWebhook(payload));
        assertFalse(Webhook.isOwnersLookupCompleted(payload));
        assertTrue(Webhook.ownersLookup(payload).isEmpty());
        assertEquals(42, Webhook.scannerRequest(payload).orElseThrow().get("id").asInt());
        assertTrue(Webhook.eventType(node(map("foo", "bar"))).isEmpty());
    }

    @Test
    void webhookFirstShapeWithOwners() {
        Params payload = map(
                "event", "scanner_completed",
                "scanner_request", map("id", 123, "status", "SUCCESS", "owners_lookup", map("status", "PENDING")),
                "next_webhook", map("event", "owners_lookup_completed", "message", "...",
                        "status_url", "https://api.dokicasa.it/api/scanner-request/123",
                        "results_url", "https://api.dokicasa.it/api/scanner-request/123/results"));
        assertEquals(Webhook.EVENT_SCANNER_COMPLETED, Webhook.eventType(node(payload)).orElseThrow());
        assertTrue(Webhook.expectsOwnersWebhook(node(payload)));
        assertFalse(Webhook.isOwnersLookupCompleted(node(payload)));
        assertEquals(OwnersLookup.PENDING, Webhook.ownersLookup(node(payload)).orElseThrow().status());

        // anche senza next_webhook basta owners_lookup non finale
        payload.remove("next_webhook");
        assertTrue(Webhook.expectsOwnersWebhook(node(payload)));
    }

    @Test
    void webhookSecondShapeOwnersCompleted() {
        JsonNode payload = node(map(
                "event", "owners_lookup_completed",
                "scanner_request", map("id", 123, "status", "SUCCESS", "owners_lookup", DONE),
                "message", "Proprietari pronti: ...",
                "results_url", "https://api.dokicasa.it/api/scanner-request/123/results"));
        assertEquals(Webhook.EVENT_OWNERS_LOOKUP_COMPLETED, Webhook.eventType(payload).orElseThrow());
        assertTrue(Webhook.isOwnersLookupCompleted(payload));
        assertFalse(Webhook.expectsOwnersWebhook(payload));
        assertEquals(15, Webhook.ownersLookup(payload).orElseThrow().done());
    }

    @Test
    void webhookParseKeepsVerificationUnchanged() {
        String body = "{\"event\":\"owners_lookup_completed\",\"scanner_request\":{\"id\":123,\"owners_lookup\":{\"status\":\"DONE\"}}}";
        JsonNode event = Webhook.parse(body, Webhook.sign(body, "k"), "k");
        assertTrue(Webhook.isOwnersLookupCompleted(event));
    }

    @Test
    void ownersLookupFromAcceptsTheBareBlock() {
        assertEquals("RUNNING", OwnersLookup.from(node(map("status", "RUNNING", "done", 2))).orElseThrow().status());
        assertFalse(OwnersLookup.fromJson(node(map("status", "RUNNING"))).isFinal());
        assertTrue(OwnersLookup.from(node(map("id", 1, "status", "SUCCESS"))).isEmpty());
        assertTrue(OwnersLookup.from(null).isEmpty());
        assertTrue(OwnersLookupStatus.isFinalStatus("NO_UNITS"));
        assertTrue(OwnersLookupStatus.isFinalStatus(OwnersLookupStatus.DONE));
        assertFalse(OwnersLookupStatus.PENDING.isFinal());
        assertFalse(OwnersLookupStatus.isFinalStatus(null));
    }

    @Test
    void ownersLookupDefaultsAndNumericStrings() {
        OwnersLookup owners = OwnersLookup.fromJson(node(map("units_total", "7", "error", "", "future_field", true)));
        assertEquals(OwnersLookup.PENDING, owners.status());
        assertEquals(7, owners.unitsTotal());
        assertNull(owners.error());
        assertTrue(owners.toJson().get("future_field").asBoolean());
        assertNull(OwnersLookup.fromJson(node(map("status", "NEW_STATUS"))).statusEnum());
        assertEquals(100, OwnersLookup.DEFAULT_MAX_UNITS);
        assertEquals(200, OwnersLookup.MAX_UNITS_LIMIT);
    }
}
