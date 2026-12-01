package it.dokicasa.sdk;

/**
 * Valore con la sua forma testuale nell'API (enum dell'SDK): finisce cosi' nel JSON e nella query.
 */
public interface ApiValue {
    /** Il valore come lo vuole l'API (es. "visura-catasto", "SUCCESS"). */
    String value();
}
