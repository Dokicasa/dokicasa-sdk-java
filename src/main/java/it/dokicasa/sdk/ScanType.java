package it.dokicasa.sdk;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipi di ricerca ({@code POST /api/scanner/{type}}). I metodi accettano anche la stringa.
 */
public enum ScanType implements ApiValue {
    CATASTO("catasto"),
    ELENCO_IMMOBILI("elenco-immobili"),
    INTESTATARI_CATASTO("intestatari-catasto"),
    VISURA_CATASTO("visura-catasto"),
    VISURA_TAX_DATA("visura-tax-data"),
    TAX_DATA("tax-data"),
    ISPEZIONE_CATASTO("ispezione-catasto"),
    ISPEZIONE_TAX_DATA("ispezione-tax-data"),
    NOTA_CATASTO("nota-catasto"),
    NOTA_TAX_DATA("nota-tax-data"),
    MAPPA_CATASTO("mappa-catasto"),
    MAPPA_SEZIONI("mappa-sezioni"),
    ELABORATO_PLANIMETRICO("elaborato-planimetrico"),
    SEARCH_FISCAL_CODE("search-fiscal-code"),
    SEARCH_COMPANY("search-company"),
    IMMOBILI_BY_NAME("immobili-by-name"),
    LIST_ADDRESSES("list-addresses"),
    BULK_LIST_ADDRESSES("bulk-list-addresses"),
    ATTO_COMPRAVENDUTO("atto-compravenduto");

    private final String value;

    ScanType(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String value() {
        return value;
    }

    /** Tipo dal valore dell'API (es. "visura-catasto"), o null se sconosciuto. */
    public static ScanType fromValue(String value) {
        for (ScanType type : values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        return null;
    }
}
