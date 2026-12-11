# Tipi di ricerca

<!-- GENERATO da spec/scanner.json: non modificare a mano. -->

Una classe per ogni tipo, in `it.dokicasa.sdk.scanner.request`, con il suo builder: i parametri
obbligatori sono controllati da `build()`, che lancia `InvalidRequestException` prima di qualsiasi
chiamata. Tutti i builder hanno in piu' `webhook()`, `callback()`, `forceRefresh()` ed `extra()`
(salvo dove indicato). Tra parentesi i valori minimo e massimo.

Specifica: versione 2026-12-11.

| Classe | Tipo API | Cosa fa |
|---|---|---|
| [`Catasto`](#catasto) | `catasto` | Unita' immobiliari di una particella, con i dati catastali |
| [`ElencoImmobili`](#elencoimmobili) | `elenco-immobili` | Elenco immobili di una particella in PDF |
| [`IntestatariCatasto`](#intestataricatasto) | `intestatari-catasto` | Intestatari (proprietari) di un'unita' immobiliare |
| [`VisuraCatasto`](#visuracatasto) | `visura-catasto` | Visura catastale di un immobile in PDF |
| [`VisuraTaxData`](#visurataxdata) | `visura-tax-data` | Visura catastale per soggetto (codice fiscale o partita IVA) in PDF |
| [`TaxData`](#taxdata) | `tax-data` | Immobili intestati a un codice fiscale o a una partita IVA |
| [`IspezioneCatasto`](#ispezionecatasto) | `ispezione-catasto` | Ispezione ipotecaria su un immobile |
| [`IspezioneTaxData`](#ispezionetaxdata) | `ispezione-tax-data` | Ispezione ipotecaria su un soggetto |
| [`NotaCatasto`](#notacatasto) | `nota-catasto` | Nota di trascrizione o iscrizione su un immobile |
| [`NotaTaxData`](#notataxdata) | `nota-tax-data` | Nota di trascrizione o iscrizione su un soggetto |
| [`MappaCatasto`](#mappacatasto) | `mappa-catasto` | Estratto di mappa catastale in PDF |
| [`MappaSezioni`](#mappasezioni) | `mappa-sezioni` | Sezioni di un comune e in quale cade la particella (gratuita) |
| [`ElaboratoPlanimetrico`](#elaboratoplanimetrico) | `elaborato-planimetrico` | Elaborato planimetrico (due passi: elenco, poi documento) |
| [`SearchFiscalCode`](#searchfiscalcode) | `search-fiscal-code` | Trova il codice fiscale di una persona da nome e cognome |
| [`SearchCompany`](#searchcompany) | `search-company` | Trova un'azienda dalla ragione sociale |
| [`ImmobiliByName`](#immobilibyname) | `immobili-by-name` | Immobili di una persona da nome e cognome (passo 1: scelta dell'omonimo) |
| [`ListAddresses`](#listaddresses) | `list-addresses` | Ricerca per indirizzo (passo 1: vie trovate, passo 2: unita' della via) |
| [`BulkListAddresses`](#bulklistaddresses) | `bulk-list-addresses` | Censimento di zona (piu' vie, o proprietari degli immobili) |
| [`AttoCompravenduto`](#attocompravenduto) | `atto-compravenduto` | Ricerca dell'atto di una compravendita da mese, anno e particella (visure storiche dei subalterni, poi la nota di trascrizione). Prezzo fisso a ricerca |

## Catasto

Unita' immobiliari di una particella, con i dati catastali. `POST /api/scanner/catasto`, risultato: `UnitsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String |  | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `searchCatastoType()` | `search_catasto_type` | CatastoType | si | Fabbricati o terreni |
| `sezione()` | `sezione` | String |  | Sezione censuaria, per i comuni divisi in sezioni |
| `sezioneComune()` | `sezione_comune` | String |  | Sezione del comune, per i comuni divisi in sezioni |
| `withOwners()` | `with_owners` | Boolean |  | Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') |
| `ownersMaxUnits()` | `owners_max_units` | Integer (1-200) |  | Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) |

## ElencoImmobili

Elenco immobili di una particella in PDF. `POST /api/scanner/elenco-immobili`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String |  | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `searchCatastoType()` | `search_catasto_type` | CatastoType | si | Fabbricati o terreni |
| `sezione()` | `sezione` | String |  | Sezione censuaria, per i comuni divisi in sezioni |
| `sezioneComune()` | `sezione_comune` | String |  | Sezione del comune, per i comuni divisi in sezioni |

## IntestatariCatasto

Intestatari (proprietari) di un'unita' immobiliare. `POST /api/scanner/intestatari-catasto`, risultato: `OwnersResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `searchCatastoType()` | `search_catasto_type` | CatastoType | si | Fabbricati o terreni |
| `sezione()` | `sezione` | String |  | Sezione censuaria, per i comuni divisi in sezioni |
| `sezioneComune()` | `sezione_comune` | String |  | Sezione del comune, per i comuni divisi in sezioni |

## VisuraCatasto

Visura catastale di un immobile in PDF. `POST /api/scanner/visura-catasto`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `tipoVisura()` | `tipo_visura` | TipoVisura | si | Tipo di visura |
| `searchCatastoType()` | `search_catasto_type` | CatastoType |  | Fabbricati o terreni |
| `enableMultiStep()` | `enable_multi_step` | Boolean |  | Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) |
| `selectedValue()` | `selected_value` | String |  | Passo 2: il valore scelto fra quelli proposti |

## VisuraTaxData

Visura catastale per soggetto (codice fiscale o partita IVA) in PDF. `POST /api/scanner/visura-tax-data`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `taxCode()` | `tax_code` | String | se manca `selected_value` | Codice fiscale o partita IVA |
| `selectedValue()` | `selected_value` | String |  | In alternativa al codice fiscale: il value di una riga di search-fiscal-code o search-company |
| `provincia()` | `provincia` | String | si | Sigla della provincia |
| `comune()` | `comune` | String |  | Comune |
| `tipoVisura()` | `tipo_visura` | TipoVisura | si | Tipo di visura |
| `storica()` | `storica` | Boolean |  | Visura storica (non con COMPLETA) |
| `situazioneAl()` | `situazione_al` | String |  | Situazione a una data (AAAA-MM-GG, dal 1900 a oggi) |
| `searchCatastoType()` | `search_catasto_type` | SubjectCatastoType |  | Fabbricati, terreni o entrambi |

## TaxData

Immobili intestati a un codice fiscale o a una partita IVA. `POST /api/scanner/tax-data`, risultato: `UnitsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `taxCode()` | `tax_code` | String | si | Codice fiscale (16 caratteri) o partita IVA (11 cifre) |
| `provincia()` | `provincia` | String |  | Sigla della provincia, per limitare la ricerca |
| `comune()` | `comune` | String |  | Comune (con il nome serve anche la provincia) |
| `searchCatastoType()` | `search_catasto_type` | SubjectCatastoType |  | Fabbricati, terreni o entrambi |

## IspezioneCatasto

Ispezione ipotecaria su un immobile. `POST /api/scanner/ispezione-catasto`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `enableMultiStep()` | `enable_multi_step` | Boolean |  | Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) |
| `selectedValue()` | `selected_value` | String |  | Passo 2: il valore scelto fra quelli proposti |

## IspezioneTaxData

Ispezione ipotecaria su un soggetto. `POST /api/scanner/ispezione-tax-data`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `taxCode()` | `tax_code` | String | si | Codice fiscale o partita IVA |
| `comune()` | `comune` | String | si | Comune, per trovare la conservatoria |
| `provincia()` | `provincia` | String | si | Sigla della provincia, per trovare la conservatoria |

## NotaCatasto

Nota di trascrizione o iscrizione su un immobile. `POST /api/scanner/nota-catasto`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `numeroRegistroParticolare()` | `numero_registro_particolare` | String | si | Numero di registro particolare |
| `annoRegistro()` | `anno_registro` | String | si | Anno di registro |
| `tipoNota()` | `tipo_nota` | TipoNota | si | Tipo di nota |
| `searchCatastoType()` | `search_catasto_type` | CatastoType | si | Fabbricati o terreni |
| `enableMultiStep()` | `enable_multi_step` | Boolean |  | Se la particella e' cambiata, chiede di scegliere invece di fallire (needs_selection) |
| `selectedValue()` | `selected_value` | String |  | Passo 2: il valore scelto fra quelli proposti |

## NotaTaxData

Nota di trascrizione o iscrizione su un soggetto. `POST /api/scanner/nota-tax-data`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `taxData()` | `tax_data` | String | si | Codice fiscale o partita IVA |
| `comune()` | `comune` | String | si | Comune |
| `provincia()` | `provincia` | String | si | Sigla della provincia |
| `numeroRegistroParticolare()` | `numero_registro_particolare` | String | si | Numero di registro particolare |
| `annoRegistro()` | `anno_registro` | String | si | Anno di registro |
| `tipoNota()` | `tipo_nota` | TipoNota | si | Tipo di nota |

## MappaCatasto

Estratto di mappa catastale in PDF. `POST /api/scanner/mappa-catasto`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `sezione()` | `sezione` | String |  | Sezione |
| `tipoRichiesta()` | `tipo_richiesta` | MappaTipoRichiesta | si | Mappa attuale o storica |
| `tipoFoglio()` | `tipo_foglio` | TipoFoglio | si | Foglio intero o mappe limitrofe |
| `formato()` | `formato` | FormatoMappa | si | Formato (A4 non ammesso con il foglio intero) |

## MappaSezioni

Sezioni di un comune e in quale cade la particella (gratuita). `POST /api/scanner/mappa-sezioni`, risultato: `SectionsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |

## ElaboratoPlanimetrico

Elaborato planimetrico (due passi: elenco, poi documento). `POST /api/scanner/elaborato-planimetrico`, risultato: `PdfResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `subalterno()` | `subalterno` | String |  | Subalterno |
| `elaboratoPlanimetrico()` | `elaborato_planimetrico` | String |  | Passo 2: l'elaborato scelto dall'elenco del passo 1 |
| `formato()` | `formato` | FormatoElaborato | con `elaborato_planimetrico` | Formato (passo 2) |
| `tipoRichiesta()` | `tipo_richiesta` | ElaboratoTipoRichiesta | con `elaborato_planimetrico` | Cosa chiedere (passo 2) |

## SearchFiscalCode

Trova il codice fiscale di una persona da nome e cognome. `POST /api/scanner/search-fiscal-code`, risultato: `PeopleResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `firstName()` | `first_name` | String | si | Nome |
| `lastName()` | `last_name` | String | si | Cognome |
| `provincia()` | `provincia` | String |  | Sigla della provincia (senza: tutta Italia) |
| `birthDate()` | `birth_date` | String |  | Data di nascita (AAAA-MM-GG) |

## SearchCompany

Trova un'azienda dalla ragione sociale. `POST /api/scanner/search-company`, risultato: `CompaniesResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `companyName()` | `company_name` | String | si | Ragione sociale |
| `provincia()` | `provincia` | String |  | Sigla della provincia |

## ImmobiliByName

Immobili di una persona da nome e cognome (passo 1: scelta dell'omonimo). `POST /api/scanner/immobili-by-name`, risultato: `UnitsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `firstName()` | `first_name` | String | si | Nome |
| `lastName()` | `last_name` | String | si | Cognome |
| `selectedValue()` | `selected_value` | String |  | Passo 2: il value dell'omonimo scelto |
| `searchCatastoType()` | `search_catasto_type` | SubjectCatastoType |  | Fabbricati, terreni o entrambi |

## ListAddresses

Ricerca per indirizzo (passo 1: vie trovate, passo 2: unita' della via). `POST /api/scanner/list-addresses`, risultato: `UnitsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `indirizzo()` | `indirizzo` | String | si | Via o piazza |
| `comune()` | `comune` | String | si | Comune |
| `provincia()` | `provincia` | String | si | Sigla della provincia |
| `addressValue()` | `address_value` | String |  | Passo 2: la chiave della via scelta fra quelle del passo 1 |
| `numeroCivico()` | `numero_civico` | String |  | Numero civico |
| `searchCatastoType()` | `search_catasto_type` | CatastoType |  | Fabbricati o terreni |
| `withOwners()` | `with_owners` | Boolean |  | Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') |
| `ownersMaxUnits()` | `owners_max_units` | Integer (1-200) |  | Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) |

## BulkListAddresses

Censimento di zona (piu' vie, o proprietari degli immobili). `POST /api/scanner/bulk-list-addresses`, risultato: `UnitsResult`.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `searchMode()` | `search_mode` | SearchMode |  | Modalita' del censimento (senza: censimento di zona semplice) |

## AttoCompravenduto

Ricerca dell'atto di una compravendita da mese, anno e particella (visure storiche dei subalterni, poi la nota di trascrizione). Prezzo fisso a ricerca. `POST /api/scanner/atto-compravenduto`, risultato: `AttoCompravendutoResult`.

Senza `forceRefresh()`: questa ricerca non li accetta.

| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|---|
| `month()` | `month` | Integer (1-12) | si | Mese della vendita (1-12) |
| `year()` | `year` | Integer (da 1970) | si | Anno della vendita |
| `comune()` | `comune` | String | si | Comune: nome, codice ISTAT o codice catastale (es. H501) |
| `provincia()` | `provincia` | String | si | Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) |
| `foglio()` | `foglio` | String | si | Foglio |
| `particella()` | `particella` | String | si | Particella |
| `sezione()` | `sezione` | String |  | Sezione |
| `sezioneComune()` | `sezione_comune` | String |  | Sezione urbana (es. Napoli, Genova) |
| `subalterni()` | `subalterni` | List&lt;String&gt;, al massimo 60 |  | Subalterni da controllare, nell'ordine in cui leggerli. Senza, si leggono tutti quelli della particella |
| `otherUnits()` | `other_units` | Boolean |  | Solo con subalterni: se l'atto non e' tra quelli, prosegue con gli altri della particella |
| `includeNote()` | `include_note` | Boolean |  | Con false si ferma agli estremi letti in visura e non scarica la nota (pdf_path null) |
| `categoria()` | `categoria` | String |  | Dati della vendita, tutti facoltativi: fanno leggere prima i subalterni piu' simili, nessuno viene escluso. Categoria catastale: A/2, A02 o A2 |
| `tipologia()` | `tipologia` | Tipologia |  | In alternativa alla categoria, se non la si conosce |
| `classe()` | `classe` | String |  | Classe catastale |
| `vani()` | `vani` | BigDecimal (0.5-100) |  | Consistenza in vani catastali |
| `superficie()` | `superficie` | BigDecimal (1-100000) |  | Superficie in mq |
| `rendita()` | `rendita` | BigDecimal (da 0.01) |  | Rendita catastale in euro |
| `prezzo()` | `prezzo` | BigDecimal (da 1) |  | Prezzo della vendita: distingue box e cantine dalle abitazioni quando mancano categoria e tipologia |
| `indirizzo()` | `indirizzo` | String |  | Indirizzo |
| `civico()` | `civico` | String |  | Numero civico |
| `scala()` | `scala` | String |  | Scala |
| `piano()` | `piano` | String |  | Piano: T per terra, S1 per primo interrato |
| `interno()` | `interno` | String |  | Interno |

## Valori ammessi

### CatastoType

Catasto da interrogare. `it.dokicasa.sdk.scanner.enums.CatastoType`

| Costante | Valore | Significato |
|---|---|---|
| `FABBRICATI` | `F` | Fabbricati |
| `TERRENI` | `T` | Terreni |

### SubjectCatastoType

Catasto da interrogare per un soggetto. `it.dokicasa.sdk.scanner.enums.SubjectCatastoType`

| Costante | Valore | Significato |
|---|---|---|
| `ENTRAMBI` | `E` | Entrambi |
| `FABBRICATI` | `F` | Fabbricati |
| `TERRENI` | `T` | Terreni |

### TipoVisura

Tipo di visura. `it.dokicasa.sdk.scanner.enums.TipoVisura`

| Costante | Valore | Significato |
|---|---|---|
| `ANALITICA` | `ANALITICA` | Analitica |
| `SINTETICA` | `SINTETICA` | Sintetica |
| `COMPLETA` | `COMPLETA` | Completa |

### TipoNota

Tipo di nota. `it.dokicasa.sdk.scanner.enums.TipoNota`

| Costante | Valore | Significato |
|---|---|---|
| `TRASCRIZIONI` | `TRASCRIZIONI` | Trascrizioni |
| `ISCRIZIONI` | `ISCRIZIONI` | Iscrizioni |
| `ANNOTAZIONI` | `ANNOTAZIONI` | Annotazioni |
| `PRIVILEGI_AGRARI` | `PRIVILEGI_AGRARI` | Privilegi agrari |
| `PRIVILEGI_SPECIALI` | `PRIVILEGI_SPECIALI` | Privilegi speciali |
| `PRIVILEGI_MINERARI` | `PRIVILEGI_MINERARI` | Privilegi minerari |

### MappaTipoRichiesta

Mappa attuale o storica. `it.dokicasa.sdk.scanner.enums.MappaTipoRichiesta`

| Costante | Valore | Significato |
|---|---|---|
| `ATTUALITA` | `ATTUALITA` | Attuale |
| `STORICA` | `STORICA` | Storica |

### TipoFoglio

Foglio intero o mappe limitrofe. `it.dokicasa.sdk.scanner.enums.TipoFoglio`

| Costante | Valore | Significato |
|---|---|---|
| `INTERO` | `INTERO` | Foglio intero |
| `MAPPE_LIMITROFE` | `MAPPE_LIMITROFE` | Mappe limitrofe |

### FormatoMappa

Formato della mappa (A4 non ammesso con il foglio intero). `it.dokicasa.sdk.scanner.enums.FormatoMappa`

| Costante | Valore | Significato |
|---|---|---|
| `A3` | `A3` | A3 |
| `A4` | `A4` | A4 |
| `SCALA_ORIGINARIA` | `SCALA_ORIGINARIA` | Scala originaria |

### FormatoElaborato

Formato dell'elaborato planimetrico. `it.dokicasa.sdk.scanner.enums.FormatoElaborato`

| Costante | Valore | Significato |
|---|---|---|
| `A3` | `A3` | A3 |
| `A4` | `A4` | A4 |

### ElaboratoTipoRichiesta

Cosa chiedere dell'elaborato planimetrico. `it.dokicasa.sdk.scanner.enums.ElaboratoTipoRichiesta`

| Costante | Valore | Significato |
|---|---|---|
| `ELENCO_SUBALTERNI` | `ELENCO_SUBALTERNI` | Elenco subalterni |
| `ELABORATO_PLANIMETRICO` | `ELABORATO_PLANIMETRICO` | Elaborato planimetrico |

### SearchMode

Modalita' del censimento. `it.dokicasa.sdk.scanner.enums.SearchMode`

| Costante | Valore | Significato |
|---|---|---|
| `PROPERTY_OWNERS` | `PROPERTY_OWNERS` | Proprietari degli immobili |
| `MULTI_ADDRESS` | `MULTI_ADDRESS` | Piu' vie in una ricerca |

### ScanStatus

Stato della ricerca. `it.dokicasa.sdk.ScannerRequestStatus`

| Costante | Valore | Significato |
|---|---|---|
| `ENQUEUED` | `ENQUEUED` | In coda |
| `WAITING` | `WAITING` | In attesa |
| `SCANNING` | `SCANNING` | In corso |
| `PENDING_CALLBACK` | `PENDING_CALLBACK` | In attesa del fornitore |
| `SUCCESS` | `SUCCESS` | Completata |
| `ERROR` | `ERROR` | Fallita |
| `CANCELLED` | `CANCELLED` | Annullata (soggetto o documento non trovato) |

### Tipologia

Tipologia dell'immobile venduto (in alternativa alla categoria catastale). `it.dokicasa.sdk.scanner.enums.Tipologia`

| Costante | Valore | Significato |
|---|---|---|
| `APPARTAMENTO` | `appartamento` | Appartamento |
| `VILLA` | `villa` | Villa |
| `UFFICIO` | `ufficio` | Ufficio |
| `NEGOZIO` | `negozio` | Negozio |
| `MAGAZZINO` | `magazzino` | Magazzino |
| `CANTINA` | `cantina` | Cantina |
| `LABORATORIO` | `laboratorio` | Laboratorio |
| `BOX` | `box` | Box |
| `POSTO_AUTO` | `posto_auto` | Posto auto |
| `TETTOIA` | `tettoia` | Tettoia |
| `CAPANNONE` | `capannone` | Capannone |

### AttoStage

Fase della ricerca atto da compravenduto. `it.dokicasa.sdk.scanner.enums.AttoStage`

| Costante | Valore | Significato |
|---|---|---|
| `LISTING` | `LISTING` | Elenco dei subalterni |
| `VISURE` | `VISURE` | Lettura delle visure storiche |
| `NOTES` | `NOTES` | Scarico dell'atto |
| `DONE` | `DONE` | Conclusa |

### AttoUnitStatus

Stato della visura di un subalterno. `it.dokicasa.sdk.scanner.enums.AttoUnitStatus`

| Costante | Valore | Significato |
|---|---|---|
| `PENDING` | `PENDING` | Da leggere |
| `DISPATCHED` | `DISPATCHED` | In lettura |
| `DONE` | `DONE` | Letta |
| `FAILED` | `FAILED` | Non scaricata |
| `UNREADABLE` | `UNREADABLE` | Non leggibile |

### NotaStatus

Stato dello scarico della nota di un atto. `it.dokicasa.sdk.scanner.enums.NotaStatus`

| Costante | Valore | Significato |
|---|---|---|
| `NOT_REQUESTED` | `NOT_REQUESTED` | Non richiesta (include_note false) |
| `SKIPPED` | `SKIPPED` | Saltata (atto gia' trovato) |
| `NOT_AVAILABLE` | `NOT_AVAILABLE` | Dati insufficienti per la nota |
| `DISPATCHED` | `DISPATCHED` | In scarico |
| `DONE` | `DONE` | Scaricata |
| `FAILED` | `FAILED` | Non scaricata |

### OwnersLookupStatus

Stato della ricerca dei proprietari (with_owners). `it.dokicasa.sdk.OwnersLookupStatus`

| Costante | Valore | Significato |
|---|---|---|
| `PENDING` | `PENDING` | In attesa |
| `RUNNING` | `RUNNING` | In corso |
| `DONE` | `DONE` | Completata |
| `INSUFFICIENT_FUNDS` | `INSUFFICIENT_FUNDS` | Credito insufficiente |
| `TOO_MANY_UNITS` | `TOO_MANY_UNITS` | Troppe unita' |
| `NO_UNITS` | `NO_UNITS` | Nessuna unita' |
| `ERROR` | `ERROR` | Errore |
