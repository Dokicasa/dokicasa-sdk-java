package it.dokicasa.sdk;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Stati della ricerca dei proprietari ({@code owners_lookup}) chiesta con {@code with_owners}.
 * PENDING e RUNNING sono transitori; DONE, TOO_MANY_UNITS, INSUFFICIENT_FUNDS, NO_UNITS ed ERROR finali.
 */
public enum OwnersLookupStatus implements ApiValue {
    PENDING("PENDING"),
    RUNNING("RUNNING"),
    DONE("DONE"),
    TOO_MANY_UNITS("TOO_MANY_UNITS"),
    INSUFFICIENT_FUNDS("INSUFFICIENT_FUNDS"),
    NO_UNITS("NO_UNITS"),
    ERROR("ERROR");

    /** Stati finali. */
    public static final Set<String> FINAL_STATUSES = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList("DONE", "TOO_MANY_UNITS", "INSUFFICIENT_FUNDS", "NO_UNITS", "ERROR")));

    private final String value;

    OwnersLookupStatus(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String value() {
        return value;
    }

    /** true se lo stato e' finale. */
    public boolean isFinal() {
        return FINAL_STATUSES.contains(value);
    }

    /** true se il valore (stringa o enum) e' uno stato finale; false per null o valori sconosciuti. */
    public static boolean isFinalStatus(Object status) {
        if (status instanceof OwnersLookupStatus) {
            return ((OwnersLookupStatus) status).isFinal();
        }
        return status instanceof String && FINAL_STATUSES.contains(status);
    }

    /** Stato dal valore dell'API, o null se sconosciuto. */
    public static OwnersLookupStatus tryFrom(String value) {
        for (OwnersLookupStatus s : values()) {
            if (s.value.equals(value)) {
                return s;
            }
        }
        return null;
    }
}
