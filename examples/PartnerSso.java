// Partner SSO: chiamate per conto dei propri utenti (header X-Dokicasa-User)

import it.dokicasa.sdk.ActingUser;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.exception.ApiException;

public class PartnerSso {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        // oppure dk.as(ActingUser.email("mario@agenzia.it")) o dk.as("wikicasa:98765")
        DokicasaClient agente = dk.as(ActingUser.of("wikicasa", 98765));
        try {
            System.out.println("wallet dell'agente: " + agente.account().wallet());
        } catch (ApiException e) {
            System.out.println("wallet dell'agente: errore " + e.getStatus() + " " + e.getErrorCode());
        }
        // il client originale resta del partner
        System.out.println("wallet del partner: " + dk.account().wallet());
    }
}
