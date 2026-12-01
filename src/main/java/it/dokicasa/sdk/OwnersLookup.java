package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import it.dokicasa.sdk.internal.Utils;

import java.util.Optional;

/**
 * Stato della ricerca dei proprietari accanto a ogni unita' ({@code owners_lookup}), presente
 * solo nelle ricerche lanciate con {@code with_owners} (list-addresses con address_value, catasto).
 *
 * <pre>{@code
 * OwnersLookup.from(dk.scanner().get(id)).ifPresent(owners -> {   // anche da results() o da un webhook
 *     if (owners.isDone()) System.out.println(owners.done() + " unita' con i proprietari");
 * });
 * }</pre>
 */
public final class OwnersLookup {
    /** Unita' cercate al massimo se non si passa owners_max_units. */
    public static final int DEFAULT_MAX_UNITS = 100;
    /** Valore massimo accettato per owners_max_units. */
    public static final int MAX_UNITS_LIMIT = 200;

    public static final String PENDING = "PENDING";
    public static final String RUNNING = "RUNNING";
    public static final String DONE = "DONE";
    public static final String TOO_MANY_UNITS = "TOO_MANY_UNITS";
    public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";
    public static final String NO_UNITS = "NO_UNITS";
    public static final String ERROR = "ERROR";

    private final String status;
    private final Integer unitsTotal;
    private final Integer done;
    private final Integer reused;
    private final Integer failed;
    private final Integer running;
    private final Integer maxUnits;
    private final String error;
    private final String completedAt;
    private final JsonNode raw;

    private OwnersLookup(JsonNode data) {
        String s = Utils.text(data, "status");
        this.status = s != null ? s : PENDING;
        this.unitsTotal = integer(data, "units_total");
        this.done = integer(data, "done");
        this.reused = integer(data, "reused");
        this.failed = integer(data, "failed");
        this.running = integer(data, "running");
        this.maxUnits = integer(data, "max_units");
        this.error = Utils.text(data, "error");
        this.completedAt = Utils.text(data, "completed_at");
        this.raw = data.deepCopy();
    }

    /**
     * Dal JSON di {@code owners_lookup} (es. {@code {"status":"DONE","units_total":19,...}}).
     */
    public static OwnersLookup fromJson(JsonNode data) {
        return new OwnersLookup(data != null && data.isObject() ? data : it.dokicasa.sdk.internal.Json.nodes().objectNode());
    }

    /**
     * Legge {@code owners_lookup} da una richiesta (get/run/wait), da una pagina di results(),
     * da un webhook ({@code scanner_request.owners_lookup}) o dal blocco stesso.
     * Vuoto se la ricerca non aveva {@code with_owners}.
     */
    public static Optional<OwnersLookup> from(JsonNode data) {
        if (data == null || !data.isObject()) {
            return Optional.empty();
        }
        JsonNode block = data.get("owners_lookup");
        if (block != null && block.isObject()) {
            return Optional.of(fromJson(block));
        }
        JsonNode request = data.get("scanner_request");
        if (request != null && request.isObject() && request.get("owners_lookup") != null && request.get("owners_lookup").isObject()) {
            return Optional.of(fromJson(request.get("owners_lookup")));
        }
        // il blocco owners_lookup passato da solo: ha lo stato e i contatori, non l'id della richiesta
        JsonNode s = data.get("status");
        if (s != null && s.isTextual() && !data.has("id") && OwnersLookupStatus.tryFrom(s.asText()) != null) {
            return Optional.of(fromJson(data));
        }
        return Optional.empty();
    }

    private static Integer integer(JsonNode data, String key) {
        Long value = Utils.longValue(data.get(key));
        return value == null ? null : value.intValue();
    }

    /** Stato come stringa (PENDING, RUNNING, DONE, TOO_MANY_UNITS, INSUFFICIENT_FUNDS, NO_UNITS...). */
    public String status() {
        return status;
    }

    /** Stato come enum, o null se il server ne manda uno che l'SDK non conosce. */
    public OwnersLookupStatus statusEnum() {
        return OwnersLookupStatus.tryFrom(status);
    }

    public Integer unitsTotal() {
        return unitsTotal;
    }

    public Integer done() {
        return done;
    }

    public Integer reused() {
        return reused;
    }

    public Integer failed() {
        return failed;
    }

    public Integer running() {
        return running;
    }

    public Integer maxUnits() {
        return maxUnits;
    }

    /** Motivo per TOO_MANY_UNITS e INSUFFICIENT_FUNDS, altrimenti null. */
    public String error() {
        return error;
    }

    public String completedAt() {
        return completedAt;
    }

    /** true se la ricerca dei proprietari e' finita (con o senza successo). */
    public boolean isFinal() {
        return OwnersLookupStatus.isFinalStatus(status);
    }

    /** true se i proprietari sono stati cercati (DONE): si leggono dai risultati. */
    public boolean isDone() {
        return DONE.equals(status);
    }

    /**
     * true se la ricerca dei proprietari non e' partita (TOO_MANY_UNITS, INSUFFICIENT_FUNDS):
     * in questi casi non si paga nulla per i proprietari e {@link #error()} spiega il motivo.
     */
    public boolean isRejected() {
        return TOO_MANY_UNITS.equals(status) || INSUFFICIENT_FUNDS.equals(status);
    }

    /** Il JSON originale, con eventuali campi futuri (copia). */
    public JsonNode toJson() {
        return raw.deepCopy();
    }

    @Override
    public String toString() {
        return "OwnersLookup" + (raw instanceof ObjectNode ? raw.toString() : "{}");
    }
}
