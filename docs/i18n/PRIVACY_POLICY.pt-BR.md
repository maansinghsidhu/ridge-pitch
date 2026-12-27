# Política de Privacidade — RidgePitch

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**URL de Privacidade:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Arquitetura Offline-First e Dados Locais
O RidgePitch armazena suas inspeções de telhados, dimensões das águas, predefinições de telhas e tarifas regionais localmente no seu dispositivo usando Android Room e DataStore. Os cálculos principais de inclinação, pacotes de telhas e ventilação funcionam totalmente offline, sem exigência de cadastro de conta.

## 2. Permissão de Câmera
A permissão opcional `CAMERA` é usada estritamente no dispositivo para a retícula óptica de ângulo de inclinação do CameraX ao medir inclinações a partir do quintal. Os quadros da câmera nunca são gravados, armazenados ou transmitidos.

## 3. Recursos Opcionais Pro na Nuvem
- **Google Sign-In e Sincronização no Cloud Firestore (Opcional):** Se você optar por entrar com o Google para fazer backup de orçamentos entre dispositivos, suas estimativas e preferências serão armazenadas sob o seu ID de usuário (`Users/{uid}`) no Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Recurso Pro Opcional):** Quando você seleciona uma foto no Analisador IA de Telhados e Telhas, essa imagem é enviada por HTTPS criptografado ao Gemini 2.5 Flash via Firebase AI Logic unicamente para extrair a inclinação e as especificações das telhas.
- **Google Play Billing:** Assinaturas e compras vitalícias são processadas diretamente pelo Google Play. A Northfield Software LTD não coleta nem armazena dados de cartão de crédito.

## 4. Retenção e Exclusão de Dados
Você pode excluir qualquer inspeção salva no aplicativo, sair da conta a qualquer momento ou solicitar a exclusão completa da conta na nuvem enviando um e-mail para `maanindersinghsidhu@gmail.com`.
