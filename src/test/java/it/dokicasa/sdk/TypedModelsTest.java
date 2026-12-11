package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.internal.Json;
import it.dokicasa.sdk.scanner.enums.AttoStage;
import it.dokicasa.sdk.scanner.enums.AttoUnitStatus;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.enums.NotaStatus;
import it.dokicasa.sdk.scanner.model.Atto;
import it.dokicasa.sdk.scanner.model.AttoCompravendutoResult;
import it.dokicasa.sdk.scanner.model.AttoUnit;
import it.dokicasa.sdk.scanner.model.Company;
import it.dokicasa.sdk.scanner.model.Owner;
import it.dokicasa.sdk.scanner.model.Person;
import it.dokicasa.sdk.scanner.model.ScanCreated;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.model.Unit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypedModelsTest {

    private static JsonNode parse(String text) {
        try {
            return Json.decode(text);
        } catch (java.io.IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static JsonNode json(Object... kv) {
        return Json.toTree(Params.of(kv));
    }

    @Test
    void unaVisuraFinita() {
        ScannerRequest req = ScannerRequest.of(json("id", 42, "type", "VISURA-CATASTO", "status", "SUCCESS", "percentage", 98,
                "created_at", "2026-12-01T10:00:00.000000Z", "finished_at", "2026-12-01T10:00:27.000000Z",
                "result", Params.of("request_id", "abc", "pdf_path", "https://api.dokicasa.it/api/visure/abc", "is_nota_negativa", false),
                "campo_futuro", "x"));

        assertEquals(42L, req.id());
        assertEquals(ScanType.VISURA_CATASTO, req.scanType());
        assertEquals(ScannerRequestStatus.SUCCESS, req.status());
        assertTrue(req.isSuccessful());
        assertTrue(req.isFinal());
        assertFalse(req.isNegative());
        assertEquals("https://api.dokicasa.it/api/visure/abc", req.pdfUrl());
        assertEquals(Duration.ofSeconds(27), Duration.between(req.createdAt(), req.finishedAt()));
        assertEquals("x", req.get("campo_futuro").asText(), "i campi nuovi dell'API restano leggibili");
        assertEquals("abc", req.get("result.request_id").asText());
        assertEquals(new BigDecimal("98"), req.percentage());
    }

    @Test
    void leDateSqlSonoOraDiRoma() {
        ScannerRequest req = ScannerRequest.of(json("created_at", "2026-12-01 10:00:00"));
        assertEquals("2026-12-01T10:00+01:00", req.createdAt().toString());
    }

    @Test
    void unIspezioneConEsitoNegativo() {
        ScannerRequest req = ScannerRequest.of(json("id", 1, "status", "SUCCESS", "result", Params.of("pdf_path", null, "is_nota_negativa", true)));

        assertTrue(req.isNegative());
        assertNull(req.pdfUrl());
    }

    @Test
    void gliStatiSconosciutiNonRompono() {
        ScannerRequest req = ScannerRequest.of(json("id", 1, "type", "TIPO-NUOVO", "status", "STATO_NUOVO"));

        assertNull(req.status());
        assertNull(req.scanType());
        assertFalse(req.isFinal());
        assertEquals(List.of(), req.owners());
        assertNull(req.pdf());
    }

    @Test
    void taxDataTornaColSuoTipo() {
        assertEquals(ScanType.TAX_DATA, ScannerRequest.of(json("type", "FISCAL_CODE")).scanType());
        assertEquals(ScanType.TAX_DATA, ScannerRequest.of(json("type", "VAT_CODE")).scanType());
    }

    @Test
    void intestatari() {
        Owner owner = ScannerRequest.of(json("result", Params.of("intestatari", List.of(
                Params.of("nome_cognome", "MARIO ROSSI", "codice_fiscale", "RSSMRA80A01H501U", "quota", "1/2", "titolarita", "Proprieta'"))))).owners().get(0);

        assertEquals("MARIO ROSSI", owner.nomeCognome());
        assertEquals("1/2", owner.quota());
        assertNull(owner.dataNascita());
    }

    @Test
    void personeEAziende() {
        Person person = ScannerRequest.of(json("result", Params.of("anagrafiche", List.of(
                Params.of("nome", "MARIO", "cognome", "ROSSI", "data_di_nascita", "01/01/1980", "luogo_di_nascita", "ROMA", "value", "1#X"))))).people().get(0);
        assertEquals("01/01/1980", person.dataNascita(), "search-fiscal-code scrive data_di_nascita");
        assertEquals("ROMA", person.luogoNascita());
        assertEquals("1#X", person.value());

        Company company = ScannerRequest.of(json("result", Params.of("anagrafiche", List.of(Params.of("denominazione", "DOKIDOC SRL", "sede", "ROMA"))))).companies().get(0);
        assertEquals("DOKIDOC SRL", company.denominazione());
    }

    @Test
    void ricercheInPiuPassi() {
        ScannerRequest omonimi = ScannerRequest.of(json("result", Params.of("needs_selection", true,
                "omonimi", List.of(Params.of("value", " 3#ROSSI#MARIO ", "cognome", "ROSSI", "nome", "MARIO")))));
        assertTrue(omonimi.needsSelection());
        assertEquals(" 3#ROSSI#MARIO ", omonimi.choices().get(0).value(), "il value torna identico");
        assertEquals("ROSSI", omonimi.choices().get(0).cognome());

        ScannerRequest vie = ScannerRequest.of(json("result", Params.of("addresses", Params.of("53766##VIA DEI PESCATORI", "VIA DEI PESCATORI"))));
        assertEquals(Map.of("53766##VIA DEI PESCATORI", "VIA DEI PESCATORI"), vie.addresses());
        assertFalse(vie.needsSelection());
    }

    @Test
    void leUnitaInSandboxEInProduzioneSiLeggonoUguali() {
        Unit sandbox = Unit.of(json("foglio", "368", "particella", "435", "subalterno", "5", "rendita", "1.239,50", "catasto", "F", "partita", "",
                "intestatari", List.of(Params.of("nome_cognome", "MARIO ROSSI", "quota", "1/1"))));
        Unit prod = Unit.of(json("foglio", "368", "particella", "435", "subalterno", "5", "rendita", 1239.5, "catasto", "F", "partita", "soppressa",
                "immobile", Params.of("soggetti", List.of(Params.of("nome", "MARIO", "cognome", "ROSSI", "codice_fiscale", "RSSMRA80A01H501U",
                        "pivot", Params.of("quota", "1/1", "titolarita", "Proprieta'"))))));

        assertEquals(0, new BigDecimal("1239.50").compareTo(sandbox.rendita()));
        assertEquals(0, new BigDecimal("1239.5").compareTo(prod.rendita()));
        assertEquals(CatastoType.FABBRICATI, prod.catastoType());
        assertEquals("Fg. 368 Part. 435 Sub. 5", prod.cadastralReference());
        assertFalse(sandbox.isSuppressed());
        assertTrue(prod.isSuppressed());
        assertEquals("1/1", sandbox.owners().get(0).quota());
        assertEquals("RSSMRA80A01H501U", prod.owners().get(0).codiceFiscale());
        assertEquals("1/1", prod.owners().get(0).quota(), "la quota sta nel pivot");
        assertTrue(prod.hasOwners());
    }

    @Test
    void numeriScrittiMaleDiventanoNull() {
        assertNull(Unit.of(json("rendita", "n.d.")).rendita());
        assertNull(Unit.of(json("rendita", "")).rendita());
        assertEquals(new BigDecimal("80"), Unit.of(json("rendita", "80")).rendita());
    }

    @Test
    void iProprietariDellaRicerca() {
        ScannerRequest req = ScannerRequest.of(json("id", 5, "status", "SUCCESS", "owners_lookup", Params.of("status", "ERROR", "units_total", 3, "error", "boom")));

        OwnersLookup lookup = req.ownersLookup();
        assertNotNull(lookup);
        assertEquals(OwnersLookupStatus.ERROR, lookup.statusEnum());
        assertTrue(lookup.isFinal(), "ERROR e' finale: prima l'attesa andava avanti fino al timeout");
        assertNull(ScannerRequest.of(json("id", 5)).ownersLookup());
    }

    @Test
    void laRispostaAlLancio() {
        ScanCreated created = ScanCreated.of(json("status", "ENQUEUED", "scanner_request_id", 7, "type", "CATASTO", "reused", true));

        assertEquals(7L, created.id());
        assertEquals(ScannerRequestStatus.ENQUEUED, created.status());
        assertTrue(created.reused());
        assertFalse(ScanCreated.of(json()).reused());
    }

    @Test
    void leSceltediVisureENoteInPiuPassi() {
        ScannerRequest visura = ScannerRequest.of(json("type", "VISURA-CATASTO", "result", Params.of("needs_selection", true,
                "rows_immobili", List.of(Params.of("value", "12#F#1#2#3", "label", "Fg. 1 Part. 2 Sub. 3", "subalterno", "3")))));
        assertTrue(visura.needsSelection());
        assertEquals("12#F#1#2#3", visura.parcelChoices().get(0).value());
        assertEquals("Fg. 1 Part. 2 Sub. 3", visura.parcelChoices().get(0).label());
        assertEquals("3", visura.parcelChoices().get(0).subalterno());
        assertEquals(List.of(), visura.choices(), "choices() resta per gli omonimi");

        ScannerRequest nota = ScannerRequest.of(json("type", "NOTA-CATASTO", "result", Params.of("needs_selection", true,
                "rows_telematiche", List.of(Params.of("value", "T1", "label", "Nota 1")))));
        assertEquals("T1", nota.parcelChoices().get(0).value());
    }

    static final String ATTO_DONE = "{\"stage\":\"DONE\",\"found\":true,\"units_total\":1,\"units_checked\":1,\"units\":{\"1\":{\"status\":\"DONE\","
            + "\"scanner_request_id\":2925001,\"score\":40,\"matched\":[\"categoria\"],\"atti\":[{\"date\":\"10/07/2026\",\"month\":7,\"year\":2026,"
            + "\"notary\":\"CHIAVASSA ANTONIO\",\"notary_seat\":\"GENOVA (GE)\",\"repertorio\":\"77064\",\"description\":\"COMPRAVENDITA\",\"is_sale\":true,"
            + "\"registro_particolare\":\"19929\",\"anno_registro\":\"2026\",\"conservatoria\":\"GENOVA\",\"recorded_at\":\"14/07/2026\"}]}},"
            + "\"ranked_by\":[\"categoria\"],\"atti\":{\"19929/2026\":{\"date\":\"10/07/2026\",\"month\":7,\"year\":2026,\"notary\":\"CHIAVASSA ANTONIO\","
            + "\"repertorio\":\"77064\",\"description\":\"COMPRAVENDITA\",\"is_sale\":true,\"registro_particolare\":\"19929\",\"anno_registro\":\"2026\","
            + "\"conservatoria\":\"GENOVA\",\"recorded_at\":\"14/07/2026\",\"matched_on\":\"deed_date\",\"key\":\"19929/2026\",\"subalterni\":[\"1\"],"
            + "\"visura_request_id\":2925001,\"nota_request_id\":2925012,\"nota_status\":\"DONE\",\"pdf_path\":\"https://api.dokicasa.it/api/visure/2085015445\"}},"
            + "\"message\":\"Atto trovato\",\"pdf_path\":\"https://api.dokicasa.it/api/visure/2085015445\",\"request_id\":\"2085015445\",\"is_nota_negativa\":false}";

    @Test
    void attoCompravendutoTrovato() {
        ScannerRequest req = ScannerRequest.of(json("id", 2925000, "type", "ATTO-COMPRAVENDUTO", "status", "SUCCESS", "result", parse(ATTO_DONE)));

        assertEquals(ScanType.ATTO_COMPRAVENDUTO, req.scanType());
        AttoCompravendutoResult r = req.attoCompravenduto();
        assertNotNull(r);
        assertEquals(AttoStage.DONE, r.stage());
        assertEquals(Boolean.TRUE, r.found());
        assertEquals(1L, r.unitsTotal());
        assertEquals(1L, r.unitsChecked());
        assertEquals(List.of("categoria"), r.rankedBy());
        assertEquals("Atto trovato", r.message());
        assertFalse(r.isNotaNegativa());
        assertFalse(req.isNegative());

        AttoUnit unit = r.units().get("1");
        assertEquals(AttoUnitStatus.DONE, unit.status());
        assertEquals(2925001L, unit.scannerRequestId());
        assertEquals(0, new BigDecimal("40").compareTo(unit.score()));
        assertEquals(List.of("categoria"), unit.matched());
        assertEquals("CHIAVASSA ANTONIO", unit.atti().get(0).notary());
        assertEquals("GENOVA (GE)", unit.atti().get(0).notarySeat());

        assertEquals(List.of("19929/2026"), List.copyOf(r.atti().keySet()));
        Atto atto = r.atti().get("19929/2026");
        assertEquals("10/07/2026", atto.date());
        assertEquals(7L, atto.month());
        assertEquals(2026L, atto.year());
        assertTrue(atto.isSale());
        assertEquals("19929", atto.registroParticolare());
        assertEquals("deed_date", atto.matchedOn());
        assertEquals(List.of("1"), atto.subalterni());
        assertEquals(2925012L, atto.notaRequestId());
        assertEquals(NotaStatus.DONE, atto.notaStatus());
        assertEquals("https://api.dokicasa.it/api/visure/2085015445", atto.pdfPath());

        assertEquals("https://api.dokicasa.it/api/visure/2085015445", r.pdfPath());
        assertEquals(r.pdfPath(), req.pdfUrl(), "il PDF dell'atto si scarica col downloadDocument di sempre");
        assertThrows(UnsupportedOperationException.class, () -> r.atti().clear());
    }

    @Test
    void attoCompravendutoInCorsoConMappeVuoteComeListe() {
        ScannerRequest req = ScannerRequest.of(parse("{\"id\":1,\"type\":\"ATTO-COMPRAVENDUTO\",\"status\":\"SCANNING\",\"result\":"
                + "{\"stage\":\"VISURE\",\"found\":null,\"units_total\":23,\"units_checked\":7,"
                + "\"units\":{\"1\":{\"status\":\"DONE\",\"atti\":[]},\"2\":{\"status\":\"DISPATCHED\",\"scanner_request_id\":2925002},"
                + "\"3\":{\"status\":\"PENDING\",\"matched\":[]}},\"atti\":[]}}"));

        AttoCompravendutoResult r = req.attoCompravenduto();
        assertEquals(AttoStage.VISURE, r.stage());
        assertNull(r.found(), "found e' null finche' la ricerca gira");
        assertEquals(23L, r.unitsTotal());
        assertEquals(7L, r.unitsChecked());
        assertEquals(List.of("1", "2", "3"), List.copyOf(r.units().keySet()));
        assertEquals(AttoUnitStatus.DISPATCHED, r.units().get("2").status());
        assertEquals(List.of(), r.units().get("1").atti());
        assertEquals(List.of(), r.units().get("3").matched());
        assertEquals(Map.of(), r.atti(), "[] dell'API PHP = mappa vuota");
        assertEquals(List.of(), r.rankedBy());
        assertNull(r.pdfPath());
        assertFalse(req.isNegative());
    }

    @Test
    void attoCompravendutoMappaComeListaPhpENessunAtto() {
        AttoCompravendutoResult r = AttoCompravendutoResult.of(parse("{\"units\":[{\"status\":\"FAILED\"}],\"units_total\":\"x\"}"));
        assertEquals(AttoUnitStatus.FAILED, r.units().get("0").status(), "chiavi 0..n-1: PHP manda una lista");
        assertEquals(0L, r.unitsTotal(), "default della specifica");
        assertEquals(0L, r.unitsChecked());

        ScannerRequest none = ScannerRequest.of(json("type", "ATTO-COMPRAVENDUTO", "status", "SUCCESS",
                "result", Params.of("stage", "DONE", "found", false, "units_total", 3, "atti", List.of())));
        assertTrue(none.isNegative(), "nessun atto nel mese = esito negativo");
        assertNull(ScannerRequest.of(json("type", "VISURA-CATASTO", "result", Params.of("pdf_path", "x"))).attoCompravenduto());
    }
}
