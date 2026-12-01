package it.dokicasa.sdk.resource;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.http.DokicasaHttp;

/**
 * Stato del servizio e catalogo prezzi.
 */
public final class SystemResource {
    private final DokicasaHttp http;

    public SystemResource(DokicasaHttp http) {
        this.http = http;
    }

    /** Stato di Sister e della coda, anche per tipo di ricerca. */
    public JsonNode health(RequestOptions options) {
        return http.json("GET", "/api/scanner/health", null, options);
    }

    public JsonNode health() {
        return health(null);
    }

    /** Problemi noti su Sister (banner): {@code {has_sister_problems, sister_maintenance?}}. */
    public JsonNode heartbeat(RequestOptions options) {
        return http.json("GET", "/api/sister-heartbeat", null, options);
    }

    public JsonNode heartbeat() {
        return heartbeat(null);
    }

    /** Catalogo servizi: prezzo, crediti disponibili, link di acquisto per ogni tipo. */
    public JsonNode services(RequestOptions options) {
        return http.json("GET", "/api/list-services", null, options);
    }

    public JsonNode services() {
        return services(null);
    }

    /** true se il Market Scanner e' disattivato dall'amministrazione. */
    public boolean isMarketScannerDisabled(RequestOptions options) {
        JsonNode res = http.json("GET", "/api/market-scanner-status", null, options);
        JsonNode flag = res.get("market_scanner_disabled");
        if (flag == null || flag.isNull()) {
            return false;
        }
        if (flag.isBoolean()) {
            return flag.asBoolean();
        }
        if (flag.isNumber()) {
            return flag.asDouble() != 0;
        }
        if (flag.isTextual()) {
            return !flag.asText().isEmpty() && !"0".equals(flag.asText());
        }
        return flag.size() > 0;
    }

    public boolean isMarketScannerDisabled() {
        return isMarketScannerDisabled(null);
    }
}
