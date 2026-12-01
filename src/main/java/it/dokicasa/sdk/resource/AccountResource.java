package it.dokicasa.sdk.resource;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.http.DokicasaHttp;

import java.util.Map;

/**
 * Conto dell'utente: wallet, movimenti, crediti.
 */
public final class AccountResource {
    private final DokicasaHttp http;

    public AccountResource(DokicasaHttp http) {
        this.http = http;
    }

    /** {@code {wallet, real_wallet}}. */
    public JsonNode wallet(RequestOptions options) {
        return http.json("GET", "/api/users/me/wallet", null, options);
    }

    public JsonNode wallet() {
        return wallet(null);
    }

    /** Movimenti del wallet, a pagine ({@code page}, {@code per_page}). */
    public JsonNode walletTransactions(Map<String, ?> query, RequestOptions options) {
        RequestOptions opts = (options == null ? RequestOptions.none() : options).toBuilder().query(query).build();
        return http.json("GET", "/api/users/me/wallet-transactions", null, opts);
    }

    public JsonNode walletTransactions(Map<String, ?> query) {
        return walletTransactions(query, null);
    }

    public JsonNode walletTransactions() {
        return walletTransactions(null, null);
    }

    public JsonNode credits(RequestOptions options) {
        return http.json("GET", "/api/users/me/credits", null, options);
    }

    public JsonNode credits() {
        return credits(null);
    }

    /** Crediti, wallet e abbonamenti in una chiamata. */
    public JsonNode overview(RequestOptions options) {
        return http.json("GET", "/api/users/me/overview", null, options);
    }

    public JsonNode overview() {
        return overview(null);
    }
}
