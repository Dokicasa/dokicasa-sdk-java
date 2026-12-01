package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcesTest extends TestBase {

    @Test
    void censusCreateAddSwitchListGet() {
        FakeTransport http = fake(r -> json(200, map("data", List.of(), "scanner_request_id", 100)));
        DokicasaClient dk = client(http, DokicasaClient.Builder::disableRetry);
        dk.census().create();
        dk.census().create("MULTI_ADDRESS");
        dk.census().addAddress(100, map("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO", "address_value", "1##Via Roma", "numero_civico", "10"));
        dk.census().switchToOwners(5);
        dk.census().list("Roma", 2);
        dk.census().get(5);

        assertEquals("POST", http.call(0).method);
        assertEquals("/api/scanner/bulk-list-addresses", http.call(0).path);
        assertEquals("{}", http.call(0).rawBody);
        assertEquals(node(map("search_mode", "MULTI_ADDRESS")), http.call(1).body);
        assertEquals("/api/scanner/list-addresses", http.call(2).path);
        assertEquals(100, dig(http.call(2).body, "scanner_request_parent_id").asInt());
        assertEquals("F", dig(http.call(2).body, "search_catasto_type").asText());
        assertEquals("PATCH", http.call(3).method);
        assertEquals("/api/scanner-request/5", http.call(3).path);
        assertEquals(node(map("search_mode", "PROPERTY_OWNERS")), http.call(3).body);
        assertEquals("page=2&filter[text]=Roma", http.call(4).query);
        assertEquals("GET", http.call(5).method);
        assertEquals("/api/bulk-list-addresses/5", http.call(5).path);
    }

    @Test
    void censusListWithoutTextSendsNoFilter() {
        FakeTransport http = fake(r -> json(200, map("data", List.of())));
        client(http).census().list();
        client(http).census().list("", 3);
        assertEquals("", http.call(0).query);
        assertEquals("page=3", http.call(1).query);
    }

    @Test
    void censusAddAddressKeepsParentAndCatastoType() {
        FakeTransport http = fake(r -> json(200, map("scanner_request_id", 1)));
        client(http).census().addAddress(100, map("scanner_request_parent_id", 999, "search_catasto_type", "T", "address_value", "x"));
        assertEquals(100, dig(http.last().body, "scanner_request_parent_id").asInt());
        assertEquals("F", dig(http.last().body, "search_catasto_type").asText());
    }

    @Test
    void censusFindAddressesAndWait() {
        FakeTransport http = fake(r -> r.method.equals("POST")
                ? json(201, map("scanner_request_id", 9, "status", "ENQUEUED"))
                : json(200, map("id", 9, "status", "SUCCESS", "percentage", 100, "result", map("addresses", map("1##Via Roma", "VIA ROMA")))));
        DokicasaClient dk = client(http);
        JsonNode r = dk.census().findAddresses(map("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO"));
        assertEquals(node(map("1##Via Roma", "VIA ROMA")), dig(r, "result", "addresses"));
        assertEquals(node(map("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO", "search_catasto_type", "F")), http.call(0).body);
        assertEquals("SUCCESS", dk.census().waitFor(9).get("status").asText());
    }

    static Stream<Arguments> monitorings() {
        return Stream.of(
                Arguments.of("ids", (Consumer<DokicasaClient>) dk -> dk.monitorings().ids(), "GET", "/api/users/me/monitorings-ids", null),
                Arguments.of("get", (Consumer<DokicasaClient>) dk -> dk.monitorings().get(3), "GET", "/api/user-monitorings/3", null),
                Arguments.of("delete", (Consumer<DokicasaClient>) dk -> dk.monitorings().delete(3), "DELETE", "/api/user-monitorings/3", null),
                Arguments.of("renew", (Consumer<DokicasaClient>) dk -> dk.monitorings().renew(3), "POST", "/api/user-monitorings/3/renew", "{}"),
                Arguments.of("setNote", (Consumer<DokicasaClient>) dk -> dk.monitorings().setNote(3, "Cliente"), "PATCH", "/api/user-monitorings/3/note", "{\"note\":\"Cliente\"}"),
                Arguments.of("setWebhook", (Consumer<DokicasaClient>) dk -> dk.monitorings().setWebhook(3, "https://x.it/h"), "PATCH", "/api/user-monitorings/3/webhook", "{\"webhook_url\":\"https://x.it/h\"}"),
                Arguments.of("setWebhook null", (Consumer<DokicasaClient>) dk -> dk.monitorings().setWebhook(3, null), "PATCH", "/api/user-monitorings/3/webhook", "{\"webhook_url\":null}"),
                Arguments.of("reactivateAll", (Consumer<DokicasaClient>) dk -> dk.monitorings().reactivateAll(), "POST", "/api/users/me/user-monitorings/reactivate-all", "{}"),
                Arguments.of("fromCatasto", (Consumer<DokicasaClient>) dk -> dk.monitorings().fromCatasto(map("foglio", "1", "particella", "2", "comune", "Roma", "provincia", "RM")),
                        "POST", "/api/monitoring/from-catasto", "{\"foglio\":\"1\",\"particella\":\"2\",\"comune\":\"Roma\",\"provincia\":\"RM\"}"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("monitorings")
    void everyMonitoringEndpoint(String name, Consumer<DokicasaClient> call, String method, String path, String body) {
        FakeTransport http = fake(r -> json(200, map()));
        call.accept(client(http, DokicasaClient.Builder::disableRetry));
        assertEquals(method, http.last().method);
        assertEquals(path, http.last().path);
        if (body != null) {
            assertEquals(body, http.last().rawBody);
        }
    }

    @Test
    void monitoringListFiltersAsFilterBrackets() {
        FakeTransport http = fake(r -> json(200, map("data", List.of())));
        client(http).monitorings().list(map("page", 3, "sort_ends_at", "asc", "status", "ACTIVE", "change_owner", true));
        assertEquals("page=3&sort_ends_at=asc&filter[status]=ACTIVE&filter[change_owner]=1", http.last().query);

        client(http).monitorings().list(map("page", 2, "type", "SOGGETTO", "text", "Rossi"));
        assertEquals("page=2&filter[type]=SOGGETTO&filter[text]=Rossi", http.last().query);

        client(http).monitorings().list();
        assertEquals("", http.last().query);
    }

    static Stream<Arguments> reads() {
        return Stream.of(
                Arguments.of("wallet", (Consumer<DokicasaClient>) dk -> dk.account().wallet(), "/api/users/me/wallet"),
                Arguments.of("credits", (Consumer<DokicasaClient>) dk -> dk.account().credits(), "/api/users/me/credits"),
                Arguments.of("overview", (Consumer<DokicasaClient>) dk -> dk.account().overview(), "/api/users/me/overview"),
                Arguments.of("health", (Consumer<DokicasaClient>) dk -> dk.system().health(), "/api/scanner/health"),
                Arguments.of("heartbeat", (Consumer<DokicasaClient>) dk -> dk.system().heartbeat(), "/api/sister-heartbeat"),
                Arguments.of("services", (Consumer<DokicasaClient>) dk -> dk.system().services(), "/api/list-services"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reads")
    void accountAndSystemReads(String name, Consumer<DokicasaClient> call, String path) {
        FakeTransport http = fake(r -> json(200, map()));
        call.accept(client(http));
        assertEquals("GET", http.last().method);
        assertEquals(path, http.last().path);
    }

    @Test
    void walletTransactionsArePaginated() {
        FakeTransport http = fake(r -> json(200, map("data", List.of())));
        client(http).account().walletTransactions(map("page", 2, "per_page", 50));
        assertEquals("/api/users/me/wallet-transactions", http.last().path);
        assertEquals("page=2&per_page=50", http.last().query);
    }

    @Test
    void isMarketScannerDisabledReadsTheFlag() {
        assertTrue(client(fake(r -> json(200, map("market_scanner_disabled", true)))).system().isMarketScannerDisabled());
        assertTrue(client(fake(r -> json(200, map("market_scanner_disabled", 1)))).system().isMarketScannerDisabled());
        assertFalse(client(fake(r -> json(200, map()))).system().isMarketScannerDisabled());
        assertFalse(client(fake(r -> json(200, map("market_scanner_disabled", false)))).system().isMarketScannerDisabled());
    }

    @Test
    void actingUserHeaderOnEveryCallAndAsLeavesTheOriginalAlone() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http);
        dk.as(Map.of("source", "wikicasa", "id", 98765)).account().wallet();
        dk.account().wallet();
        dk.as("email:x@y.it").scanner().status(1);
        dk.as(ActingUser.of("wikicasa", 1)).account().wallet();
        assertEquals("wikicasa:98765", http.call(0).header("X-Dokicasa-User"));
        assertNull(http.call(1).header("X-Dokicasa-User"));
        assertEquals("email:x@y.it", http.call(2).header("X-Dokicasa-User"));
        assertEquals("wikicasa:1", http.call(3).header("X-Dokicasa-User"));

        client(http, b -> b.actingUser(Map.of("email", "a@b.it")).actingUserHeader("X-Partner-User")).account().wallet();
        assertEquals("email:a@b.it", http.last().header("X-Partner-User"));
        assertNull(http.last().header("X-Dokicasa-User"));
    }

    @Test
    void asReplacesAPreviousActingUserAndKeepsTheApiKey() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http, b -> b.actingUser("wikicasa:1"));
        dk.as("wikicasa:2").account().wallet();
        assertEquals("wikicasa:2", http.last().header("X-Dokicasa-User"));
        assertEquals("Bearer tok", http.last().header("Authorization"));
    }

    @Test
    void downloadDocumentWithoutPdfPathExplainsWhatIsMissing() {
        DokicasaException e = assertThrows(DokicasaException.class, () -> client(fake(r -> json(200, map())))
                .scanner().downloadDocument(node(map("id", 1, "status", "SUCCESS", "result", map()))));
        assertTrue(e.getMessage().contains("pdf_path"));
        assertEquals("NO_DOCUMENT", e.getErrorCode());
    }
}
