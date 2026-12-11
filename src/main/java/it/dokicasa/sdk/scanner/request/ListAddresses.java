// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import java.util.List;

/**
 * Ricerca per indirizzo (passo 1: vie trovate, passo 2: unita' della via).
 *
 * <p>POST /api/scanner/list-addresses
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().addressValue(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(ListAddresses.builder().indirizzo("Via del Corso").comune("Roma").provincia("RM").build());
 * }</pre>
 */
public final class ListAddresses extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("indirizzo", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("address_value", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("numero_civico", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "false", CatastoType.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("with_owners", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("owners_max_units", Kind.INTEGER, "false", null, null, null, null, null, null, 1, 200, null, null)
    );

    private ListAddresses(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code indirizzo}, {@code comune}, {@code provincia}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static ListAddresses fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.LIST_ADDRESSES;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Via o piazza */
    public String indirizzo() {
        return (String) value("indirizzo");
    }

    /** Comune */
    public String comune() {
        return (String) value("comune");
    }

    /** Sigla della provincia */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Passo 2: la chiave della via scelta fra quelle del passo 1 */
    public String addressValue() {
        return (String) value("address_value");
    }

    /** Numero civico */
    public String numeroCivico() {
        return (String) value("numero_civico");
    }

    /** Fabbricati o terreni */
    public CatastoType searchCatastoType() {
        return (CatastoType) value("search_catasto_type");
    }

    /** Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') */
    public Boolean withOwners() {
        return (Boolean) value("with_owners");
    }

    /** Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) */
    public Integer ownersMaxUnits() {
        return (Integer) value("owners_max_units");
    }

    /** Builder di {@link ListAddresses}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, ListAddresses> {
        private Builder() {
        }

        /** Via o piazza */
        public Builder indirizzo(String indirizzo) {
            return set("indirizzo", indirizzo);
        }

        /** Comune */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Sigla della provincia */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Passo 2: la chiave della via scelta fra quelle del passo 1 */
        public Builder addressValue(String addressValue) {
            return set("address_value", addressValue);
        }

        /** Numero civico */
        public Builder numeroCivico(String numeroCivico) {
            return set("numero_civico", numeroCivico);
        }

        /** Fabbricati o terreni */
        public Builder searchCatastoType(CatastoType searchCatastoType) {
            return set("search_catasto_type", searchCatastoType);
        }

        /** Fabbricati o terreni, come stringa ("F" o minuscolo). */
        public Builder searchCatastoType(String searchCatastoType) {
            return setEnum("search_catasto_type", CatastoType.class, searchCatastoType);
        }

        /** Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') */
        public Builder withOwners(Boolean withOwners) {
            return set("with_owners", withOwners);
        }

        /** Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) */
        public Builder ownersMaxUnits(Integer ownersMaxUnits) {
            return set("owners_max_units", ownersMaxUnits);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected ListAddresses create() {
            return new ListAddresses(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.LIST_ADDRESSES;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
