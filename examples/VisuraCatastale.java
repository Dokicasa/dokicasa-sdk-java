// Visura catastale: lancio, avanzamento, download del PDF su file (a blocchi)

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.DownloadedFile;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.ScanType;

import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;

public class VisuraCatastale {
    public static void main(String[] args) {
        // l'API key arriva da DOKICASA_API_KEY: non serve passarla
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        // particella casuale: l'API blocca come doppione la stessa ricerca di documenti per un'ora
        Params dati = Params.of("comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)),
                "subalterno", "3", "search_catasto_type", "F", "tipo_visura", "ANALITICA");

        JsonNode visura = dk.scanner().run(ScanType.VISURA_CATASTO, dati, ScanOptions.builder()
                .onProgress(p -> System.out.printf("  %-9s %3.0f%%%n", p.status(), p.percentage()))
                .build());
        System.out.println("ricerca #" + visura.get("id") + " " + visura.get("status").asText());

        // una cartella esistente: il nome del file arriva dal server
        DownloadedFile file = dk.scanner().downloadDocument(visura, Path.of(System.getProperty("java.io.tmpdir")));
        System.out.println("salvata " + file.path() + " (" + file.bytes() + " byte)");
    }
}
