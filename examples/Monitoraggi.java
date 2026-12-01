// Monitoraggi: metti un immobile sotto controllo, elenca, aggiungi una nota, rimuovi

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;

import java.util.concurrent.ThreadLocalRandom;

public class Monitoraggi {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        JsonNode m = dk.monitorings().fromCatasto(Params.of(
                "comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)), "subalterno", "2",
                "name", "Esempio SDK", "webhook_url", "https://example.com/hook"));
        long id = m.get("user_monitoring_id").asLong();
        System.out.println("monitoraggio #" + id + " (immobile " + m.get("immobile_id") + "), prossimo controllo " + m.get("next_monitoring"));

        dk.monitorings().setNote(id, "Cliente Rossi");
        JsonNode lista = dk.monitorings().list(Params.of("type", "IMMOBILE", "text", "Esempio"));
        System.out.println(lista.path("total") + " monitoraggi trovati");

        dk.monitorings().delete(id);
        System.out.println("rimosso");
    }
}
