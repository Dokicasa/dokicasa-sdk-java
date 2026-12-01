package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.dokicasa.sdk.exception.InvalidRequestException;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.enums.FormatoMappa;
import it.dokicasa.sdk.scanner.enums.MappaTipoRichiesta;
import it.dokicasa.sdk.scanner.enums.TipoFoglio;
import it.dokicasa.sdk.scanner.enums.TipoNota;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import it.dokicasa.sdk.scanner.request.Catasto;
import it.dokicasa.sdk.scanner.request.ElaboratoPlanimetrico;
import it.dokicasa.sdk.scanner.request.IspezioneCatasto;
import it.dokicasa.sdk.scanner.request.ListAddresses;
import it.dokicasa.sdk.scanner.request.MappaCatasto;
import it.dokicasa.sdk.scanner.request.NotaTaxData;
import it.dokicasa.sdk.scanner.request.ScanRequest;
import it.dokicasa.sdk.scanner.request.VisuraCatasto;
import it.dokicasa.sdk.scanner.request.VisuraTaxData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypedRequestsTest {

    private static VisuraCatasto visura() {
        return VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").tipoVisura(TipoVisura.ANALITICA).build();
    }

    private static Map<String, String> errorsOf(Executable build) {
        return assertThrows(InvalidRequestException.class, build).errors();
    }

    @Test
    void produceIParametriDellApi() {
        VisuraCatasto req = visura().toBuilder().subalterno("7").build();

        assertEquals(ScanType.VISURA_CATASTO, req.type());
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("comune", "Roma");
        expected.put("provincia", "RM");
        expected.put("foglio", "123");
        expected.put("particella", "45");
        expected.put("tipo_visura", "ANALITICA");
        expected.put("subalterno", "7");
        assertEquals(expected, req.toParams());
    }

    @Test
    void gliEnumSiPossonoPassareComeStringa() {
        VisuraCatasto req = VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("1").particella("2").tipoVisura("sintetica").build();

        assertEquals(TipoVisura.SINTETICA, req.tipoVisura());
        assertEquals("SINTETICA", req.toParams().get("tipo_visura"));
    }

    @Test
    void iParametriSbagliatiSiScopronoPrimaDellaChiamata() {
        Map<String, String> errors = errorsOf(() -> VisuraCatasto.builder().comune("").provincia("RM").foglio("12345").particella("45").tipoVisura("BELLA").build());

        assertEquals("obbligatorio", errors.get("comune"));
        assertTrue(errors.get("foglio").contains("da 1 a 4 caratteri"));
        assertTrue(errors.get("tipo_visura").contains("ammessi: ANALITICA, SINTETICA, COMPLETA"));
    }

    @Test
    void ilMessaggioElencaICampi() {
        InvalidRequestException e = assertThrows(InvalidRequestException.class,
                () -> VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("1").particella("abc").tipoVisura(TipoVisura.ANALITICA).build());

        assertEquals("INVALID_REQUEST", e.getErrorCode());
        assertEquals("visura-catasto", e.scanType());
        assertTrue(e.getMessage().startsWith("Parametri non validi per visura-catasto: particella:"));
    }

    @Test
    void ilSubalternoZeroValePerCatastoMaNonPerIPdf() {
        Catasto catasto = Catasto.builder().comune("Roma").foglio("1").particella("2").searchCatastoType(CatastoType.FABBRICATI).subalterno("0").build();
        assertEquals("0", catasto.subalterno());

        assertTrue(errorsOf(() -> visura().toBuilder().subalterno("000").build()).containsKey("subalterno"));
    }

    @Test
    void laMappaA4NonSiPuoChiedereColFoglioIntero() {
        MappaCatasto.Builder base = MappaCatasto.builder().comune("Roma").provincia("RM").foglio("1").particella("2")
                .tipoRichiesta(MappaTipoRichiesta.ATTUALITA).tipoFoglio(TipoFoglio.INTERO);

        assertEquals("A3", base.formato(FormatoMappa.A3).build().toParams().get("formato"));
        assertTrue(errorsOf(() -> base.formato(FormatoMappa.A4).build()).get("formato").contains("A4 non e' consentito"));
    }

    @Test
    void visuraPerSoggettoVuoleIlCodiceFiscaleOLaScelta() {
        assertEquals("obbligatorio se manca selected_value",
                errorsOf(() -> VisuraTaxData.builder().provincia("RM").tipoVisura(TipoVisura.ANALITICA).build()).get("tax_code"));

        VisuraTaxData req = VisuraTaxData.builder().provincia("RM").tipoVisura(TipoVisura.ANALITICA).selectedValue("12#ROSSI#MARIO#X#RSSMRA80A01H501U").build();
        assertFalse(req.toParams().containsKey("tax_code"));
    }

    @Test
    void elaboratoPassoDueVuoleFormatoETipo() {
        Map<String, String> errors = errorsOf(() -> ElaboratoPlanimetrico.builder().comune("Roma").provincia("RM").foglio("1").particella("2").elaboratoPlanimetrico("E1").build());

        assertTrue(errors.containsKey("formato"));
        assertTrue(errors.containsKey("tipo_richiesta"));
    }

    @Test
    void leNotePerSoggettoMandanoPrivilegiAgrariComeLiVuoleLApi() {
        NotaTaxData req = NotaTaxData.builder().taxData("RSSMRA80A01H501U").comune("Roma").provincia("RM")
                .numeroRegistroParticolare("1").annoRegistro("2020").tipoNota(TipoNota.PRIVILEGI_AGRARI).build();
        assertEquals("PRIVILEGI AGRARI", req.toParams().get("tipo_nota"));

        assertEquals(TipoNota.PRIVILEGI_AGRARI, NotaTaxData.fromParams(req.toParams()).tipoNota());
    }

    @Test
    void lIspezioneSuImmobileChiedeComuneEProvincia() {
        Map<String, String> errors = errorsOf(() -> IspezioneCatasto.fromParams(Params.of("foglio", "1", "particella", "2")));

        assertEquals(Map.of("comune", "obbligatorio", "provincia", "obbligatorio"), errors);
    }

    @Test
    void leRichiesteSonoImmutabili() {
        VisuraCatasto base = visura();
        VisuraCatasto copy = base.toBuilder().subalterno("3").webhook("https://example.com/hook").build();

        assertNull(base.subalterno());
        assertNull(base.webhook());
        assertEquals("3", copy.subalterno());
        assertThrows(UnsupportedOperationException.class, () -> base.extra().put("x", 1));
    }

    @Test
    void parametriComuniEdExtra() {
        Map<String, Object> params = visura().toBuilder()
                .webhook("https://example.com/hook")
                .callback("https://example.com/cb")
                .forceRefresh(true)
                .extra("parametro_nuovo", 1)
                .extra("foglio", "IGNORATO")
                .build()
                .toParams();

        assertEquals("https://example.com/hook", params.get("webhook"));
        assertEquals("https://example.com/cb", params.get("callback"));
        assertEquals(true, params.get("force_refresh"));
        assertEquals(1, params.get("parametro_nuovo"));
        assertEquals("123", params.get("foglio"), "i parametri tipizzati vincono su quelli extra");
    }

    @Test
    void fromParamsConverteITipiETieneLeChiaviSconosciute() {
        ListAddresses req = ListAddresses.fromParams(Params.of("indirizzo", "Via Roma", "comune", "Roma", "provincia", "RM",
                "numero_civico", 12, "owners_max_units", "50", "with_owners", "1", "civico_a", "20", "webhook", "https://x.it"));

        assertEquals("12", req.numeroCivico());
        assertEquals(50, req.ownersMaxUnits());
        assertEquals(true, req.withOwners());
        assertEquals(Map.of("civico_a", "20"), req.extra());
        assertEquals("https://x.it", req.webhook());
    }

    @Test
    void fromParamsSegnalaMancantiETipiSbagliatiInsieme() {
        Map<String, String> errors = errorsOf(() -> ListAddresses.fromParams(Params.of("indirizzo", "Via Roma", "owners_max_units", "tanti")));

        assertEquals("obbligatorio", errors.get("comune"));
        assertEquals("obbligatorio", errors.get("provincia"));
        assertTrue(errors.get("owners_max_units").startsWith("tipo non valido"));
    }

    @Test
    void ownersMaxUnitsRestaFra1E200() {
        ListAddresses.Builder base = ListAddresses.builder().indirizzo("Via Roma").comune("Roma").provincia("RM");

        assertEquals(200, base.ownersMaxUnits(200).build().ownersMaxUnits());
        assertEquals("da 1 a 200", errorsOf(() -> base.ownersMaxUnits(201).build()).get("owners_max_units"));
    }

    @Test
    void equalsEToString() {
        assertEquals(visura(), visura());
        assertEquals(visura().hashCode(), visura().hashCode());
        assertTrue(visura().toString().startsWith("VisuraCatasto{comune=Roma"));
    }

    static Stream<Arguments> everyType() throws Exception {
        JsonNode spec = new ObjectMapper().readTree(new File("spec/scanner.json"));
        Map<String, String> samples = Map.of("foglio", "1", "particella", "2", "anno_registro", "2020", "numero_registro_particolare", "10", "provincia", "RM");
        Stream.Builder<Arguments> out = Stream.builder();
        spec.get("types").properties().forEach(e -> {
            Map<String, Object> params = new LinkedHashMap<>();
            for (JsonNode p : e.getValue().get("params")) {
                String req = p.get("required").asText();
                if (!req.equals("true") && !req.equals("sdk")) {
                    continue;
                }
                String name = p.get("name").asText();
                params.put(name, p.get("type").asText().equals("enum")
                        ? spec.get("enums").get(p.get("enum").asText()).get("values").fieldNames().next()
                        : samples.getOrDefault(name, "Valore"));
            }
            if (e.getKey().equals("visura-tax-data")) {
                params.put("tax_code", "RSSMRA80A01H501U");
            }
            out.add(Arguments.of(e.getKey(), e.getValue().get("class").asText(), params));
        });
        return out.build();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("everyType")
    void ogniTipoDellaSpecificaHaLaSuaClasse(String slug, String cls, Map<String, Object> params) throws Exception {
        Class<?> type = Class.forName("it.dokicasa.sdk.scanner.request." + cls);
        Method fromParams = type.getMethod("fromParams", Map.class);
        ScanRequest req = (ScanRequest) fromParams.invoke(null, params);

        assertEquals(slug, req.type().value());
        assertEquals(params, req.toParams());
        assertEquals(req, fromParams.invoke(null, req.toParams()));
    }
}
