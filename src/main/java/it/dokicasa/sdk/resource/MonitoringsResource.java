package it.dokicasa.sdk.resource;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.http.DokicasaHttp;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Monitoraggi di immobili e soggetti (avvisi di variazione).
 */
public final class MonitoringsResource {
    private final DokicasaHttp http;

    public MonitoringsResource(DokicasaHttp http) {
        this.http = http;
    }

    /**
     * Elenco dei monitoraggi.
     *
     * @param query {@code page}, {@code sort_ends_at} ("asc"|"desc") e i filtri {@code type}
     *              ("IMMOBILE"|"SOGGETTO"), {@code source}, {@code status}, {@code text},
     *              {@code change_owner} (diventano {@code filter[...]})
     */
    public JsonNode list(Map<String, ?> query, RequestOptions options) {
        Map<String, Object> filter = query == null ? new LinkedHashMap<>() : new LinkedHashMap<>(query);
        Object page = filter.remove("page");
        Object sort = filter.remove("sort_ends_at");
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("page", page);
        q.put("sort_ends_at", sort);
        q.put("filter", filter);
        RequestOptions opts = (options == null ? RequestOptions.none() : options).toBuilder().query(q).build();
        return http.json("GET", "/api/users/me/monitorings", null, opts);
    }

    public JsonNode list(Map<String, ?> query) {
        return list(query, null);
    }

    public JsonNode list() {
        return list(null, null);
    }

    public JsonNode ids(RequestOptions options) {
        return http.json("GET", "/api/users/me/monitorings-ids", null, options);
    }

    public JsonNode ids() {
        return ids(null);
    }

    public JsonNode get(long id, RequestOptions options) {
        return http.json("GET", "/api/user-monitorings/" + id, null, options);
    }

    public JsonNode get(long id) {
        return get(id, null);
    }

    public JsonNode delete(long id, RequestOptions options) {
        return http.json("DELETE", "/api/user-monitorings/" + id, null, options);
    }

    public JsonNode delete(long id) {
        return delete(id, null);
    }

    /** Rinnova il monitoraggio (a pagamento, mai ritentato). */
    public JsonNode renew(long id, RequestOptions options) {
        return http.json("POST", "/api/user-monitorings/" + id + "/renew", Collections.emptyMap(), noRetry(options));
    }

    public JsonNode renew(long id) {
        return renew(id, null);
    }

    public JsonNode setNote(long id, String note, RequestOptions options) {
        return http.json("PATCH", "/api/user-monitorings/" + id + "/note", Collections.singletonMap("note", note), options);
    }

    public JsonNode setNote(long id, String note) {
        return setNote(id, note, null);
    }

    /** Imposta (o con null toglie) l'URL del webhook del monitoraggio. */
    public JsonNode setWebhook(long id, String webhookUrl, RequestOptions options) {
        return http.json("PATCH", "/api/user-monitorings/" + id + "/webhook", Collections.singletonMap("webhook_url", webhookUrl), options);
    }

    public JsonNode setWebhook(long id, String webhookUrl) {
        return setWebhook(id, webhookUrl, null);
    }

    public JsonNode reactivateAll(RequestOptions options) {
        return http.json("POST", "/api/users/me/user-monitorings/reactivate-all", Collections.emptyMap(), noRetry(options));
    }

    public JsonNode reactivateAll() {
        return reactivateAll(null);
    }

    /**
     * Mette in monitoraggio un immobile a partire dai dati catastali (a pagamento).
     *
     * @param params {@code {foglio, particella, subalterno?, comune, provincia, search_catasto_type?,
     *               sezione_comune?, name?, note?, webhook_url?}}
     * @return {@code {immobile_id, user_monitoring_id, created, scanned, last_monitoring?, next_monitoring?}}
     */
    public JsonNode fromCatasto(Map<String, ?> params, RequestOptions options) {
        return http.json("POST", "/api/monitoring/from-catasto", params, noRetry(options));
    }

    public JsonNode fromCatasto(Map<String, ?> params) {
        return fromCatasto(params, null);
    }

    private static RequestOptions noRetry(RequestOptions options) {
        return (options == null ? RequestOptions.none() : options).toBuilder().retry(false).build();
    }
}
