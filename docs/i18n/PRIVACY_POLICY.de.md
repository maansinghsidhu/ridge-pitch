# Datenschutzerklärung — RidgePitch

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Anschrift:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Datenschutz-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Offline-First-Architektur & Lokale Daten
RidgePitch speichert Ihre Dachinspektionen, Flächenmaße, Schindelvorlagen und regionalen Lohnsätze lokal auf Ihrem Gerät mittels Android Room und DataStore. Die Kernberechnungen für Neigungen, Schindelpakete und Belüftung funktionieren vollständig offline ohne Kontoregistrierung.

## 2. Kameraberechtigung
Die optionale `CAMERA`-Berechtigung wird ausschließlich geräteintern für das optische CameraX-Neigungsfadenkreuz beim Anvisieren von Dachschrägen verwendet. Kamerabilder werden niemals aufgezeichnet, gespeichert oder übertragen.

## 3. Opcionale Pro Cloud-Funktionen
- **Google-Anmeldung & Cloud Firestore Sync (Optional):** Wenn Sie sich mit Google anmelden, um Angebote geräteübergreifend zu sichern, werden Ihre Daten unter Ihrer mandantenbezogenen ID (`Users/{uid}`) in Cloud Firestore (`fleet-03-maani` / `ridge-pitch`) gespeichert.
- **Firebase AI Logic (Optionales Pro-Feature):** Wenn Sie im KI-Dach- & Schindelparser ein Foto auswählen, wird dieses über verschlüsseltes HTTPS an Gemini 2.5 Flash via Firebase AI Logic übertragen, um ausschließlich Dachneigung und Produktspezifikationen zu extrahieren.
- **Google Play Billing:** Abonnements und Einmalkäufe werden direkt über Google Play abgewickelt. Northfield Software LTD erhebt oder speichert keine Zahlungskartendaten.

## 4. Datenspeicherung & Löschung
Sie können jede gespeicherte Inspektion in der App löschen, sich jederzeit abmelden oder die vollständige Löschung Ihres Cloud-Kontos per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
