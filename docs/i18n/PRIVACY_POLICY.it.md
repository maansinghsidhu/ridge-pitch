# Informativa sulla privacy — RidgePitch

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo registrato:** 89 Queens Head Road, Birmingham, UK  
**Email di contatto:** maanindersinghsidhu@gmail.com  
**URL Privacy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Architettura Offline-First e Dati Locali
RidgePitch archivia le tue ispezioni di tetti, dimensioni delle falde, preset delle tegole e tariffe regionali localmente sul tuo dispositivo tramite Android Room e DataStore. I calcoli principali di pendenza, pacchi di tegole e ventilazione funzionano completamente offline senza registrazione di account.

## 2. Permesso della fotocamera
Il permesso facoltativo `CAMERA` viene utilizzato rigorosamente sul dispositivo per il reticolo ottico CameraX durante il puntamento delle pendenze dal vialetto. I fotogrammi della fotocamera non vengono mai registrati, memorizzati o trasmessi.

## 3. Funzionalità Cloud Pro facoltative
- **Accesso Google e Cloud Firestore Sync (Opzionale):** Se scegli di accedere con Google per eseguire il backup delle stime su più dispositivi, le tue stime e preferenze sono archiviate sotto il tuo ID utente tenant (`Users/{uid}`) in Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Funzionalità Pro opzionale):** Quando selezioni una foto nel parser IA per tetti e tegole, quell'immagine viene inviata tramite HTTPS crittografato a Gemini 2.5 Flash tramite Firebase AI Logic esclusivamente per estrarre la pendenza del tetto e le specifiche delle tegole.
- **Google Play Billing:** Gli abbonamenti e gli acquisti una tantum sono elaborati direttamente da Google Play. Northfield Software LTD non raccoglie né memorizza dettagli di carte di pagamento.

## 4. Conservazione ed eliminazione dei dati
Puoi eliminare qualsiasi ispezione salvata nell'app, disconnetterti in qualsiasi momento o richiedere la cancellazione completa dell'account cloud inviando un'email a `maanindersinghsidhu@gmail.com`.
