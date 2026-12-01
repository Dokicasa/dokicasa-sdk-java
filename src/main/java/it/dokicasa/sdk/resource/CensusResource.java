package it.dokicasa.sdk.resource;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.http.DokicasaHttp;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Censimento di zona: una richiesta padre (BULK-LIST-ADDRESSES) a cui si agganciano le ricerche
 * per indirizzo. Un solo censimento alla volta per utente ({@code CensusInProgressException}).
 */
public final class CensusResource {
    private final DokicasaHttp http;
    private final ScannerResource scanner;

    public CensusResource(DokicasaHttp http, ScannerResource scanner) {
        this.http = http;
        this.scanner = scanner;
    }

    /**
     * Apre il censimento. searchMode "MULTI_ADDRESS" = ricerca singola su piu' vie (max 5),
     * "PROPERTY_OWNERS" = intestatari; null = censimento classico.
     */
    public JsonNode create(String searchMode, ScanOptions options) {
        Map<String, Object> params = searchMode != null ? Params.of("search_mode", searchMode) : Collections.emptyMap();
        return scanner.create(ScanType.BULK_LIST_ADDRESSES, params, options);
    }

    public JsonNode create(String searchMode) {
        return create(searchMode, null);
    }

    public JsonNode create() {
        return create(null, null);
    }

    /**
     * Primo passo per indirizzo: restituisce gli indirizzi catastali candidati ({@code result.addresses}).
     *
     * @param params {@code {indirizzo, comune, provincia}}
     */
    public JsonNode findAddresses(Map<String, ?> params, ScanOptions options) {
        Map<String, Object> body = new LinkedHashMap<>(params);
        body.putIfAbsent("search_catasto_type", "F");
        return scanner.run(ScanType.LIST_ADDRESSES, body, options);
    }

    public JsonNode findAddresses(Map<String, ?> params) {
        return findAddresses(params, null);
    }

    /**
     * Aggiunge al censimento un indirizzo scelto tra quelli di findAddresses().
     *
     * @param params {@code {indirizzo, comune, provincia, address_value, numero_civico, civico_a?}}
     */
    public JsonNode addAddress(long parentId, Map<String, ?> params, ScanOptions options) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("search_catasto_type", "F");
        body.put("scanner_request_parent_id", parentId);
        // come in PHP: tipo catasto e padre non si sovrascrivono
        params.forEach((k, v) -> body.putIfAbsent(k, v));
        return scanner.create(ScanType.LIST_ADDRESSES, body, options);
    }

    public JsonNode addAddress(long parentId, Map<String, ?> params) {
        return addAddress(parentId, params, null);
    }

    /** Passa alla ricerca degli intestatari sugli immobili trovati. */
    public JsonNode switchToOwners(long parentId, RequestOptions options) {
        return scanner.update(parentId, Params.of("search_mode", "PROPERTY_OWNERS"), options);
    }

    public JsonNode switchToOwners(long parentId) {
        return switchToOwners(parentId, null);
    }

    /** Aspetta la fine del censimento (tutte le ricerche figlie). */
    public JsonNode waitFor(long parentId, ScanOptions options) {
        return scanner.waitFor(parentId, options);
    }

    public JsonNode waitFor(long parentId) {
        return scanner.waitFor(parentId, null);
    }

    /** Elenco dei censimenti, con ricerca testuale facoltativa. */
    public JsonNode list(String text, Integer page, RequestOptions options) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("page", page);
        query.put("filter", text != null && !text.isEmpty() ? Collections.singletonMap("text", text) : null);
        RequestOptions opts = (options == null ? RequestOptions.none() : options).toBuilder().query(query).build();
        return http.json("GET", "/api/bulk-list-addresses", null, opts);
    }

    public JsonNode list(String text, Integer page) {
        return list(text, page, null);
    }

    public JsonNode list() {
        return list(null, null, null);
    }

    public JsonNode get(long id, RequestOptions options) {
        return http.json("GET", "/api/bulk-list-addresses/" + id, null, options);
    }

    public JsonNode get(long id) {
        return get(id, null);
    }
}
