# Changelog

Le versioni seguono il [versionamento semantico](https://semver.org/lang/it/).

## 0.3.0 — 11/12/2026

Nuova ricerca **atto-compravenduto** (specifica 2026-12-11). Tutto quello che c'era prima funziona
come prima.

- `AttoCompravenduto`: l'atto di una compravendita da mese, anno e particella. Parametri `month`,
  `year`, `comune`, `provincia`, `foglio`, `particella`, poi facoltativi `subalterni` (al massimo 60),
  `otherUnits`, `includeNote`, i dati della vendita (`categoria`, `tipologia`, `classe`, `vani`,
  `superficie`, `rendita`, `prezzo`, indirizzo, civico, scala, piano, interno). Non accetta
  `forceRefresh()`: impostarlo è un errore in `build()`. `ScanType.ATTO_COMPRAVENDUTO`.
- `ScannerRequest.attoCompravenduto()` restituisce `AttoCompravendutoResult`: `stage()`, `found()`
  (null finché la ricerca gira), `unitsChecked()` / `unitsTotal()`, `units()` (subalterno ->
  `AttoUnit`), `atti()` ("registro/anno" -> `Atto`), `rankedBy()`, `pdfPath()`. Il PDF si scarica
  col `downloadDocument(ricerca, ...)` di sempre; nuovo `downloadDocument(Atto, Path)` per un atto
  qualsiasi. `isNegative()` è true anche per una ricerca conclusa senza atti nel mese.
- Nuovi enum: `Tipologia` (valori minuscoli, es. `posto_auto`), `AttoStage`, `AttoUnitStatus`,
  `NotaStatus`.
- Generatore e validazione: parametri `number` (`BigDecimal`, con setter anche `double`; minimo e
  massimo anche decimali, es. vani da 0.5), parametri `list` di stringhe (varargs o `List`, copiate;
  il formato si controlla su ogni elemento e c'è il numero massimo di elementi), campi dei modelli
  `list` di scalari (`List<String>`) e `map` di modelli (`Map<String, Modello>`), interi con
  default (`long`). Le mappe vuote che l'API PHP manda come `[]` diventano mappe vuote, e le liste
  arrivate come oggetto si leggono lo stesso.
- `docs/ricerche.md` mostra minimo e massimo dei parametri numerici.
- 240 test (3 e2e saltati senza chiave sandbox).

## 0.2.2 — 01/12/2026

- `units()` legge prima `/results` e usa le unità dentro il risultato solo se `/results` è vuoto. Prima,
  se il risultato conteneva anche le unità (in sandbox), con `with_owners` restituiva le unità senza
  proprietari, che stanno solo in `/results`.
- `UnitOwner.nomeCognome()` legge anche `denominazione`: in `/results` i proprietari non hanno
  `nome_cognome`, e prima tornava null.

## 0.2.1 — 01/12/2026

- `ScannerRequest.parcelChoices()`: le scelte di visure, ispezioni e note in più passi
  (`rows_immobili`, `rows_telematiche`), come modelli `Choice` (`value()`, `label()`, `foglio()`,
  `subalterno()`...). `PdfResult` ha `rowsImmobili()` e `rowsTelematiche()`; `pdf()` riconosce
  anche un risultato con sole scelte.
- Correzione della 0.2.0: il CHANGELOG diceva che `rows_immobili` non esiste. Esiste: lo restituisce
  lo spider nelle visure in più passi e l'API lo passa così com'è.
- 226 test.

## 0.2.0 — 01/12/2026

Ricerche e risposte tipizzate. Tutto quello che c'era prima funziona come prima.

- **Una classe con builder per ogni tipo di ricerca** in `it.dokicasa.sdk.scanner.request`
  (`VisuraCatasto`, `ListAddresses`, `TaxData`, `IntestatariCatasto`... 18 in tutto), enum per i
  valori ammessi in `it.dokicasa.sdk.scanner.enums` (`TipoVisura`, `CatastoType`, `TipoNota`,
  `FormatoMappa`...), `toBuilder()` per variare una richiesta, `fromParams()` dalle mappe di prima.
  Parametri comuni: `webhook()`, `callback()`, `forceRefresh()`, `extra()`.
- **Validazione in `build()`, prima della chiamata**: obbligatori, formati catastali, date,
  lunghezze, valori ammessi e combinazioni vietate (mappa A4 con foglio intero, subalterno 0 sui
  PDF) lanciano `InvalidRequestException` con `errors()` per campo. Niente addebiti.
- **Modelli delle risposte** in `it.dokicasa.sdk.scanner.model`: `ScannerRequest` (`isSuccessful()`,
  `pdfUrl()`, `owners()`, `people()`, `companies()`, `addresses()`, `needsSelection()`, `choices()`,
  `sections()`...), `Unit`, `Owner`, `Person`, `Company`, `ScanCreated`. Immutabili e tolleranti;
  date `OffsetDateTime`, importi `BigDecimal` anche da `"1.239,50"`; `raw()` e `get("a.b")`.
- `ScannerResource`: `run(ScanRequest)` e `create(ScanRequest)` restituiscono i modelli; nuovi
  `find(id)`, `waitFor(ScanCreated)`, `units(...)` (legge le unita' da dove stanno) e
  `downloadDocument(ScannerRequest, ...)`.
- I messaggi dei 422 dicono il motivo (`foglio: ...`, "Hai già effettuato una richiesta identica").
- Correzione: lo stato `ERROR` della ricerca dei proprietari (`with_owners`) non era finale e
  l'attesa andava avanti fino al timeout. Aggiunti `OwnersLookupStatus.ERROR` e `OwnersLookup.ERROR`.
- Classi generate dalla specifica unica del Market Scanner (`spec/scanner.json`, condivisa con gli
  altri SDK) con `tools/generate.sh`; riferimento completo in `docs/ricerche.md`.
- Esempi `VisuraCatastale`, `ImmobiliDaCodiceFiscale`, `RicercaInPiuPassi` col nuovo stile.
- User-Agent `dokicasa-java/0.2.0`. 225 test.

## 0.1.0 - 01/12/2026

Prima versione: porting Java dell'SDK PHP `dokicasa/dokicasa-php` 0.2.0, senza tempo reale.

- Client `DokicasaClient` immutabile e thread-safe, configurato con un builder: ambienti
  (`PRODUCTION`, `SANDBOX`), API key da argomento, da `tokenSupplier` o da `DOKICASA_API_KEY`,
  User-Agent `dokicasa-java/0.1.0`. Bytecode Java 11, unica dipendenza `jackson-databind`.
- HTTP su `java.net.http.HttpClient` (`JdkHttpTransport`), sostituibile con `HttpTransport`.
  Redirect seguiti dall'SDK: l'header `Authorization` non passa mai a un altro host.
- Ritentativi solo sulle letture (una ricerca costa crediti), `Retry-After` rispettato e limitato
  (al massimo `maxDelayMs` x 6), backoff esponenziale con jitter. Logger facoltativo
  (`DokicasaLogger`, anche su java.util.logging), hook `onRequest` / `onResponse`; la API key non
  finisce mai in messaggi, log o hook (`Bearer ***`) e va solo agli host fidati.
- Ricerche del Market Scanner (`create`, `run`, `waitFor`, `status`, `results`, `iterateResults`
  pigro, `filters`, `children`, `documents`, `update`, `delete`, `retry`, `exportXls`,
  `exportXlsParticelle`, `monitor`, `saveToDatabase`, `downloadDocument` in streaming su file,
  cartella o `OutputStream`, con il nome del file dal server ripulito da percorsi), controllo di
  Sister prima di lanciare (`checkHealth`).
- Attese con polling che rallenta da solo (2 s, poi x 1.5 fino a 15 s), timeout, `onProgress`,
  `onProgressWhile`, annullamento con `CancellationToken` (anche da un altro thread) o con
  l'interruzione del thread.
- Proprietari accanto a ogni unità (`with_owners`): `run()` / `waitFor()` aspettano anche
  `owners_lookup` finché è finale, solo se la risposta lo contiene non finale; `OwnersLookup`,
  `OwnersLookupStatus`, `ownersLookup()`, `unitsWithOwners()`, `ownersOf()`.
- Censimenti, monitoraggi, conto (wallet, movimenti, crediti), stato del servizio e catalogo prezzi.
- Eccezioni non controllate con la stessa gerarchia e la stessa mappatura degli errori degli SDK
  PHP e JavaScript.
- Partner SSO: `dk.as(utente)` con l'header `X-Dokicasa-User`.
- Webhook: `Webhook.verify` / `Webhook.parse` (HMAC-SHA256, confronto a tempo costante) e gli
  aiuti per i due webhook di `with_owners` (`eventType`, `isOwnersLookupCompleted`,
  `expectsOwnersWebhook`).
- 10 esempi, 168 test JUnit 5 (trasporto finto e server HTTP locale), prove facoltative sulla
  sandbox con `DOKICASA_E2E_API_KEY`. Distribuzione con JitPack.
