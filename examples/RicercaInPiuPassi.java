// Ricerche in piu' passi: quando l'API chiede di scegliere (piu' immobili, sezioni, omonimi)

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RicercaInPiuPassi {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        Params dati = Params.of("comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)),
                "search_catasto_type", "F", "tipo_visura", "ANALITICA", "enable_multi_step", true);
        JsonNode visura = dk.scanner().run(ScanType.VISURA_CATASTO, dati);

        if (visura.path("result").path("needs_selection").asBoolean(false)) {
            JsonNode opzioni = visura.path("result").path("rows_immobili");
            List<String> etichette = new ArrayList<>();
            opzioni.forEach(o -> etichette.add(o.path("label").asText()));
            System.out.println("Da scegliere: " + etichette);
            String scelta = opzioni.path(0).path("value").asText();
            visura = dk.scanner().run(ScanType.VISURA_CATASTO, dati.merge(Params.of("selected_value", scelta)));
        }
        System.out.println("visura #" + visura.get("id") + ": " + visura.path("result").path("pdf_path").asText());
    }
}
