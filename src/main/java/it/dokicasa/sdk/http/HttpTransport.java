package it.dokicasa.sdk.http;

import java.io.IOException;

/**
 * Trasporto HTTP sostituibile (per proxy particolari, client gia' esistenti o test).
 * Di default l'SDK usa {@link JdkHttpTransport} ({@code java.net.http.HttpClient}).
 *
 * <p>Deve essere thread-safe. Non deve seguire redirect verso altri host con l'header
 * Authorization, e deve restituire anche le risposte di errore (4xx, 5xx) senza lanciare.
 */
@FunctionalInterface
public interface HttpTransport {
    /**
     * Esegue la richiesta.
     *
     * @throws java.net.http.HttpTimeoutException o {@link java.net.SocketTimeoutException} se scade il timeout
     * @throws IOException                         per errori di rete
     * @throws InterruptedException                se il thread viene interrotto
     */
    TransportResponse send(TransportRequest request) throws IOException, InterruptedException;
}
