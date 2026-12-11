package it.dokicasa.sdk.resource;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import it.dokicasa.sdk.CancellationToken;
import it.dokicasa.sdk.ClientConfig;
import it.dokicasa.sdk.DownloadedFile;
import it.dokicasa.sdk.OwnersLookup;
import it.dokicasa.sdk.PollingConfig;
import it.dokicasa.sdk.ProgressEvent;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.ScannerRequestStatus;
import it.dokicasa.sdk.UnitWithOwners;
import it.dokicasa.sdk.exception.AbortException;
import it.dokicasa.sdk.exception.ApiException;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.exception.ScanFailedException;
import it.dokicasa.sdk.exception.ServiceUnavailableException;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.http.DokicasaHttp;
import it.dokicasa.sdk.internal.Json;
import it.dokicasa.sdk.internal.Utils;
import it.dokicasa.sdk.scanner.model.Atto;
import it.dokicasa.sdk.scanner.model.ScanCreated;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.model.Unit;
import it.dokicasa.sdk.scanner.request.ScanRequest;

import java.io.OutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.logging.Level;

/**
 * Ricerche del Market Scanner: lancio, attesa, risultati, documenti, export, monitoraggio.
 *
 * <p>Le risposte sono {@link JsonNode} con le stesse chiavi del JSON dell'API.
 */
public final class ScannerResource {
    private static final Map<String, String> HEALTH_ALIAS;

    static {
        Map<String, String> alias = new LinkedHashMap<>();
        alias.put("bulk-list-addresses", "list-addresses");
        alias.put("mappa-sezioni", "mappa-catasto");
        HEALTH_ALIAS = Collections.unmodifiableMap(alias);
    }

    private final DokicasaHttp http;
    private final ClientConfig config;

    public ScannerResource(DokicasaHttp http, ClientConfig config) {
        this.http = http;
        this.config = config;
    }

    // ---------------------------------------------------------------- lancio

    /**
     * Lancia una ricerca. Non aspetta il risultato: usa {@link #run} o {@link #waitFor}.
     * Una ricerca costa crediti: non viene mai ritentata in automatico.
     *
     * @return {@code {status, scanner_request_id, type, response?, polling_url?, reused?}}
     */
    public JsonNode create(String type, Map<String, ?> params, ScanOptions options) {
        ScanOptions opts = options == null ? ScanOptions.defaults() : options;
        if (opts.checkHealth()) {
            assertAvailable(type, opts.cancellation());
        }
        RequestOptions request = RequestOptions.builder()
                .query(opts.query())
                .headers(opts.headers())
                .cancellation(opts.cancellation())
                .retry(false)
                .build();
        return http.json("POST", "/api/scanner/" + Utils.rawUrlEncode(type), params == null ? Collections.emptyMap() : params, request);
    }

    public JsonNode create(String type, Map<String, ?> params) {
        return create(type, params, null);
    }

    public JsonNode create(ScanType type, Map<String, ?> params, ScanOptions options) {
        return create(type.value(), params, options);
    }

    public JsonNode create(ScanType type, Map<String, ?> params) {
        return create(type.value(), params, null);
    }

    /**
     * Lancia la ricerca e aspetta il risultato finale (polling con intervalli crescenti).
     *
     * <p>Con {@code with_owners: true} nei parametri (list-addresses con address_value, catasto)
     * l'attesa prosegue dopo SUCCESS finche' anche i proprietari di ogni unita' sono pronti, salvo
     * {@code waitForOwners(false)}. Si aspetta solo se la risposta contiene {@code owners_lookup}
     * non finale: senza il campo si torna a SUCCESS come sempre.
     *
     * @return la richiesta completa
     */
    public JsonNode run(String type, Map<String, ?> params, ScanOptions options) {
        JsonNode created = create(type, params, options);
        JsonNode idNode = created.get("scanner_request_id");
        Long id = null;
        if (idNode != null && idNode.isIntegralNumber()) {
            id = idNode.asLong();
        } else if (idNode != null && idNode.isTextual() && idNode.asText().matches("\\d+")) {
            id = Long.parseLong(idNode.asText());
        }
        if (id == null) {
            throw new DokicasaException("Risposta senza scanner_request_id: impossibile seguire la ricerca", "UNEXPECTED_RESPONSE");
        }
        return waitFor(id, options);
    }

    public JsonNode run(String type, Map<String, ?> params) {
        return run(type, params, null);
    }

    public JsonNode run(ScanType type, Map<String, ?> params, ScanOptions options) {
        return run(type.value(), params, options);
    }

    public JsonNode run(ScanType type, Map<String, ?> params) {
        return run(type.value(), params, null);
    }

    // ---------------------------------------------------------------- richieste tipizzate

    /**
     * Lancia una ricerca tipizzata senza aspettarla:
     * {@code dk.scanner().create(VisuraCatasto.builder()...build())}. Una ricerca costa crediti:
     * non viene mai ritentata in automatico.
     */
    public ScanCreated create(ScanRequest request, ScanOptions options) {
        return ScanCreated.of(create(request.type().value(), request.toParams(), options));
    }

    public ScanCreated create(ScanRequest request) {
        return create(request, null);
    }

    /**
     * Lancia una ricerca tipizzata e aspetta il risultato:
     *
     * <pre>{@code
     * ScannerRequest visura = dk.scanner().run(VisuraCatasto.builder()
     *         .comune("Roma").provincia("RM").foglio("123").particella("45")
     *         .tipoVisura(TipoVisura.ANALITICA)
     *         .build());
     * if (visura.isSuccessful()) {
     *     dk.scanner().downloadDocument(visura, Path.of("visura.pdf"));
     * }
     * }</pre>
     */
    public ScannerRequest run(ScanRequest request, ScanOptions options) {
        return ScannerRequest.of(run(request.type().value(), request.toParams(), options));
    }

    public ScannerRequest run(ScanRequest request) {
        return run(request, null);
    }

    /** Una ricerca, come modello con gli accessori. */
    public ScannerRequest find(long id, RequestOptions options) {
        return ScannerRequest.of(get(id, options));
    }

    public ScannerRequest find(long id) {
        return find(id, null);
    }

    /** Aspetta la fine di una ricerca lanciata con {@link #create(ScanRequest)} e la restituisce come modello. */
    public ScannerRequest waitFor(ScanCreated created, ScanOptions options) {
        Long id = created.id();
        if (id == null) {
            throw new DokicasaException("Risposta senza scanner_request_id: impossibile seguire la ricerca", "UNEXPECTED_RESPONSE");
        }
        return ScannerRequest.of(waitFor(id, options));
    }

    public ScannerRequest waitFor(ScanCreated created) {
        return waitFor(created, null);
    }

    /**
     * Tutte le unita' immobiliari trovate da una ricerca (catasto, list-addresses, tax-data,
     * immobili-by-name, censimenti), con i proprietari se cercati:
     *
     * <pre>{@code
     * for (Unit unit : dk.scanner().units(ricerca)) {
     *     System.out.println(unit.cadastralReference() + " " + unit.categoria() + " " + unit.rendita());
     * }
     * }</pre>
     *
     * <p>Le legge pagina per pagina da /results, con i proprietari se cercati (with_owners); se
     * /results e' vuoto usa quelle dentro il risultato. Chi integra non deve saperlo.
     */
    public Iterable<Unit> units(ScannerRequest request, Map<String, ?> query, RequestOptions options) {
        // /results e' la fonte completa (con with_owners i proprietari stanno solo li', in
        // immobile.soggetti); le unita' nel risultato servono solo se /results e' vuoto.
        if (request.id() == null) {
            return request.inlineUnits();
        }
        Iterable<JsonNode> rows = iterateResults(request.id(), query, options);
        return () -> {
            Iterator<JsonNode> it = rows.iterator();
            if (!it.hasNext()) {
                return request.inlineUnits().iterator();
            }
            return new Iterator<Unit>() {
                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Unit next() {
                    return Unit.of(it.next());
                }
            };
        };
    }

    public Iterable<Unit> units(ScannerRequest request) {
        return units(request, null, null);
    }

    /** Come {@link #units(ScannerRequest)}, partendo dall'id. */
    public Iterable<Unit> units(long id) {
        return units(find(id), null, null);
    }

    // ---------------------------------------------------------------- letture

    /** Richiesta completa. */
    public JsonNode get(long id, RequestOptions options) {
        return http.json("GET", "/api/scanner-request/" + id, null, options);
    }

    public JsonNode get(long id) {
        return get(id, null);
    }

    /** {@code {id, status, percentage, children?}}. */
    public JsonNode status(long id, RequestOptions options) {
        return http.json("GET", "/api/scanner-request/" + id + "/status", null, options);
    }

    public JsonNode status(long id) {
        return status(id, null);
    }

    /**
     * Una pagina di risultati strutturati (immobili, soggetti).
     *
     * @param query {@code page}, {@code per_page}, {@code include_soppressi}, {@code filters}
     * @return {@code {data, current_page, last_page, total, ...}}
     */
    public JsonNode results(long id, Map<String, ?> query, RequestOptions options) {
        RequestOptions opts = (options == null ? RequestOptions.none() : options).toBuilder().query(query).build();
        return http.json("GET", "/api/scanner-request/" + id + "/results", null, opts);
    }

    public JsonNode results(long id, Map<String, ?> query) {
        return results(id, query, null);
    }

    public JsonNode results(long id) {
        return results(id, null, null);
    }

    /**
     * Tutti i risultati, pagina dopo pagina (le pagine si leggono man mano che si scorre):
     * {@code for (JsonNode row : dk.scanner().iterateResults(id)) ...}.
     */
    public Iterable<JsonNode> iterateResults(long id, Map<String, ?> query, RequestOptions options) {
        Map<String, Object> base = query == null ? new LinkedHashMap<>() : new LinkedHashMap<>(query);
        return () -> new ResultsIterator(id, base, options);
    }

    public Iterable<JsonNode> iterateResults(long id, Map<String, ?> query) {
        return iterateResults(id, query, null);
    }

    public Iterable<JsonNode> iterateResults(long id) {
        return iterateResults(id, null, null);
    }

    /** {@code {filters}}: valori disponibili per i filtri. */
    public JsonNode filters(long id, RequestOptions options) {
        return http.json("GET", "/api/scanner-request/" + id + "/filters", null, options);
    }

    public JsonNode filters(long id) {
        return filters(id, null);
    }

    public JsonNode children(long id, RequestOptions options) {
        return http.json("GET", "/api/scanner-request/" + id + "/children", null, options);
    }

    public JsonNode children(long id) {
        return children(id, null);
    }

    /**
     * Documenti collegati alla ricerca.
     *
     * @param query es. {@code {type: "VISURA"}}
     */
    public JsonNode documents(long id, Map<String, ?> query, RequestOptions options) {
        RequestOptions opts = (options == null ? RequestOptions.none() : options).toBuilder().query(query).build();
        return http.json("GET", "/api/scanner-request/" + id + "/documents", null, opts);
    }

    public JsonNode documents(long id, Map<String, ?> query) {
        return documents(id, query, null);
    }

    public JsonNode documents(long id) {
        return documents(id, null, null);
    }

    // ---------------------------------------------------------------- modifiche

    /** Censimenti: passa alla modalita' intestatari ({@code {search_mode: "PROPERTY_OWNERS"}}). */
    public JsonNode update(long id, Map<String, ?> data, RequestOptions options) {
        return http.json("PATCH", "/api/scanner-request/" + id, data, options);
    }

    public JsonNode update(long id, Map<String, ?> data) {
        return update(id, data, null);
    }

    public JsonNode delete(long id, RequestOptions options) {
        return http.json("DELETE", "/api/scanner-request/" + id, null, options);
    }

    public JsonNode delete(long id) {
        return delete(id, null);
    }

    /** Rilancia una ricerca non riuscita (mai ritentato in automatico). */
    public JsonNode retry(long id, RequestOptions options) {
        return http.json("POST", "/api/scanner-request/" + id + "/retry", Collections.emptyMap(), noRetry(options));
    }

    public JsonNode retry(long id) {
        return retry(id, null);
    }

    /** Export Excel dei risultati, inviato per email (a pagamento). */
    public JsonNode exportXls(long id, Map<String, ?> filters, RequestOptions options) {
        return http.json("POST", "/api/scanner-request/" + id + "/export-xls", filters == null ? Collections.emptyMap() : filters, noRetry(options));
    }

    public JsonNode exportXls(long id, Map<String, ?> filters) {
        return exportXls(id, filters, null);
    }

    public JsonNode exportXls(long id) {
        return exportXls(id, null, null);
    }

    /** Export Excel per particella, inviato per email (a pagamento). */
    public JsonNode exportXlsParticelle(long id, Map<String, ?> filters, RequestOptions options) {
        return http.json("POST", "/api/scanner-request/" + id + "/export-xls-particelle", filters == null ? Collections.emptyMap() : filters, noRetry(options));
    }

    public JsonNode exportXlsParticelle(long id, Map<String, ?> filters) {
        return exportXlsParticelle(id, filters, null);
    }

    public JsonNode exportXlsParticelle(long id) {
        return exportXlsParticelle(id, null, null);
    }

    /**
     * Mette in monitoraggio immobili o soggetti della ricerca (a pagamento). {@code models: []} = tutti.
     *
     * @param data {@code {models: [{model_name: "IMMOBILE"|"SOGGETTO", model_id}], name?, note?, is_from_censimento?}}
     * @return {@code {total_models}}
     */
    public JsonNode monitor(long id, Map<String, ?> data, RequestOptions options) {
        return http.json("POST", "/api/scanner-request/" + id + "/monitor", data, noRetry(options));
    }

    public JsonNode monitor(long id, Map<String, ?> data) {
        return monitor(id, data, null);
    }

    /**
     * Salva immobili o soggetti nel proprio archivio.
     *
     * @param models {@code [{model_name: "IMMOBILE"|"SOGGETTO", model_id}]}
     */
    public JsonNode saveToDatabase(long id, List<? extends Map<String, ?>> models, RequestOptions options) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("models", models == null ? Collections.emptyList() : models);
        return http.json("POST", "/api/scanner-request/" + id + "/saving-database", body, noRetry(options));
    }

    public JsonNode saveToDatabase(long id, List<? extends Map<String, ?>> models) {
        return saveToDatabase(id, models, null);
    }

    // ---------------------------------------------------------------- documenti

    /**
     * Scarica il PDF di una ricerca documentale (da {@code result.pdf_path}) su un file o in una
     * cartella esistente (il nome arriva dal server, ripulito da eventuali percorsi).
     */
    public DownloadedFile downloadDocument(JsonNode request, Path to, RequestOptions options) {
        return http.download(pdfPath(request), to, options);
    }

    public DownloadedFile downloadDocument(JsonNode request, Path to) {
        return downloadDocument(request, to, null);
    }

    /** Scarica il PDF di una ricerca tipizzata su un file o in una cartella esistente. */
    public DownloadedFile downloadDocument(ScannerRequest request, Path to, RequestOptions options) {
        return downloadDocument(request.raw(), to, options);
    }

    public DownloadedFile downloadDocument(ScannerRequest request, Path to) {
        return downloadDocument(request.raw(), to, null);
    }

    /** Scarica il PDF di una ricerca tipizzata su un OutputStream (che resta aperto). */
    public DownloadedFile downloadDocument(ScannerRequest request, OutputStream to) {
        return downloadDocument(request.raw(), to, null);
    }

    /**
     * Scarica la nota di trascrizione di un atto trovato da atto-compravenduto (da
     * {@code atto.pdfPath()}): utile quando gli atti del mese sono piu' d'uno.
     */
    public DownloadedFile downloadDocument(Atto atto, Path to, RequestOptions options) {
        return downloadDocument(atto == null ? null : atto.pdfPath(), to, options);
    }

    public DownloadedFile downloadDocument(Atto atto, Path to) {
        return downloadDocument(atto, to, null);
    }

    /** Come sopra, da un path o URL del documento. */
    public DownloadedFile downloadDocument(String pathOrUrl, Path to, RequestOptions options) {
        return http.download(checkPath(pathOrUrl), to, options);
    }

    public DownloadedFile downloadDocument(String pathOrUrl, Path to) {
        return downloadDocument(pathOrUrl, to, null);
    }

    /** Scarica il PDF su un OutputStream (che resta aperto). */
    public DownloadedFile downloadDocument(JsonNode request, OutputStream to, RequestOptions options) {
        return http.download(pdfPath(request), to, options);
    }

    public DownloadedFile downloadDocument(JsonNode request, OutputStream to) {
        return downloadDocument(request, to, null);
    }

    public DownloadedFile downloadDocument(String pathOrUrl, OutputStream to, RequestOptions options) {
        return http.download(checkPath(pathOrUrl), to, options);
    }

    public DownloadedFile downloadDocument(String pathOrUrl, OutputStream to) {
        return downloadDocument(pathOrUrl, to, null);
    }

    /** Senza destinazione: lo stream resta aperto in {@link DownloadedFile#body()} (da chiudere). */
    public DownloadedFile downloadDocument(JsonNode request) {
        return http.download(pdfPath(request), (RequestOptions) null);
    }

    public DownloadedFile downloadDocument(String pathOrUrl) {
        return http.download(checkPath(pathOrUrl), (RequestOptions) null);
    }

    private static String pdfPath(JsonNode request) {
        JsonNode result = request == null ? null : request.get("result");
        String path = result != null && result.isObject() ? Utils.text(result, "pdf_path") : null;
        return checkPath(path);
    }

    private static String checkPath(String path) {
        if (path == null || path.isEmpty()) {
            throw new DokicasaException("La richiesta non ha un documento da scaricare (result.pdf_path vuoto)", "NO_DOCUMENT");
        }
        return path;
    }

    // ---------------------------------------------------------------- attesa

    /** {@link #waitFor(long, ScanOptions)} con le opzioni di default. */
    public JsonNode waitFor(long id) {
        return waitFor(id, null);
    }

    /**
     * Aspetta che la ricerca arrivi a uno stato finale e restituisce la richiesta completa.
     *
     * <p>Polling con intervalli crescenti (default da 2 a 15 secondi, fattore 1.5). Errori di rete
     * e 5xx passeggeri sono tollerati fino a maxConsecutiveErrors; un 4xx definitivo chiude subito.
     *
     * <p>Ricerche con {@code with_owners}: dopo SUCCESS, se {@code owners_lookup} non e' ancora
     * finale (PENDING/RUNNING), l'attesa continua con lo stesso timeout e lo stesso polling finche'
     * arriva a DONE, TOO_MANY_UNITS, INSUFFICIENT_FUNDS o NO_UNITS (nessuna eccezione: la ricerca
     * e' riuscita, lo stato dei proprietari si legge con {@link #ownersLookup}). Con
     * {@code waitForOwners(false)} restituisce gia' a SUCCESS.
     *
     * <p>Annullare o scadere l'attesa non ferma la ricerca: va avanti lato server e si riprende
     * con un nuovo {@code waitFor(id)}.
     *
     * @throws ScanFailedException ricerca finita in ERROR o CANCELLED (con throwOnFailure)
     * @throws TimeoutException    attesa scaduta
     * @throws AbortException      annullata
     * @throws ApiException        errore definitivo dell'API
     */
    public JsonNode waitFor(long id, ScanOptions options) {
        ScanOptions opts = options == null ? ScanOptions.defaults() : options;
        PollingConfig poll = config.polling();
        long timeoutMs = opts.timeout().toMillis();
        int maxErrors = opts.maxConsecutiveErrors();
        Predicate<ProgressEvent> onProgress = opts.onProgress();
        CancellationToken cancellation = opts.cancellation();
        RequestOptions requestOptions = RequestOptions.cancellable(cancellation);
        // dopo SUCCESS, in attesa dei proprietari: si legge la richiesta completa invece dello stato
        boolean waitingOwners = false;

        long deadline = http.now() + timeoutMs;
        long[] interval = {poll.intervalMs()};
        int errors = 0;
        String lastProgress = null;

        while (true) {
            if (cancellation != null) {
                cancellation.throwIfCancelled();
            }
            try {
                if (waitingOwners) {
                    JsonNode request = get(id, requestOptions);
                    errors = 0;
                    OwnersLookup owners = OwnersLookup.from(request).orElse(null);
                    JsonNode ownersRaw = owners != null ? owners.toJson() : pendingBlock();
                    String key = "owners:" + ownersRaw;
                    if (!key.equals(lastProgress)) {
                        lastProgress = key;
                        String status = Utils.text(request, "status");
                        notifyProgress(onProgress, new ProgressEvent(id, status != null ? status : "SUCCESS", 100, ownersRaw));
                    }
                    if (owners != null && owners.isFinal()) {
                        return request;
                    }
                } else {
                    JsonNode info = status(id, requestOptions);
                    errors = 0;
                    JsonNode statusNode = info.get("status");
                    String status = statusNode != null && statusNode.isTextual() ? statusNode.asText() : "";
                    double percentage = percentage(info.get("percentage"));

                    // avanzamenti uguali consecutivi non si ripetono
                    String key = status + ":" + percentage;
                    if (!key.equals(lastProgress)) {
                        lastProgress = key;
                        notifyProgress(onProgress, new ProgressEvent(id, status, percentage, null));
                    }

                    if (ScannerRequestStatus.isFinalStatus(status)) {
                        JsonNode request = get(id, requestOptions);
                        if ("SUCCESS".equals(Utils.text(request, "status"))) {
                            OwnersLookup owners = OwnersLookup.from(request).orElse(null);
                            // si aspetta solo se il server ha messo owners_lookup non finale:
                            // senza il campo (es. list-addresses senza address_value) si torna subito
                            if (!opts.waitForOwners() || owners == null || owners.isFinal()) {
                                return request;
                            }
                            // ricerca finita, proprietari ancora in arrivo: si continua ad aspettare
                            waitingOwners = true;
                            lastProgress = "owners:" + owners.toJson();
                        } else if (!opts.throwOnFailure()) {
                            return request;
                        } else {
                            throw new ScanFailedException(request);
                        }
                    }
                }
            } catch (AbortException | ScanFailedException e) {
                throw e;
            } catch (ApiException e) {
                // 4xx definitivi (es. richiesta di un altro utente, inesistente): inutile insistere
                if (e.getStatus() < 500 && e.getStatus() != 408 && e.getStatus() != 429) {
                    throw e;
                }
                countError(id, e, ++errors, maxErrors);
            } catch (DokicasaException e) {
                countError(id, e, ++errors, maxErrors);
            }

            sleepOrTimeout(id, deadline, timeoutMs, interval, cancellation, waitingOwners);
        }
    }

    private static JsonNode pendingBlock() {
        ObjectNode node = Json.nodes().objectNode();
        node.put("status", OwnersLookup.PENDING);
        return node;
    }

    private static double percentage(JsonNode node) {
        if (node == null || node.isNull()) {
            return 0;
        }
        if (node.isNumber()) {
            return node.asDouble();
        }
        if (node.isTextual() && Utils.isNumeric(node.asText().trim())) {
            return Double.parseDouble(node.asText().trim());
        }
        return 0;
    }

    private static void notifyProgress(Predicate<ProgressEvent> onProgress, ProgressEvent event) {
        if (onProgress != null && !onProgress.test(event)) {
            throw new AbortException("Attesa annullata da onProgress");
        }
    }

    /**
     * Pausa prima del prossimo controllo, con il polling che rallenta da solo; TimeoutException se
     * la pausa supererebbe la scadenza.
     */
    private void sleepOrTimeout(long id, long deadline, long timeoutMs, long[] interval, CancellationToken cancellation, boolean waitingOwners) {
        PollingConfig poll = config.polling();
        long delay = interval[0];
        interval[0] = Math.min(Math.round(interval[0] * poll.backoffFactor()), poll.maxIntervalMs());
        long left = deadline - http.now();
        if (left <= 0 || delay >= left) {
            if (left > 0) {
                http.sleep(left, cancellation);
            }
            String message = waitingOwners
                    ? "La ricerca #%d e' conclusa ma i proprietari non sono arrivati entro %d secondi"
                    : "La ricerca #%d non si e' conclusa entro %d secondi";
            throw new TimeoutException(String.format(message, id, Math.round(timeoutMs / 1000.0)));
        }
        http.sleep(delay, cancellation);
    }

    private void countError(long id, DokicasaException e, int errors, int maxErrors) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("id", id);
        context.put("errors", errors);
        context.put("error", e.getMessage());
        config.logger().log(Level.WARNING, "[dokicasa] errore controllando la ricerca", context);
        if (errors >= maxErrors) {
            throw e;
        }
    }

    // ---------------------------------------------------------------- proprietari (with_owners)

    /**
     * Stato dei proprietari ({@code owners_lookup}) da una richiesta (get/run/wait) o da una pagina
     * di results(). Vuoto se la ricerca non aveva {@code with_owners}.
     */
    public Optional<OwnersLookup> ownersLookup(JsonNode requestOrResults) {
        return OwnersLookup.from(requestOrResults);
    }

    /**
     * Le unita' della ricerca con i loro proprietari, pagina dopo pagina:
     * {@code for (UnitWithOwners u : dk.scanner().unitsWithOwners(id)) u.unit(); u.owners();}.
     */
    public Iterable<UnitWithOwners> unitsWithOwners(long id, Map<String, ?> query, RequestOptions options) {
        Iterable<JsonNode> rows = iterateResults(id, query, options);
        return () -> {
            Iterator<JsonNode> it = rows.iterator();
            return new Iterator<UnitWithOwners>() {
                private UnitWithOwners next;

                @Override
                public boolean hasNext() {
                    while (next == null && it.hasNext()) {
                        JsonNode row = it.next();
                        if (row != null && row.isObject()) {
                            next = new UnitWithOwners(row, ownersOf(row));
                        }
                    }
                    return next != null;
                }

                @Override
                public UnitWithOwners next() {
                    if (!hasNext()) {
                        throw new NoSuchElementException();
                    }
                    UnitWithOwners current = next;
                    next = null;
                    return current;
                }
            };
        };
    }

    public Iterable<UnitWithOwners> unitsWithOwners(long id) {
        return unitsWithOwners(id, null, null);
    }

    /**
     * Proprietari di una riga di results() ({@code immobile.soggetti}; accetta anche l'immobile
     * stesso). Lista vuota se non ce ne sono o se non sono stati cercati.
     */
    public List<JsonNode> ownersOf(JsonNode row) {
        if (row == null || !row.isObject()) {
            return Collections.emptyList();
        }
        JsonNode immobile = row.get("immobile") != null && row.get("immobile").isObject() ? row.get("immobile") : row;
        JsonNode owners = immobile.get("soggetti");
        if (owners == null || !owners.isContainerNode()) {
            return Collections.emptyList();
        }
        List<JsonNode> list = new ArrayList<>();
        for (JsonNode owner : owners) {
            if (owner.isObject()) {
                list.add(owner);
            }
        }
        return Collections.unmodifiableList(list);
    }

    // ---------------------------------------------------------------- interni

    private static RequestOptions noRetry(RequestOptions options) {
        return (options == null ? RequestOptions.none() : options).toBuilder().retry(false).build();
    }

    /** Stato del servizio per tipo; lancia ServiceUnavailableException se e' fermo. */
    private void assertAvailable(String type, CancellationToken cancellation) {
        JsonNode health = http.json("GET", "/api/scanner/health", null, RequestOptions.cancellable(cancellation));
        String key = HEALTH_ALIAS.getOrDefault(type, type).toUpperCase(Locale.ROOT);
        JsonNode types = health.get("types") != null && health.get("types").isObject() ? health.get("types") : Json.nodes().objectNode();
        JsonNode typeInfo = types.get(key) != null && types.get(key).isObject() ? types.get(key)
                : (types.get(type) != null && types.get(type).isObject() ? types.get(type) : Json.nodes().objectNode());
        String typeStatus = Utils.text(typeInfo, "status");
        JsonNode maintenance = health.get("maintenance") != null && health.get("maintenance").isObject() ? health.get("maintenance") : Json.nodes().objectNode();
        JsonNode accepting = health.get("accepting_requests");
        boolean notAccepting = accepting != null && accepting.isBoolean() && !accepting.asBoolean();

        if (notAccepting || truthy(maintenance.get("scanner_blocked")) || "down".equals(typeStatus)) {
            JsonNode keyInfo = types.get(key) != null && types.get(key).isObject() ? types.get(key) : Json.nodes().objectNode();
            String reason = Utils.text(keyInfo, "reason");
            if (reason == null) {
                reason = Utils.text(health, "status");
            }
            throw new ServiceUnavailableException(
                    String.format("Servizio non disponibile per %s: %s", type, reason == null ? "" : reason),
                    "SERVICE_DOWN", 503, health, "GET", http.url("/api/scanner/health"));
        }
    }

    /** Come empty() di PHP, al contrario. */
    private static boolean truthy(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return false;
        }
        if (node.isBoolean()) {
            return node.asBoolean();
        }
        if (node.isNumber()) {
            return node.asDouble() != 0;
        }
        if (node.isTextual()) {
            return !node.asText().isEmpty() && !node.asText().equals("0");
        }
        return node.size() > 0;
    }

    /** Iteratore pigro sulle pagine di results(). */
    private final class ResultsIterator implements Iterator<JsonNode> {
        private final long id;
        private final Map<String, Object> query;
        private final RequestOptions options;
        private Iterator<JsonNode> current = Collections.emptyIterator();
        private long page;
        private boolean finished;

        ResultsIterator(long id, Map<String, Object> query, RequestOptions options) {
            this.id = id;
            this.query = query;
            this.options = options;
            Long start = Utils.longValue(query.get("page") == null ? null : Json.toTree(query.get("page")));
            this.page = start == null ? 1 : start;
        }

        @Override
        public boolean hasNext() {
            while (!current.hasNext() && !finished) {
                fetch();
            }
            return current.hasNext();
        }

        @Override
        public JsonNode next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return current.next();
        }

        private void fetch() {
            Map<String, Object> q = new LinkedHashMap<>();
            q.put("page", page);
            for (Map.Entry<String, Object> e : query.entrySet()) {
                if (!"page".equals(e.getKey())) {
                    q.put(e.getKey(), e.getValue());
                }
            }
            JsonNode res = results(id, q, options);
            JsonNode data = res.get("data");
            List<JsonNode> rows = new ArrayList<>();
            if (data != null && data.isContainerNode()) {
                data.forEach(rows::add);
            }
            current = rows.iterator();
            Long lastPage = Utils.longValue(res.get("last_page"));
            long last = lastPage == null ? 0 : lastPage;
            if (last == 0 || page >= last || rows.isEmpty()) {
                finished = true;
            }
            page++;
        }
    }
}
