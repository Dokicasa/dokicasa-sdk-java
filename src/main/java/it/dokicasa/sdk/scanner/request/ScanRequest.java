package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;

import java.util.Map;

/**
 * Una ricerca del Market Scanner pronta da lanciare: tipo e parametri gia' validati.
 *
 * <p>Le classi concrete ({@link VisuraCatasto}, {@link ListAddresses}, {@link TaxData}, ...) si
 * passano a {@code dk.scanner().run(...)} / {@code create(...)}. Chi ha bisogno di un tipo non
 * ancora coperto puo' implementare questa interfaccia da se'.
 */
public interface ScanRequest {
    /** Il tipo di ricerca (POST /api/scanner/{type}). */
    ScanType type();

    /** I parametri come li vuole l'API (chiavi snake_case, valori gia' convertiti). */
    Map<String, Object> toParams();
}
