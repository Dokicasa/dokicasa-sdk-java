package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Avanzamento di una ricerca, passato a {@code onProgress} solo quando cambia.
 * Durante l'attesa dei proprietari ({@code with_owners}) porta anche {@link #ownersLookup()}.
 */
public final class ProgressEvent {
    private final long id;
    private final String status;
    private final double percentage;
    private final JsonNode ownersLookup;

    public ProgressEvent(long id, String status, double percentage, JsonNode ownersLookup) {
        this.id = id;
        this.status = status;
        this.percentage = percentage;
        this.ownersLookup = ownersLookup;
    }

    /** Id della ricerca. */
    public long id() {
        return id;
    }

    /** Stato (ENQUEUED, SCANNING, SUCCESS...). */
    public String status() {
        return status;
    }

    /** Percentuale 0-100. */
    public double percentage() {
        return percentage;
    }

    /** Sempre "polling". */
    public String source() {
        return "polling";
    }

    /** Il blocco owners_lookup durante l'attesa dei proprietari, altrimenti null. */
    public JsonNode ownersLookup() {
        return ownersLookup;
    }

    @Override
    public String toString() {
        String pct = percentage == Math.rint(percentage) ? String.valueOf((long) percentage) : String.valueOf(percentage);
        return status + ":" + pct + (ownersLookup != null ? " owners=" + ownersLookup : "");
    }
}
