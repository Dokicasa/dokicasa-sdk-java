// Immobili di un soggetto da codice fiscale (o partita IVA) e intestatari di un immobile

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.ScanType;

import java.util.concurrent.ThreadLocalRandom;

public class ImmobiliDaCodiceFiscale {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();
        ScanOptions progress = ScanOptions.builder()
                .onProgress(p -> System.out.printf("  %-9s %3.0f%%%n", p.status(), p.percentage()))
                .build();

        JsonNode soggetto = dk.scanner().run(ScanType.TAX_DATA, Params.of("tax_code", "RSSMRA80A01H501U"), progress);
        JsonNode immobili = soggetto.path("result").path("immobili");
        System.out.println(immobili.size() + " immobili per il codice fiscale");

        JsonNode intestatari = dk.scanner().run(ScanType.INTESTATARI_CATASTO, Params.of(
                "comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)),
                "subalterno", "5", "search_catasto_type", "F"), progress);
        String json = intestatari.path("result").toString();
        System.out.println("intestatari: " + json.substring(0, Math.min(200, json.length())));
    }
}
