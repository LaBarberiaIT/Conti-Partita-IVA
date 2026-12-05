# Conti Partita IVA

App per tenere i conti di una partita IVA in regime forfettario: fatture con numero progressivo e PDF, spese con foto degli scontrini, rubrica clienti, imposta sostitutiva e contributi INPS calcolati per codice ATECO e cassa, scadenze degli F24 con promemoria, salvadanaio delle tasse, riepilogo per la dichiarazione ed export Excel.

Funziona nel browser, si installa sul telefono e lavora anche offline. I dati restano solo sul dispositivo: usa **Impostazioni → Scarica backup** ogni tanto e conserva il file su Drive o per email.

> Le cifre sono stime basate sulle regole 2026 del forfettario e sulle circolari INPS 8/2026 e 14/2026. Non sostituiscono un commercialista.

## 1. Metti l'app online (una volta sola)

1. Su GitHub apri il repository e vai in **Settings → Pages**.
2. In **Build and deployment → Source** scegli **GitHub Actions**.
3. Vai nella scheda **Actions**: il flusso **Pubblica l'app** parte da solo a ogni modifica. Se non è partito, aprilo e premi **Run workflow**.
4. Dopo un minuto l'app è online su:
   **https://labarberiait.github.io/conti-partita-iva/**

Già da qui puoi installarla: aprila con Chrome sul telefono, menu ⋮ → **Installa app**.

## 2. Crea l'APK

1. Vai su **https://www.pwabuilder.com**, incolla l'indirizzo dell'app e premi **Start**.
2. Premi **Package for stores → Android → Generate package**. Come package ID va bene `io.github.labarberiait.contipiva`.
3. Scarica lo zip. Dentro trovi:
   - il file **.apk**, da installare sul telefono (Android chiederà di consentire l'installazione da questa fonte);
   - il file **signing.keystore** e le password in **signing-key-info.txt**. **Conservali in un posto sicuro**: servono se un giorno vorrai rifare l'APK con la stessa firma o pubblicarlo sul Play Store.
   - il file **assetlinks.json** (vedi il passo 4).

## 3. Gli aggiornamenti

L'APK non contiene l'app: apre la versione online. Quando i file di questo repository cambiano, il flusso **Pubblica l'app** la rimette online con un nuovo numero di versione. Alla prossima apertura il telefono scarica la nuova versione e mostra **"C'è una nuova versione dell'app" → Aggiorna**. Non serve reinstallare l'APK.

## 4. Togliere la barra dell'indirizzo (facoltativo)

Finché Android non verifica che sito e APK sono tuoi, in alto può comparire una barra con l'indirizzo. Per toglierla il file `assetlinks.json` di PWABuilder deve stare su `https://labarberiait.github.io/.well-known/assetlinks.json`, cioè nella radice del dominio, non in questo repository. Serve quindi un secondo repository chiamato **labarberiait.github.io** con dentro la cartella `.well-known` e quel file.

## File

| File | A cosa serve |
|---|---|
| `index.html` | L'app completa |
| `ateco.json` | Codici ATECO 2025 e 2007 con le corrispondenze (ISTAT, aggiornamento 2026) |
| `manifest.webmanifest` | Nome, icone e colori dell'app installata |
| `sw.js` | Funzionamento offline e aggiornamenti |
| `icons/` | Icone dell'app |
| `.github/workflows/pubblica.yml` | Pubblicazione automatica su GitHub Pages |
