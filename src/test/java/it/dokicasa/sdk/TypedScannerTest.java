package it.dokicasa.sdk;

import it.dokicasa.sdk.exception.InvalidRequestException;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import it.dokicasa.sdk.scanner.model.ScanCreated;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.model.Unit;
import it.dokicasa.sdk.scanner.request.Catasto;
import it.dokicasa.sdk.scanner.request.VisuraCatasto;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Le richieste tipizzate e i modelli passati per ScannerResource, con un server finto. */
class TypedScannerTest extends TestBase {

    @Test
    void runConUnaRichiestaTipizzata() {
        AtomicInteger polls = new AtomicInteger();
        FakeTransport http = fake(req -> {
            if (req.method.equals("POST")) {
                return json(201, map("status", "ENQUEUED", "scanner_request_id", 42, "type", "VISURA-CATASTO"));
            }
            if (req.path.equals("/api/scanner-request/42/status")) {
                return json(200, map("id", 42, "status", polls.getAndIncrement() < 1 ? "SCANNING" : "SUCCESS", "percentage", 50));
            }
            return json(200, map("id", 42, "type", "VISURA-CATASTO", "status", "SUCCESS", "result", map("pdf_path", "https://api.dokicasa.it/api/visure/x")));
        });
        List<String> progress = new ArrayList<>();

        ScannerRequest visura = client(http).scanner().run(
                VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").tipoVisura(TipoVisura.ANALITICA).build(),
                ScanOptions.builder().onProgress(p -> progress.add(p.status())).build());

        assertTrue(visura.isSuccessful());
        assertEquals("https://api.dokicasa.it/api/visure/x", visura.pdfUrl());
        assertEquals("/api/scanner/visura-catasto", http.call(0).path);
        assertEquals(node(map("comune", "Roma", "provincia", "RM", "foglio", "123", "particella", "45", "tipo_visura", "ANALITICA")), http.call(0).body);
        assertTrue(progress.contains("SCANNING"));
    }

    @Test
    void createEWaitFor() {
        FakeTransport http = fake(req -> {
            if (req.method.equals("POST")) {
                return json(201, map("status", "ENQUEUED", "scanner_request_id", 9, "type", "CATASTO"));
            }
            if (req.path.endsWith("/status")) {
                return json(200, map("id", 9, "status", "SUCCESS", "percentage", 98));
            }
            return json(200, map("id", 9, "type", "CATASTO", "status", "SUCCESS", "result", map("has_soppressi", false, "immobili", List.of())));
        });
        var scanner = client(http).scanner();

        ScanCreated created = scanner.create(Catasto.builder().comune("Roma").foglio("1").particella("2").searchCatastoType(CatastoType.FABBRICATI).build());
        assertEquals(9L, created.id());
        assertEquals(9L, scanner.waitFor(created).id());
        assertEquals(9L, scanner.find(9).id());
    }

    @Test
    void unaRichiestaNonValidaNonParte() {
        FakeTransport http = fake(req -> json(201, map()));

        assertThrows(InvalidRequestException.class, () -> client(http).scanner().run(
                VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("x").tipoVisura(TipoVisura.ANALITICA).build()));
        assertEquals(List.of(), http.byMethod("POST"));
    }

    @Test
    void unitsDalRisultatoInSandbox() {
        FakeTransport http = fake(req -> json(200, map("id", 5, "type", "CATASTO", "status", "SUCCESS", "result", map("immobili", List.of(
                map("foglio", "1", "particella", "2", "subalterno", "1", "rendita", "100,00"),
                map("foglio", "1", "particella", "2", "subalterno", "2", "rendita", "200,00"))))));

        List<Unit> units = new ArrayList<>();
        client(http).scanner().units(5).forEach(units::add);

        assertEquals(2, units.size());
        assertEquals("200.00", units.get(1).rendita().toPlainString());
        assertEquals(2, http.byMethod("GET").size(), "/results vuoto: si usano le unita' del risultato");
    }

    @Test
    void unitsPaginaPerPaginaInProduzione() {
        FakeTransport http = fake(req -> {
            if (req.path.endsWith("/results")) {
                boolean second = "2".equals(req.queryParam("page"));
                return json(200, map("current_page", second ? 2 : 1, "last_page", 2,
                        "data", List.of(map("foglio", "1", "particella", "2", "subalterno", second ? "2" : "1", "rendita", 10.5))));
            }
            return json(200, map("id", 6, "type", "LIST-ADDRESSES", "status", "SUCCESS", "result", map("has_soppressi", false, "immobili", List.of())));
        });

        List<String> subs = new ArrayList<>();
        client(http).scanner().units(6).forEach(u -> subs.add(u.subalterno()));

        assertEquals(List.of("1", "2"), subs);
    }

    @Test
    void downloadAccettaIlModello() {
        FakeTransport http = fake(req -> text(200, "application/pdf", "%PDF-1.4 prova"));
        ScannerRequest request = ScannerRequest.of(node(map("id", 1, "status", "SUCCESS", "result", map("pdf_path", "https://api.dokicasa.it/api/visure/x"))));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        client(http).scanner().downloadDocument(request, out);

        assertEquals("%PDF-1.4 prova", out.toString(StandardCharsets.UTF_8));
        assertEquals("/api/visure/x", http.last().path);
    }

    @Test
    void unitsPreferisceResultsCheHaIProprietari() {
        FakeTransport http = fake(req -> req.path.endsWith("/results")
                ? json(200, map("current_page", 1, "last_page", 1, "data", List.of(map("subalterno", "1", "immobile", map("soggetti",
                        List.of(map("denominazione", "MARIO ROSSI", "nome", "MARIO", "pivot", map("quota", "1/1"))))))))
                : json(200, map()));
        ScannerRequest request = ScannerRequest.of(node(map("id", 8, "status", "SUCCESS", "result", map("immobili", List.of(map("subalterno", "1"))))));

        List<Unit> units = new ArrayList<>();
        client(http).scanner().units(request).forEach(units::add);

        assertEquals(1, units.size());
        assertEquals("1/1", units.get(0).owners().get(0).quota(), "i proprietari arrivano da /results");
        assertEquals("MARIO ROSSI", units.get(0).owners().get(0).nomeCognome());
    }
}
