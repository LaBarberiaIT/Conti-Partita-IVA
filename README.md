# Conti Partita IVA

App Android per tenere i conti di una partita IVA in regime forfettario: fatture con numero progressivo e PDF, spese con foto degli scontrini, rubrica clienti, imposta sostitutiva e contributi INPS calcolati per codice ATECO e cassa, scadenze degli F24 con promemoria, salvadanaio delle tasse, riepilogo per la dichiarazione ed export Excel.

> Le cifre sono stime basate sulle regole 2026 del forfettario e sulle circolari INPS 8/2026 e 14/2026. Non sostituiscono un commercialista.

## Scaricare l'APK

Ultima versione, sempre allo stesso link:

**https://github.com/LaBarberiaIT/conti-partita-iva/releases/latest/download/Conti-Partita-IVA.apk**

Aprilo dal telefono, scarica il file e installalo. La prima volta Android chiede di consentire l'installazione di app da quella fonte (Chrome o File).

## Aggiornamenti

A ogni modifica di questo repository, GitHub costruisce da solo un nuovo APK (scheda **Actions**, flusso **Crea l'APK**) e lo pubblica nelle **Releases** con un numero di versione più alto.

L'app controlla da sola se c'è una versione nuova e mostra **"È disponibile la versione N" → Scarica**. Installa il nuovo APK sopra quello vecchio: i dati restano. Puoi controllare anche a mano da **Impostazioni → Controlla aggiornamenti**.

## I dati

Fatture, spese, clienti e foto restano solo sul telefono, dentro l'app. Usa ogni tanto **Impostazioni → Scarica backup**: crea un file con tutti i dati, foto degli scontrini comprese. Salvalo su Drive o mandalo per email.

Se disinstalli l'app i dati si cancellano. Per ritrovarli: reinstalla l'APK, scegli **Crea account** e nel campo **Hai un backup? Caricalo qui** scegli il file. Puoi anche caricarlo in un secondo momento da **Impostazioni → Carica backup**.

## Firma dell'APK

Per installare ogni aggiornamento sopra il precedente, l'APK è firmato sempre con la stessa chiave: `android/firma/conti-piva.keystore`, password `android`. È una chiave di uso personale ed è pubblica come il repository. Va bene per un'app che installi sul tuo telefono, non per pubblicarla sul Play Store.

Per usare una chiave privata, aggiungi in **Settings → Secrets and variables → Actions** i secret `KEYSTORE_B64` (il file .keystore in base64), `KEYSTORE_PASSWORD` e `KEY_ALIAS`: il flusso la usa al posto di quella pubblica. Attenzione: cambiando chiave il primo aggiornamento va installato dopo aver disinstallato la versione vecchia, quindi prima scarica il backup.

## File

| Percorso | A cosa serve |
|---|---|
| `index.html` | L'app completa |
| `ateco.json` | Codici ATECO 2025 e 2007 con le corrispondenze (ISTAT, aggiornamento 2026) |
| `android/` | Progetto Android che mette l'app dentro l'APK |
| `.github/workflows/apk.yml` | Costruzione automatica dell'APK e pubblicazione nelle Releases |
| `icons/` | Icone dell'app |
| `manifest.webmanifest`, `sw.js` | Servono solo se un giorno vorrai usarla anche come sito installabile |
