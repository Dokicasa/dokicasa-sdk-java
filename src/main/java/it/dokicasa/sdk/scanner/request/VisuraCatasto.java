// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import java.util.List;

/**
 * Visura catastale di un immobile in PDF.
 *
 * <p>POST /api/scanner/visura-catasto
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().selectedValue(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").tipoVisura(TipoVisura.ANALITICA).build());
 * }</pre>
 */
public final class VisuraCatasto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("tipo_visura", Kind.ENUM, "true", TipoVisura.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^(?!0+$)[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre, diverso da 0", null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "false", CatastoType.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("enable_multi_step", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("selected_value", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null)
    );

    private VisuraCatasto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}, {@code tipoVisura}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static VisuraCatasto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.VISURA_CATASTO;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
    public String comune() {
        return (String) value("comune");
    }

    /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Foglio */
    public String foglio() {
        return (String) value("foglio");
    }

    /** Particella */
    public String particella() {
        return (String) value("particella");
    }

    /** Tipo di visura */
    public TipoVisura tipoVisura() {
        return (TipoVisura) value("tipo_visura");
    }

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Fabbricati o terreni */
    public CatastoType searchCatastoType() {
        return (CatastoType) value("search_catasto_type");
    }

    /** Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) */
    public Boolean enableMultiStep() {
        return (Boolean) value("enable_multi_step");
    }

    /** Passo 2: il valore scelto fra quelli proposti */
    public String selectedValue() {
        return (String) value("selected_value");
    }

    /** Builder di {@link VisuraCatasto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, VisuraCatasto> {
        private Builder() {
        }

        /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Foglio */
        public Builder foglio(String foglio) {
            return set("foglio", foglio);
        }

        /** Particella */
        public Builder particella(String particella) {
            return set("particella", particella);
        }

        /** Tipo di visura */
        public Builder tipoVisura(TipoVisura tipoVisura) {
            return set("tipo_visura", tipoVisura);
        }

        /** Tipo di visura, come stringa ("ANALITICA" o minuscolo). */
        public Builder tipoVisura(String tipoVisura) {
            return setEnum("tipo_visura", TipoVisura.class, tipoVisura);
        }

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
        }

        /** Fabbricati o terreni */
        public Builder searchCatastoType(CatastoType searchCatastoType) {
            return set("search_catasto_type", searchCatastoType);
        }

        /** Fabbricati o terreni, come stringa ("F" o minuscolo). */
        public Builder searchCatastoType(String searchCatastoType) {
            return setEnum("search_catasto_type", CatastoType.class, searchCatastoType);
        }

        /** Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) */
        public Builder enableMultiStep(Boolean enableMultiStep) {
            return set("enable_multi_step", enableMultiStep);
        }

        /** Passo 2: il valore scelto fra quelli proposti */
        public Builder selectedValue(String selectedValue) {
            return set("selected_value", selectedValue);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected VisuraCatasto create() {
            return new VisuraCatasto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.VISURA_CATASTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
