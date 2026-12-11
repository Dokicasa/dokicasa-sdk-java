// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.enums.TipoNota;
import java.util.List;

/**
 * Nota di trascrizione o iscrizione su un immobile.
 *
 * <p>POST /api/scanner/nota-catasto
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().selectedValue(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(NotaCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").numeroRegistroParticolare("1234").annoRegistro("2020").tipoNota(TipoNota.TRASCRIZIONI).searchCatastoType(CatastoType.FABBRICATI).build());
 * }</pre>
 */
public final class NotaCatasto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("numero_registro_particolare", Kind.STRING, "true", null, null, "^[0-9]+$", "Numero di registro particolare: solo cifre", null, null, null, null, null, null),
            ParamDef.of("anno_registro", Kind.STRING, "true", null, null, "^[0-9]{4}$", "Anno di 4 cifre", null, null, null, null, null, null),
            ParamDef.of("tipo_nota", Kind.ENUM, "true", TipoNota.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "true", CatastoType.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^(?!0+$)[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre, diverso da 0", null, null, null, null, null, null),
            ParamDef.of("enable_multi_step", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("selected_value", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null)
    );

    private NotaCatasto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}, {@code numeroRegistroParticolare}, {@code annoRegistro}, {@code tipoNota}, {@code searchCatastoType}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static NotaCatasto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.NOTA_CATASTO;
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

    /** Numero di registro particolare */
    public String numeroRegistroParticolare() {
        return (String) value("numero_registro_particolare");
    }

    /** Anno di registro */
    public String annoRegistro() {
        return (String) value("anno_registro");
    }

    /** Tipo di nota */
    public TipoNota tipoNota() {
        return (TipoNota) value("tipo_nota");
    }

    /** Fabbricati o terreni */
    public CatastoType searchCatastoType() {
        return (CatastoType) value("search_catasto_type");
    }

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) */
    public Boolean enableMultiStep() {
        return (Boolean) value("enable_multi_step");
    }

    /** Passo 2: il valore scelto fra quelli proposti */
    public String selectedValue() {
        return (String) value("selected_value");
    }

    /** Builder di {@link NotaCatasto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, NotaCatasto> {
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

        /** Numero di registro particolare */
        public Builder numeroRegistroParticolare(String numeroRegistroParticolare) {
            return set("numero_registro_particolare", numeroRegistroParticolare);
        }

        /** Anno di registro */
        public Builder annoRegistro(String annoRegistro) {
            return set("anno_registro", annoRegistro);
        }

        /** Tipo di nota */
        public Builder tipoNota(TipoNota tipoNota) {
            return set("tipo_nota", tipoNota);
        }

        /** Tipo di nota, come stringa ("TRASCRIZIONI" o minuscolo). */
        public Builder tipoNota(String tipoNota) {
            return setEnum("tipo_nota", TipoNota.class, tipoNota);
        }

        /** Fabbricati o terreni */
        public Builder searchCatastoType(CatastoType searchCatastoType) {
            return set("search_catasto_type", searchCatastoType);
        }

        /** Fabbricati o terreni, come stringa ("F" o minuscolo). */
        public Builder searchCatastoType(String searchCatastoType) {
            return setEnum("search_catasto_type", CatastoType.class, searchCatastoType);
        }

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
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
        protected NotaCatasto create() {
            return new NotaCatasto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.NOTA_CATASTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
