// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.SearchMode;
import java.util.List;

/**
 * Censimento di zona (piu' vie, o proprietari degli immobili).
 *
 * <p>POST /api/scanner/bulk-list-addresses
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(BulkListAddresses.builder().build());
 * }</pre>
 */
public final class BulkListAddresses extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("search_mode", Kind.ENUM, "false", SearchMode.class, null, null, null, null, null, null, null, null, null)
    );

    private BulkListAddresses(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono . */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static BulkListAddresses fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.BULK_LIST_ADDRESSES;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Modalita' del censimento (senza: censimento di zona semplice) */
    public SearchMode searchMode() {
        return (SearchMode) value("search_mode");
    }

    /** Builder di {@link BulkListAddresses}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, BulkListAddresses> {
        private Builder() {
        }

        /** Modalita' del censimento (senza: censimento di zona semplice) */
        public Builder searchMode(SearchMode searchMode) {
            return set("search_mode", searchMode);
        }

        /** Modalita' del censimento (senza: censimento di zona semplice), come stringa ("PROPERTY_OWNERS" o minuscolo). */
        public Builder searchMode(String searchMode) {
            return setEnum("search_mode", SearchMode.class, searchMode);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected BulkListAddresses create() {
            return new BulkListAddresses(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.BULK_LIST_ADDRESSES;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
