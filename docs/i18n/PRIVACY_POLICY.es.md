# Política de Privacidad — RidgePitch

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com  
**URL de Privacidad:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Arquitectura Offline-First y Datos Locales
RidgePitch almacena sus inspecciones de techos, dimensiones de faldones, presets de tejas y tarifas regionales localmente en su dispositivo utilizando Android Room y DataStore. Los cálculos principales de pendiente, paquetes de tejas y ventilación funcionan completamente offline sin requerir registro de cuenta.

## 2. Permiso de Cámara
El permiso opcional `CAMERA` se utiliza estrictamente en el dispositivo para la retícula óptica de ángulo de pendiente de CameraX al calcular pendientes desde el patio. Los fotogramas de la cámara nunca se graban, almacenan ni transmiten.

## 3. Funciones Opcionales Pro en la Nube
- **Google Sign-In y Sincronización en Cloud Firestore (Opcional):** Si decide iniciar sesión con Google para respaldar presupuestos entre dispositivos, sus estimaciones y preferencias se almacenan bajo su ID de usuario de inquilino (`Users/{uid}`) en Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Función Pro Opcional):** Al seleccionar una foto en el Analizador IA de Techos y Tejas, dicha imagen se envía mediante HTTPS cifrado a Gemini 2.5 Flash a través de Firebase AI Logic únicamente para extraer la pendiente y las especificaciones de las tejas.
- **Google Play Billing:** Las suscripciones y compras vitalicias se procesan directamente a través de Google Play. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 4. Retención y Eliminación de Datos
Puede eliminar cualquier inspección guardada dentro de la aplicación, cerrar sesión en cualquier momento o solicitar la eliminación completa de su cuenta en la nube enviando un correo a `maanindersinghsidhu@gmail.com`.
