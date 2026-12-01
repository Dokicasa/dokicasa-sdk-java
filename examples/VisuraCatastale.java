// Visura catastale: richiesta tipizzata, avanzamento, esito negativo, download del PDF su file (a blocchi)

import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.DownloadedFile;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.request.VisuraCatasto;

import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class VisuraCatastale {
    public static void main(String[] args) {
        // l'API key arriva da DOKICASA_API_KEY: non serve passarla
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        // particella casuale: l'API blocca come doppione la stessa ricerca di documenti per un'ora
        VisuraCatasto richiesta = VisuraCatasto.builder()
                .comune("Roma")
                .provincia("RM")
                .foglio("123")
                .particella(String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)))
                .subalterno("3")
                .tipoVisura(TipoVisura.ANALITICA)
                .build();   // InvalidRequestException qui se un parametro e' sbagliato: nessuna chiamata

        ScannerRequest visura = dk.scanner().run(richiesta, ScanOptions.builder()
                .onProgress(p -> System.out.printf("  %-9s %3.0f%%%n", p.status(), p.percentage()))
                .build());
        System.out.println("ricerca #" + visura.id() + " " + visura.status() + " in "
                + Duration.between(visura.createdAt(), visura.finishedAt()).toSeconds() + " secondi");

        if (visura.isNegative()) {
            System.out.println("nessun documento per questo immobile");
            return;
        }
        // una cartella esistente: il nome del file arriva dal server
        DownloadedFile file = dk.scanner().downloadDocument(visura, Path.of(System.getProperty("java.io.tmpdir")));
        System.out.println("salvata " + file.path() + " (" + file.bytes() + " byte)");
    }
}
