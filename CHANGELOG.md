# Changelog

Le versioni seguono il [versionamento semantico](https://semver.org/lang/it/).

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
