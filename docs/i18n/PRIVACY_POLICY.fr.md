# Politique de Confidentialité — RidgePitch

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**URL de confidentialité :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Architecture Hors Ligne et Données Locales
RidgePitch stocke vos inspections de toiture, dimensions de pans, préréglages de bardeaux et tarifs régionaux localement sur votre appareil à l'aide d'Android Room et DataStore. Les calculs principaux de pente, de paquets de bardeaux et de ventilation fonctionnent entièrement hors ligne, sans inscription de compte.

## 2. Autorisation de Caméra
L'autorisation facultative `CAMERA` est utilisée strictement sur l'appareil pour le réticule optique d'angle de pente CameraX lors de la visée des pentes depuis le sol. Les images de la caméra ne sont jamais enregistrées, stockées ni transmises.

## 3. Fonctionnalités Pro Cloud Facultatives
- **Google Sign-In et Synchronisation Cloud Firestore (Facultatif) :** Si vous choisissez de vous connecter avec Google pour sauvegarder vos devis entre plusieurs appareils, vos estimations et préférences sont stockées sous votre ID utilisateur (`Users/{uid}`) dans Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Fonctionnalité Pro Facultative) :** Lorsque vous sélectionnez une photo dans l'analyseur IA de toiture et bardeaux, cette image est transmise via HTTPS chiffré à Gemini 2.5 Flash via Firebase AI Logic uniquement pour extraire la pente et les spécifications des bardeaux.
- **Google Play Billing :** Les abonnements et achats à vie sont traités directement par Google Play. Northfield Software LTD ne collecte ni ne stocke aucune donnée de carte bancaire.

## 4. Conservation et Suppression des Données
Vous pouvez supprimer n'importe quelle inspection enregistrée dans l'application, vous déconnecter à tout moment ou demander la suppression complète de votre compte cloud en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
