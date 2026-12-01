// Censimento di zona: padre, indirizzi candidati, aggiunta, attesa, risultati pagina per pagina

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.exception.CensusInProgressException;

import java.util.Iterator;
import java.util.Map;

public class CensimentoDiZona {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        long padre;
        try {
            padre = dk.census().create("MULTI_ADDRESS").get("scanner_request_id").asLong();
        } catch (CensusInProgressException e) {
            System.out.println("C'e' gia' un censimento in corso: riprova quando finisce");
            return;
        }

        Params via = Params.of("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO");
        JsonNode candidati = dk.census().findAddresses(via);
        Iterator<Map.Entry<String, JsonNode>> indirizzi = candidati.path("result").path("addresses").properties().iterator();
        if (!indirizzi.hasNext()) {
            System.out.println("Nessun indirizzo trovato");
            return;
        }
        Map.Entry<String, JsonNode> scelto = indirizzi.next();
        System.out.println("Indirizzo scelto: " + scelto.getValue().asText());

        dk.census().addAddress(padre, via.merge(Params.of("address_value", scelto.getKey(), "numero_civico", "10")));
        JsonNode censimento = dk.census().waitFor(padre, ScanOptions.builder()
                .timeoutMs(10 * 60_000)
                .onProgress(p -> System.out.printf("  %-9s %3.0f%%%n", p.status(), p.percentage()))
                .build());
        System.out.println("censimento #" + padre + " " + censimento.path("status").asText());

        int n = 0;
        for (JsonNode immobile : dk.scanner().iterateResults(padre)) {
            if (++n <= 3) {
                String json = immobile.toString();
                System.out.println(" - " + json.substring(0, Math.min(120, json.length())));
            }
        }
        System.out.println(n + " immobili trovati");
    }
}
