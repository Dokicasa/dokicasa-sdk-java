// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.ElaboratoTipoRichiesta;
import it.dokicasa.sdk.scanner.enums.FormatoElaborato;
import java.util.List;

/**
 * Elaborato planimetrico (due passi: elenco, poi documento).
 *
 * <p>POST /api/scanner/elaborato-planimetrico
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().elaboratoPlanimetrico(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(ElaboratoPlanimetrico.builder().comune("Roma").provincia("RM").foglio("123").particella("45").build());
 * }</pre>
 */
public final class ElaboratoPlanimetrico extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^(?!0+$)[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre, diverso da 0", null, null, null, null, null, null),
            ParamDef.of("elaborato_planimetrico", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("formato", Kind.ENUM, "with:elaborato_planimetrico", FormatoElaborato.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("tipo_richiesta", Kind.ENUM, "with:elaborato_planimetrico", ElaboratoTipoRichiesta.class, null, null, null, null, null, null, null, null, null)
    );

    private ElaboratoPlanimetrico(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static ElaboratoPlanimetrico fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.ELABORATO_PLANIMETRICO;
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

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Passo 2: l'elaborato scelto dall'elenco del passo 1 */
    public String elaboratoPlanimetrico() {
        return (String) value("elaborato_planimetrico");
    }

    /** Formato (passo 2) */
    public FormatoElaborato formato() {
        return (FormatoElaborato) value("formato");
    }

    /** Cosa chiedere (passo 2) */
    public ElaboratoTipoRichiesta tipoRichiesta() {
        return (ElaboratoTipoRichiesta) value("tipo_richiesta");
    }

    /** Builder di {@link ElaboratoPlanimetrico}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, ElaboratoPlanimetrico> {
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

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
        }

        /** Passo 2: l'elaborato scelto dall'elenco del passo 1 */
        public Builder elaboratoPlanimetrico(String elaboratoPlanimetrico) {
            return set("elaborato_planimetrico", elaboratoPlanimetrico);
        }

        /** Formato (passo 2) */
        public Builder formato(FormatoElaborato formato) {
            return set("formato", formato);
        }

        /** Formato (passo 2), come stringa ("A3" o minuscolo). */
        public Builder formato(String formato) {
            return setEnum("formato", FormatoElaborato.class, formato);
        }

        /** Cosa chiedere (passo 2) */
        public Builder tipoRichiesta(ElaboratoTipoRichiesta tipoRichiesta) {
            return set("tipo_richiesta", tipoRichiesta);
        }

        /** Cosa chiedere (passo 2), come stringa ("ELENCO_SUBALTERNI" o minuscolo). */
        public Builder tipoRichiesta(String tipoRichiesta) {
            return setEnum("tipo_richiesta", ElaboratoTipoRichiesta.class, tipoRichiesta);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected ElaboratoPlanimetrico create() {
            return new ElaboratoPlanimetrico(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.ELABORATO_PLANIMETRICO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
