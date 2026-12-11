<p>
  <a href="https://jitpack.io/#Dokicasa/dokicasa-sdk-java"><img alt="JitPack" src="https://jitpack.io/v/Dokicasa/dokicasa-sdk-java.svg"></a>
  <img alt="Java" src="https://img.shields.io/badge/Java-11%2B-00C9B7?logo=openjdk&logoColor=white">
  <img alt="HTTP" src="https://img.shields.io/badge/HTTP-java.net.http-00C9B7">
  <img alt="dipendenze" src="https://img.shields.io/badge/dipendenze-solo%20Jackson-00C9B7">
  <img alt="licenza" src="https://img.shields.io/badge/licenza-MIT-00C9B7">
  <img alt="test" src="https://img.shields.io/badge/test-237%20passati-2EA44F">
  <a href="https://docs.dokicasa.it/market-scanner"><img alt="docs" src="https://img.shields.io/badge/docs-docs.dokicasa.it-0B3B5C"></a>
</p>

**[Javadoc](https://docs.dokicasa.it/sdk/java/0.3.0/index.html)** · **[Tutti i tipi di ricerca](docs/ricerche.md)** · **[API Market Scanner](https://docs.dokicasa.it/market-scanner)** · **[Sandbox e token di prova](https://docs.dokicasa.it/market-scanner#test)** · **[Esempi](examples/)** · **[Changelog](CHANGELOG.md)**

# dokicasa-sdk-java

SDK Java ufficiale del [Market Scanner](https://docs.dokicasa.it/market-scanner) di DokiCasa: catasto,
visure, ispezioni ipotecarie, censimenti di zona e monitoraggi. Lancia la ricerca, ne segue
l'avanzamento con un polling che rallenta da solo e restituisce il risultato. Ritentativi,
`Retry-After`, timeout, annullamento, errori tipizzati e verifica dei webhook sono già gestiti.

**Tutto tipizzato.** Ogni tipo di ricerca ha la sua classe con un builder (`VisuraCatasto`,
`ListAddresses`, `TaxData`...) ed enum per i valori ammessi; ogni risposta è un modello con gli
accessori (`pdfUrl()`, `owners()`, `rendita()`...). L'IDE suggerisce tutto, e un parametro
sbagliato si scopre in `build()`, **prima** della chiamata, senza spendere.

È il porting dell'SDK PHP [`dokicasa/dokicasa-php`](https://github.com/Dokicasa/dokicasa-sdk-php) e
dell'SDK JavaScript [`@dokicasa/sdk`](https://docs.dokicasa.it/market-scanner-sdk): stessi metodi,
stessi nomi, stesse regole su ritentativi ed errori.

| | |
|---|---|
| **Coordinate** | `it.dokicasa:dokicasa-sdk-java:0.3.0` (Maven Central) |
| **Java** | 11 o successivo |
| **HTTP** | `java.net.http.HttpClient` del JDK, nessuna libreria esterna |
| **Dipendenze** | solo `com.fasterxml.jackson.core:jackson-databind` |
| **Base URL** | `https://api.dokicasa.it` (produzione), `https://api-dev.dokicasa.it` (sandbox) |
| **Auth** | la tua API key, come `Authorization: Bearer` (la mette l'SDK) |

> **Prima di tutto, la sandbox.** Con `.environment(Environment.SANDBOX)` l'SDK usa
> `api-dev.dokicasa.it`: stesse API della produzione, ma dati di esempio e nessun costo. La chiave di
> prova è nella pagina del [Market Scanner](https://docs.dokicasa.it/market-scanner#test).

## Installazione

Il pacchetto è su Maven Central: `it.dokicasa:dokicasa-sdk-java`. Serve Java 11 o successivo,
l'unica dipendenza è Jackson.

**Maven**

```xml
<dependency>
    <groupId>it.dokicasa</groupId>
    <artifactId>dokicasa-sdk-java</artifactId>
    <version>0.3.0</version>
</dependency>
```

**Gradle (Groovy)**

```groovy
dependencies {
    implementation 'it.dokicasa:dokicasa-sdk-java:0.3.0'
}
```

**Gradle (Kotlin)**

```kotlin
dependencies {
    implementation("it.dokicasa:dokicasa-sdk-java:0.3.0")
}
```

In alternativa lo stesso pacchetto si prende da [JitPack](https://jitpack.io/#Dokicasa/dokicasa-sdk-java),
che lo compila dal repository GitHub: repository `https://jitpack.io` e dipendenza
`com.github.Dokicasa:dokicasa-sdk-java:v0.3.0`.

## Avvio rapido

```java
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Environment;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.request.VisuraCatasto;
import java.nio.file.Path;

DokicasaClient dk = DokicasaClient.builder()
        .apiKey(System.getenv("DOKICASA_API_KEY"))   // se manca, l'SDK legge da solo DOKICASA_API_KEY
        .environment(Environment.SANDBOX)            // PRODUCTION quando sei pronto
        .build();

ScannerRequest visura = dk.scanner().run(VisuraCatasto.builder()
        .comune("Roma")
        .provincia("RM")
        .foglio("123")
        .particella("45")
        .tipoVisura(TipoVisura.ANALITICA)
        .build());

if (visura.isSuccessful()) {
    dk.scanner().downloadDocument(visura, Path.of("visura.pdf"));   // scritto a blocchi
}
```

`run` lancia la ricerca, aspetta che finisca e restituisce un modello `ScannerRequest`. Per lanciarla
e aspettarla in due momenti diversi (es. lancio nella richiesta web, attesa in un job) usa `create`
e poi `waitFor`:

```java
ScanCreated created = dk.scanner().create(richiesta);      // created.id()
// ... piu' tardi, anche in un altro processo
ScannerRequest visura = dk.scanner().waitFor(created, ScanOptions.builder()
        .onProgress(p -> System.out.printf("%s %.0f%%%n", p.status(), p.percentage()))
        .build());
```

> **In produzione le ricerche costano.** Ogni `run` / `create` in produzione è una ricerca vera e
> consuma credito. L'SDK **non rilancia mai da solo una ricerca**: ritenta solo le letture.

Le richieste tipizzate restituiscono modelli con gli accessori; chi preferisce `Params` e `JsonNode`
può continuare a usarli (vedi [Stile con Params e JsonNode](#stile-con-params-e-jsonnode)).

Il client è immutabile e thread-safe: se ne crea uno e lo si condivide (in Spring, un `@Bean`).
Non tiene risorse da chiudere.

## Configurazione

Di solito basta la API key. Ogni altro valore è configurabile:

```java
DokicasaClient dk = DokicasaClient.builder()
        .apiKey("xxx")                              // oppure .tokenSupplier(() -> leggiLaChiave())
        .environment(Environment.PRODUCTION)        // PRODUCTION | SANDBOX (o "production" / "sandbox")
        .baseUrl("https://api.dokicasa.it")         // sovrascrive l'ambiente (es. un tuo proxy)
        .timeout(Duration.ofSeconds(60))            // timeout di ogni chiamata
        .retry(RetryConfig.builder().maxRetries(3).baseDelayMs(500).maxDelayMs(10_000)
                .methods("GET", "HEAD").statuses(408, 425, 429, 500, 502, 503, 504).build())   // oppure .disableRetry()
        .polling(PollingConfig.builder().intervalMs(2000).maxIntervalMs(15_000).backoffFactor(1.5).build())
        .header("X-Correlation-Id", "abc")
        .logger(DokicasaLogger.jul())               // java.util.logging, oppure una lambda verso SLF4J
        .onRequest(req -> Map.of("X-Trace", UUID.randomUUID().toString()))   // può aggiungere header
        .onResponse(res -> metriche.record(res.status(), res.durationMs()))
        .build();
```

| Opzione | Default | A cosa serve |
|---|---|---|
| `apiKey` / `tokenSupplier` | `DOKICASA_API_KEY` | Autenticazione. `tokenSupplier` viene chiamato a ogni richiesta (chiavi rinnovabili). |
| `environment` | `PRODUCTION` | Sceglie l'URL dell'API. |
| `timeout` | 60 secondi | Timeout di ogni chiamata HTTP (connessione al massimo 10 secondi). |
| `retry` | 3 ritentativi sulle letture | Su rete giù, timeout, 429 e 5xx, rispettando `Retry-After` (al massimo `maxDelayMs` x 6). Backoff esponenziale con jitter. |
| `polling` | da 2 a 15 secondi, x 1.5 | Le attese lunghe rallentano da sole. |
| `actingUser` | - | Partner SSO: chiamate per conto di un utente ([vedi sotto](#partner-sso)). |
| `trustedHosts` | - | Host extra a cui mandare la API key sugli URL assoluti (oltre a quello del `baseUrl` e a `*.dokicasa.it` in https). |
| `logger` | nessun log | Ritentativi ed errori passeggeri durante le attese. |
| `transport` | `JdkHttpTransport` | Trasporto HTTP sostituibile (proxy, `HttpClient` già configurato, test). |

La API key non compare mai nei messaggi d'errore, nei log né nei dati passati a `onRequest` /
`onResponse` (l'header `Authorization` arriva come `Bearer ***`). Non va mai a host diversi da
quelli fidati, nemmeno seguendo un redirect.

## Ricerche

Ogni tipo di ricerca ha la sua classe in `it.dokicasa.sdk.scanner.request`, con un builder: i
parametri obbligatori li controlla `build()`. **L'elenco completo, con tutti i parametri e i valori
ammessi, è in [docs/ricerche.md](docs/ricerche.md)**; ogni metodo è documentato anche nel
[Javadoc](https://docs.dokicasa.it/sdk/java/0.3.0/index.html).

| Classe | Cosa fa |
|---|---|
| `VisuraCatasto` | Visura catastale di un immobile (PDF) |
| `VisuraTaxData` | Visura per codice fiscale o partita IVA (PDF) |
| `IntestatariCatasto` | Intestatari di un'unità immobiliare |
| `Catasto` | Unità immobiliari di una particella |
| `ListAddresses` | Ricerca per indirizzo (vie, poi unità della via) |
| `TaxData` | Immobili di un codice fiscale o partita IVA |
| `ImmobiliByName` | Immobili di una persona da nome e cognome |
| `SearchFiscalCode` / `SearchCompany` | Trova una persona o un'azienda |
| `IspezioneCatasto` / `IspezioneTaxData` | Ispezione ipotecaria (PDF) |
| `NotaCatasto` / `NotaTaxData` | Nota di trascrizione o iscrizione (PDF) |
| `MappaCatasto` / `MappaSezioni` / `ElaboratoPlanimetrico` / `ElencoImmobili` | Mappe ed elaborati (PDF) |
| `BulkListAddresses` | Censimento di zona |
| `AttoCompravenduto` | Atto di una compravendita da mese, anno e particella (PDF della nota) |

```java
ScannerRequest intestatari = dk.scanner().run(IntestatariCatasto.builder()
        .comune("Roma").provincia("RM").foglio("123").particella("45")
        .searchCatastoType(CatastoType.FABBRICATI)
        .subalterno("7")
        .build());
for (Owner owner : intestatari.owners()) {
    System.out.println(owner.nomeCognome() + " " + owner.quota());   // MARIO ROSSI 1/2
}

ScannerRequest immobili = dk.scanner().run(TaxData.builder().taxCode("RSSMRA80A01H501U").build());

MappaCatasto mappa = MappaCatasto.builder()
        .comune("Roma").provincia("RM").foglio("123").particella("45")
        .tipoRichiesta(MappaTipoRichiesta.ATTUALITA)
        .tipoFoglio(TipoFoglio.INTERO)
        .formato(FormatoMappa.A3)
        .build();
```

**Le richieste sono immutabili e thread-safe.** `toBuilder()` parte da una richiesta per variarla:

```java
VisuraCatasto base = VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45")
        .tipoVisura(TipoVisura.ANALITICA).build();
VisuraCatasto sub7 = base.toBuilder().subalterno("7").webhook("https://tuosito.it/webhook/dokicasa").build();
```

Tutti i builder hanno anche `webhook()`, `callback()`, `forceRefresh()` ed `extra(nome, valore)` per un
parametro nuovo dell'API che l'SDK non conosce ancora (`AttoCompravenduto` non accetta `forceRefresh()`). Gli enum si passano anche come stringa
(`.tipoVisura("analitica")`).

**Gli errori si scoprono prima di spendere.** Obbligatori mancanti, formati sbagliati (foglio,
particella, subalterno, date), valori non ammessi e combinazioni vietate (es. mappa A4 con il foglio
intero) lanciano `InvalidRequestException` in `build()`: nessuna richiesta parte.

```java
try {
    VisuraCatasto.builder().comune("Roma").provincia("RM").foglio("12345").particella("45")
            .tipoVisura(TipoVisura.ANALITICA).build();
} catch (InvalidRequestException e) {
    e.errors();   // {foglio=Foglio: da 1 a 4 caratteri, lettere o cifre}
}
```

### Le risposte

`run()`, `waitFor()` e `find(id)` restituiscono uno `ScannerRequest`:

| Metodo | Cosa restituisce |
|---|---|
| `id()`, `status()`, `percentage()`, `createdAt()`, `finishedAt()` | i dati della ricerca (`status()` è l'enum `ScannerRequestStatus`, le date `OffsetDateTime`) |
| `isSuccessful()`, `isFailed()`, `isFinal()`, `isNegative()` | lo stato in una riga (`isNegative()`: nessuna formalità trovata) |
| `pdf()`, `pdfUrl()` | il documento delle ricerche PDF |
| `owners()` | gli intestatari (`IntestatariCatasto`) |
| `people()` / `companies()` | persone e aziende trovate (`SearchFiscalCode`, `SearchCompany`) |
| `addresses()` | le vie del passo 1 di `ListAddresses` |
| `needsSelection()`, `choices()`, `parcelChoices()` | la scelta richiesta nelle ricerche in più passi (omonimi; immobili o note delle visure, ispezioni e note) |
| `sections()` | le sezioni del comune (`MappaSezioni`) |
| `attoCompravenduto()` | avanzamento e atti trovati (`AttoCompravenduto`) |
| `ownersLookup()` | l'avanzamento dei proprietari (`with_owners`) |
| `raw()`, `get("campo.annidato")` | il `JsonNode` dell'API così com'è, anche i campi che l'SDK non conosce |

I modelli sono immutabili e tolleranti: un campo mancante o scritto in modo inatteso dà `null`, mai
un'eccezione. Gli importi sono `BigDecimal`, anche quando l'API li scrive all'italiana (`"1.239,50"`).

### Le unità immobiliari

Le ricerche che trovano unità (`Catasto`, `ListAddresses`, `TaxData`, `ImmobiliByName`, censimenti) si
leggono tutte con `units()`: l'SDK le prende dal risultato o pagina per pagina da `/results`, a
seconda di dove le mette l'API.

```java
ScannerRequest ricerca = dk.scanner().run(Catasto.builder().comune("Roma").foglio("123").particella("45")
        .searchCatastoType(CatastoType.FABBRICATI).build());

for (Unit unit : dk.scanner().units(ricerca)) {
    System.out.println(unit.cadastralReference() + " " + unit.categoria() + " " + unit.rendita());
    // Fg. 123 Part. 45 Sub. 7 A/2 1239.50
    if (unit.isSuppressed()) {
        continue;
    }
    for (UnitOwner owner : unit.owners()) {   // con .withOwners(true)
        System.out.println("  " + owner.nomeCognome() + " " + owner.quota());
    }
}
```

### Ricerche in più passi

Alcune ricerche propongono prima delle scelte: si guarda il risultato e si rilancia la stessa
richiesta con il valore scelto.

```java
// Ricerca per indirizzo: passo 1 le vie, passo 2 le unita' della via scelta
ListAddresses cerca = ListAddresses.builder().indirizzo("Via del Corso").comune("Roma").provincia("RM").build();
Map<String, String> vie = dk.scanner().run(cerca).addresses();   // {53766##VIA DEL CORSO=VIA DEL CORSO, ...}
ScannerRequest via = dk.scanner().run(cerca.toBuilder()
        .addressValue(vie.keySet().iterator().next())
        .numeroCivico("10")
        .build());

// Immobili da nome e cognome: passo 1 gli omonimi
ImmobiliByName persona = ImmobiliByName.builder().firstName("Mario").lastName("Rossi").build();
ScannerRequest passo1 = dk.scanner().run(persona);
if (passo1.needsSelection()) {
    Person scelta = passo1.choices().get(0);                     // codiceFiscale(), dataNascita(), ...
    ScannerRequest passo2 = dk.scanner().run(persona.toBuilder().selectedValue(scelta.value()).build());
}

// Visura (o ispezione, nota) con la particella cambiata: gli immobili fra cui scegliere
ScannerRequest visura = dk.scanner().run(richiesta.toBuilder().enableMultiStep(true).build());
if (visura.needsSelection()) {
    Choice scelta = visura.parcelChoices().get(0);               // label(), foglio(), subalterno()...
    visura = dk.scanner().run(richiesta.toBuilder().selectedValue(scelta.value()).build());
}
```

`value()` va rimandato identico, così com'è: l'SDK non lo tocca.

### Atto da compravenduto

Dal mese e anno di una vendita e dalla particella, la ricerca legge le visure storiche dei
subalterni e scarica la nota di trascrizione dell'atto. I dati della vendita (categoria, vani,
superficie, rendita, prezzo...) sono facoltativi: fanno leggere prima i subalterni più simili.
Può durare diversi minuti: meglio `create` e poi `waitFor` con un timeout largo.

```java
AttoCompravenduto richiesta = AttoCompravenduto.builder()
        .month(7).year(2026)
        .comune("Genova").provincia("GE").foglio("12").particella("345")
        .subalterni("1", "4")              // facoltativo, al massimo 60; senza, tutti quelli della particella
        .categoria("A/2").vani(5.5)        // facoltativi: decidono solo l'ordine di lettura
        .build();

ScanCreated created = dk.scanner().create(richiesta);
ScannerRequest ricerca = dk.scanner().waitFor(created, ScanOptions.builder()
        .timeout(Duration.ofMinutes(60))
        .onProgress(p -> System.out.printf("%s %.0f%%%n", p.status(), p.percentage()))
        .build());

AttoCompravendutoResult esito = ricerca.attoCompravenduto();
if (Boolean.TRUE.equals(esito.found())) {          // null finche' la ricerca gira, false se nel mese non c'e' un atto
    for (Atto atto : esito.atti().values()) {      // chiave "registro/anno", le compravendite per prime
        System.out.println(atto.date() + " " + atto.description() + " notaio " + atto.notary());
    }
    dk.scanner().downloadDocument(ricerca, Path.of("atto.pdf"));   // l'atto scelto (pdfPath())
}
```

Durante l'attesa `find(id).attoCompravenduto()` dà la fase (`stage()`: `LISTING`, `VISURE`, `NOTES`,
`DONE`), `unitsChecked()` su `unitsTotal()` e lo stato di ogni subalterno in `units()`. Un singolo
atto si scarica anche con `dk.scanner().downloadDocument(atto, Path.of("..."))`.

### Stile con Params e JsonNode

Lo stile della versione 0.1 funziona come prima: tipo, `Params` e risposta `JsonNode`.

```java
JsonNode visura = dk.scanner().run(ScanType.VISURA_CATASTO, Params.of("comune", "Roma", "provincia", "RM",
        "foglio", "123", "particella", "45", "tipo_visura", "ANALITICA"));
visura.path("result").path("pdf_path").asText();
```

Per passare al nuovo stile un pezzo alla volta:

| Prima | Adesso |
|---|---|
| `run(ScanType.VISURA_CATASTO, Params.of(...))` | `run(VisuraCatasto.builder()...build())` oppure `run(VisuraCatasto.fromParams(Params.of(...)))` |
| `"SUCCESS".equals(r.get("status").asText())` | `r.isSuccessful()` |
| `r.path("result").path("pdf_path").asText()` | `r.pdfUrl()` |
| `r.path("result").path("intestatari")` | `r.owners()` |
| `iterateResults(id)` | `units(ricerca)` |
| `get(id)` | `find(id)` |
| `waitFor(id)` | `waitFor(created)` con lo `ScanCreated` di `create()` |
| un modello, ma serve il `JsonNode` | `r.raw()` |

`fromParams()` accetta le stesse mappe di prima e le controlla: è il modo più rapido per portare
un'integrazione esistente sul nuovo stile.

**Risultati, documenti, export.**

```java
JsonNode req = dk.scanner().get(id);                                    // richiesta completa
for (JsonNode immobile : dk.scanner().iterateResults(id, Params.of("filters", Params.of("categoria", List.of("A/2"))))) {
    // le pagine si leggono man mano che si scorre
}
JsonNode filters = dk.scanner().filters(id).get("filters");             // valori disponibili per i filtri
dk.scanner().exportXls(id, Params.of("categoria", List.of("A/2")));     // Excel per email (a pagamento)
dk.scanner().monitor(id, Params.of("models", List.of()));               // monitora tutto (a pagamento)
```

**Download.** `downloadDocument(richiesta, dove)` accetta la richiesta (usa `result.pdf_path`) o un
path/URL. `dove` può essere un file, una cartella esistente (il nome arriva dal server, ripulito da
eventuali percorsi) o un `OutputStream`; senza `dove` restituisce lo stream della risposta, da chiudere.

```java
DownloadedFile f = dk.scanner().downloadDocument(visura, Path.of("/var/visure"));    // f.path(), f.bytes(), f.filename()
dk.scanner().downloadDocument(visura, response.getOutputStream());                    // es. dritto al browser
try (DownloadedFile s = dk.scanner().downloadDocument(visura)) {                      // s.body() (InputStream)
    s.saveTo(Path.of("copia.pdf"));
}
```

**Prima di lanciare.** Con `ScanOptions.builder().checkHealth(true)` l'SDK controlla lo stato di
Sister e, se è fermo, lancia `ServiceUnavailableException` senza creare la ricerca (e senza spendere).

**Censimento di zona e monitoraggi.**

```java
long padre = dk.census().create("MULTI_ADDRESS").get("scanner_request_id").asLong();
JsonNode candidati = dk.census().findAddresses(Params.of("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO"));
dk.census().addAddress(padre, via.merge(Params.of("address_value", valore, "numero_civico", "10")));
dk.census().waitFor(padre, ScanOptions.builder().timeoutMs(10 * 60_000).build());

JsonNode m = dk.monitorings().fromCatasto(particella.merge(Params.of("name", "Cliente Rossi", "webhook_url", url)));
dk.monitorings().list(Params.of("type", "IMMOBILE", "text", "Rossi"));
```

## Proprietari accanto a ogni unità (with_owners)

Nella ricerca per indirizzo (`list-addresses`, seconda fase con `address_value`) e in `catasto` si
possono chiedere anche i proprietari di ogni unità trovata, con due parametri:

| Parametro | | |
|---|---|---|
| `with_owners` | `boolean` | Cerca gli intestatari di ogni unità. |
| `owners_max_units` | `int` 1-200 | Unità cercate al massimo. Default 100. |

La ricerca si chiude come sempre (`SUCCESS`, addebitata, primo webhook), poi il server cerca i
proprietari unità per unità; di solito arrivano entro un minuto. `run()` e `waitFor()` aspettano
anche loro: dopo `SUCCESS` continuano finché `owners_lookup` è finale, con lo stesso timeout e lo
stesso polling. Con `waitForOwners(false)` si fermano a `SUCCESS`. Si aspetta solo se la risposta
contiene `owners_lookup` non finale: se il campo manca (per esempio `with_owners` nella prima fase di
`list-addresses`, senza `address_value`) si torna a `SUCCESS` come sempre.

```java
JsonNode req = dk.scanner().run(ScanType.LIST_ADDRESSES, via.merge(Params.of(
        "address_value", valore, "numero_civico", "10", "with_owners", true, "owners_max_units", 80)));

OwnersLookup owners = dk.scanner().ownersLookup(req).orElse(null);   // vuoto senza with_owners
if (owners != null && owners.isDone()) {
    System.out.println(owners.done() + " unità con i proprietari, " + owners.reused() + " già vostre, " + owners.failed() + " non trovate");
} else if (owners != null) {
    System.out.println("Proprietari non cercati (" + owners.status() + "): " + owners.error());   // TOO_MANY_UNITS, INSUFFICIENT_FUNDS, NO_UNITS
}

for (UnitWithOwners u : dk.scanner().unitsWithOwners(req.get("id").asLong())) {
    // u.unit() = la riga dei risultati, u.owners() = u.unit().immobile.soggetti
}
List<JsonNode> proprietari = dk.scanner().ownersOf(riga);   // da una riga di results()/iterateResults()
```

`owners_lookup` (in `get()`, `run()`, `waitFor()` e al primo livello di `results()`) vale
`{"status":"PENDING"}` finché la ricerca è in corso, poi ha `units_total`, `done`, `reused`,
`failed`, `running`, `max_units`, `error`, `completed_at`. Stati: `PENDING` e `RUNNING` (transitori),
`DONE`, `TOO_MANY_UNITS`, `INSUFFICIENT_FUNDS`, `NO_UNITS` (finali); sono costanti di `OwnersLookup`
e valori dell'enum `OwnersLookupStatus`. Gli stati finali diversi da `DONE` non lanciano eccezioni:
la ricerca è riuscita, mancano solo i proprietari. Durante l'attesa dei proprietari `onProgress`
riceve anche `ownersLookup()`.

**Costi.** Ogni unità è addebitata al prezzo partner di `intestatari-catasto`, e solo se la
ricerca dei suoi proprietari riesce. Le unità di cui lo stesso utente ha già ottenuto i proprietari
sono gratis (`reused`). Il saldo si controlla per tutte le unità insieme: se non basta non parte
nulla (`INSUFFICIENT_FUNDS`) e per i proprietari non si paga niente; lo stesso con più unità del
limite (`TOO_MANY_UNITS`). Il limite è 100 unità di default, alzabile fino a 200 con
`owners_max_units`.

Con i webhook arrivano due notifiche: vedi [Webhook](#webhook).

## Attese

`waitFor(id, opzioni)` (e `run`) controlla lo stato finché la ricerca è `SUCCESS`, `ERROR` o
`CANCELLED`, poi restituisce la richiesta completa. Il metodo si chiama `waitFor` e non `wait`
perché `wait(long)` è un metodo finale di `Object`.

| Opzione di `ScanOptions` | Default | |
|---|---|---|
| `timeout` / `timeoutMs` | 15 minuti | Poi `TimeoutException`. La ricerca continua lato server. |
| `onProgress` | - | Riceve un `ProgressEvent` (`id`, `status`, `percentage`, `source` = `polling`), solo quando cambia. |
| `onProgressWhile` | - | Come `onProgress`, ma se restituisce `false` l'attesa si annulla (`AbortException`). |
| `cancellation` | - | Un `CancellationToken`: controllato prima di ogni chiamata, durante le pause e nei download. |
| `throwOnFailure` | `true` | `ERROR`/`CANCELLED` lanciano `ScanFailedException`; con `false` restituisce la richiesta. |
| `maxConsecutiveErrors` | 5 | Errori di rete/5xx tollerati di fila. Un 4xx definitivo (404, 403...) chiude subito. |
| `waitForOwners` | `true` | Ricerche con `with_owners`: aspetta anche i proprietari. Con `false` restituisce a `SUCCESS`. |

```java
// annulla quando un flag lo dice (es. l'utente ha chiuso la pagina); il token è thread-safe
CancellationToken token = new CancellationToken(() -> cache.get("stop-" + id) != null);
try {
    dk.scanner().waitFor(id, ScanOptions.builder().cancellation(token).build());
} catch (AbortException e) {
    // la ricerca va avanti: si riprende più tardi con un nuovo waitFor(id)
}
```

`waitFor` blocca il thread che lo chiama: per non tenere occupato un thread delle richieste web
conviene lanciarlo in un executor (`CompletableFuture.supplyAsync(() -> dk.scanner().waitFor(id), pool)`)
o usare i [webhook](#webhook). Un `CancellationToken` si può annullare da un altro thread; anche
l'interruzione del thread (`Thread.interrupt()`) chiude l'attesa con `AbortException`.

## Errori

Tutte le eccezioni sono non controllate ed estendono `it.dokicasa.sdk.exception.DokicasaException`;
il codice applicativo (es. `AMOUNT_NOT_ENOUGH`) è in `getErrorCode()`. Gli errori HTTP sono
`ApiException` con `getStatus()`, `getBody()` (`JsonNode`), `getMethod()`, `getUrl()`.

| Eccezione | Quando | Extra |
|---|---|---|
| `InvalidRequestException` | parametri non validi, in `build()`, **prima** della chiamata (niente addebiti) | `errors()`, `scanType()` |
| `InsufficientFundsException` | 400 `AMOUNT_NOT_ENOUGH` | `missingAmount()`, `walletBalance()`, `totalAmount()`, `checkoutLink()` |
| `CensusInProgressException` | 400 `PENDING_CENSIMENTO` | |
| `PartnerPricingRequiredException` | 403 `PARTNER_PRICING_REQUIRED` | `scannerType()` |
| `ServiceUnavailableException` | `SISTER_FORCE_BLOCK`, `SISTER_PROBLEM`, `SEARCH_FAILED`, 503, `checkHealth` | |
| `AuthenticationException` | 401 | |
| `PermissionException` | 403 | |
| `NotFoundException` | 404 | |
| `ValidationException` | 422, e il 500 "Tax Data not valid" (`INVALID_TAX_CODE`) | `fields()`, `isDuplicate()` |
| `RateLimitException` | 429 | `retryAfterSeconds()` |
| `ServerException` | altri 5xx (dopo i ritentativi) | |
| `NetworkException` | rete, DNS, TLS | |
| `TimeoutException` | chiamata HTTP o attesa scadute | |
| `AbortException` | annullata (`CancellationToken`, `onProgressWhile` che restituisce `false`, thread interrotto) | |
| `ScanFailedException` | ricerca finita in `ERROR` (`SCAN_FAILED`) o `CANCELLED` (`SCAN_CANCELLED`) | `getRequest()` |
| `WebhookSignatureException` | firma del webhook non valida (`INVALID_SIGNATURE`) o corpo non JSON (`INVALID_PAYLOAD`) | |
| `ConfigurationException` | API key mancante, ambiente sconosciuto | |

```java
try {
    dk.scanner().run(VisuraCatasto.builder()...build());
} catch (InvalidRequestException e) {
    return e.errors().toString();                 // {foglio=...}, nessuna chiamata partita
} catch (InsufficientFundsException e) {
    return "Credito insufficiente: ricarica qui " + e.checkoutLink();
} catch (ValidationException e) {
    return e.isDuplicate() ? "Ricerca già in corso" : e.fields().toString();
} catch (ServiceUnavailableException e) {
    return "Catasto momentaneamente non disponibile";
}
```

## Webhook

Passa `webhook` (richiesta intera) o `callback` (compatta) nei parametri della ricerca: a fine
elaborazione DokiCasa fa un POST al tuo URL con l'header `Signature` = HMAC-SHA256 del corpo grezzo,
con chiave la tua API key. `Webhook.parse` verifica la firma (confronto a tempo costante) e
restituisce il JSON.

```java
JsonNode evento = Webhook.parse(corpoGrezzo, signature, apiKey);   // byte[] o String; lancia WebhookSignatureException
boolean ok = Webhook.verify(corpoGrezzo, signature, apiKey);       // solo verifica, senza eccezioni
```

**Spring Boot.** Il corpo va letto grezzo (`byte[]`), non come oggetto già convertito da Jackson:

```java
@RestController
class DokicasaWebhookController {
    private final DokicasaClient dk;
    private final String apiKey;

    DokicasaWebhookController(DokicasaClient dk, @Value("${dokicasa.api-key}") String apiKey) {
        this.dk = dk;
        this.apiKey = apiKey;
    }

    @PostMapping(value = "/dokicasa", consumes = MediaType.ALL_VALUE)
    ResponseEntity<String> hook(@RequestBody byte[] body,
                                @RequestHeader(value = Webhook.SIGNATURE_HEADER, required = false) String signature) {
        JsonNode evento;
        try {
            evento = Webhook.parse(body, signature, apiKey);
        } catch (WebhookSignatureException e) {
            return ResponseEntity.status(401).build();
        }
        JsonNode richiesta = Webhook.scannerRequest(evento).orElse(evento);
        // ... salva lo stato della ricerca richiesta.get("id")
        return ResponseEntity.ok("ok");   // 2xx anche ai doppioni (stesso id)
    }
}
```

**Con `with_owners` arrivano due webhook**, stesso URL e stessa firma: il primo
(`"event": "scanner_completed"`) a ricerca finita, con `owners_lookup` `PENDING` e `next_webhook`
che annuncia il secondo; il secondo (`"event": "owners_lookup_completed"`) quando i proprietari sono
pronti, sempre dopo il primo. Senza `with_owners` il corpo resta `{"scanner_request": {...}}`.

```java
JsonNode evento = Webhook.parse(body, signature, apiKey);
JsonNode richiesta = Webhook.scannerRequest(evento).orElseThrow();   // {"id": 123, "status": "SUCCESS", ...}

if (Webhook.isOwnersLookupCompleted(evento)) {
    OwnersLookup owners = Webhook.ownersLookup(evento).orElseThrow();   // DONE, TOO_MANY_UNITS, INSUFFICIENT_FUNDS, NO_UNITS
    for (UnitWithOwners u : dk.scanner().unitsWithOwners(richiesta.get("id").asLong())) { /* ... */ }
} else if (Webhook.expectsOwnersWebhook(evento)) {
    // ricerca pronta, i proprietari arriveranno col prossimo webhook
} else {
    // formato di sempre: ricerca conclusa
}
```

`Webhook.eventType(evento)` restituisce `scanner_completed` anche per il formato senza `event`.

La firma va calcolata sui byte **esatti** ricevuti: mai su un oggetto già convertito o su un JSON
ricodificato. L'invio viene ritentato sugli errori di rete: rispondi `2xx` anche ai doppioni (stesso
`id`). Un esempio completo senza framework è in [`examples/WebhookServer.java`](examples/WebhookServer.java).

## Partner SSO

Un partner chiama per conto dei suoi utenti con l'header `X-Dokicasa-User`. `as()` restituisce una
copia del client (stesse opzioni, stesso trasporto HTTP); l'originale non cambia.

```java
DokicasaClient agente = dk.as(ActingUser.of("wikicasa", 98765));      // wikicasa:98765
DokicasaClient agente = dk.as(ActingUser.email("mario@agenzia.it"));  // email:mario@agenzia.it
DokicasaClient agente = dk.as(Map.of("source", "wikicasa", "id", 98765));
DokicasaClient agente = dk.as("wikicasa:98765");                      // stringa già pronta
agente.account().wallet();

// oppure fisso nella configurazione, anche con un header diverso
DokicasaClient.builder().apiKey(k).actingUser(ActingUser.email("a@b.it")).actingUserHeader("X-Partner-User").build();
```

## Corrispondenza JavaScript → Java

| JavaScript (`@dokicasa/sdk`) | Java (`dokicasa-sdk-java`) |
|---|---|
| `createClient({ token })` | `DokicasaClient.builder().apiKey(...).build()` / `DokicasaClient.create(apiKey)` |
| `token`, `getToken` | `apiKey` (o env `DOKICASA_API_KEY`), `tokenSupplier` |
| `environment`, `baseUrl`, `retry`, `polling`, `headers`, `logger`, `onRequest`, `onResponse` | stessi nomi nel builder (`retry` e `polling` con `RetryConfig` / `PollingConfig`) |
| `fetch` | `transport(HttpTransport)` |
| `dk.as(user)` | `dk.as(user)` |
| `dk.scanner.create / run / get / status / results / filters / children / documents / update / delete / retry` | `dk.scanner().create / run / get / ...` (stessi nomi) |
| `dk.scanner.wait(id, opts)` | `dk.scanner().waitFor(id, ScanOptions)` |
| `for await (... of dk.scanner.iterateResults(id))` | `for (JsonNode r : dk.scanner().iterateResults(id))` |
| `dk.scanner.downloadDocument(req)` | `dk.scanner().downloadDocument(req, Path / OutputStream)` → `DownloadedFile` |
| `signal: AbortSignal` | `cancellation(CancellationToken)`, oppure `onProgressWhile` che restituisce `false` |
| `dk.census.*`, `dk.monitorings.*`, `dk.account.*`, `dk.system.*` | `dk.census()`, `dk.monitorings()`, `dk.account()`, `dk.system()` (stessi metodi; `census().wait` è `waitFor`) |
| `verifyWebhookSignature` / `parseWebhook` | `Webhook.verify` / `Webhook.parse` |
| `DokicasaError`, `ApiError`, `...Error`, `error.code` | `DokicasaException`, `ApiException`, `...Exception`, `getErrorCode()` |
| `dk.realtime`, `dk.scanner.watch`, `/react`, `/vue` | non portati: in Java l'attesa è solo polling (o webhook) |

## Esempi

In [`examples/`](examples) ci sono programmi Java a file singolo (sandbox di default,
`DOKICASA_ENV=production` per la produzione). Si lanciano con il launcher di Java 11:

```bash
./mvnw -q package -DskipTests
./mvnw -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=runtime
DOKICASA_API_KEY=... java -cp "target/dokicasa-sdk-java-0.3.0.jar:$(cat target/cp.txt)" examples/VisuraCatastale.java
```

| | |
|---|---|
| `VisuraCatastale.java` | visura con `VisuraCatasto`, avanzamento, esito negativo, download su file |
| `ImmobiliDaCodiceFiscale.java` | `TaxData` e `units()`, intestatari con `owners()` |
| `RicercaInPiuPassi.java` | vie e unità con `ListAddresses`, omonimi con `ImmobiliByName`, troppi risultati |
| `CensimentoDiZona.java` | censimento completo, risultati pagina per pagina |
| `Monitoraggi.java` | monitoraggio da dati catastali, nota, elenco, rimozione |
| `GestioneErrori.java` | ogni eccezione con il messaggio da mostrare |
| `WebhookServer.java` | ricezione e verifica dei webhook (anche i due di `with_owners`) |
| `PartnerSso.java` | chiamate per conto di un utente |
| `ProprietariPerIndirizzo.java` | `list-addresses` con `with_owners`: proprietari accanto a ogni unità |
| `AnnullamentoERipresa.java` | annullare un'attesa e riprenderla |

## Sviluppo

```bash
./mvnw -B verify                    # test unitari (trasporto finto e server HTTP locale, nessuna chiamata in rete)
./mvnw -B install -DskipTests       # jar, sorgenti e javadoc nel repository Maven locale
DOKICASA_E2E_API_KEY=... ./mvnw -B test -Dtest=SandboxE2eTest   # facoltativo, solo sandbox
```

Serve un JDK 11 o successivo (il bytecode è Java 11); Maven arriva da solo con il Maven Wrapper.

**Classi generate.** Enum, richieste e accessori dei modelli in `it.dokicasa.sdk.scanner` e
[docs/ricerche.md](docs/ricerche.md) sono generati da `spec/scanner.json`, la specifica del Market
Scanner condivisa da tutti gli SDK DokiCasa (la stessa è su
[docs.dokicasa.it/sdk/spec/scanner.json](https://docs.dokicasa.it/sdk/spec/scanner.json)). Non si
modificano a mano: la logica sta in `AbstractScanRequest`, `AbstractModel`, `ScannerRequest` e `Unit`.

```bash
tools/generate.sh --pull     # scarica l'ultima specifica e rigenera
tools/generate.sh            # rigenera dalla specifica locale
```

`GeneratedCodeTest` fallisce se le classi non corrispondono alla specifica.

## Licenza

MIT, vedi [LICENSE](LICENSE).
