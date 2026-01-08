# Waspy 🐝 - Gestión de Anafilaxia

> **Aplicación móvil nativa para el seguimiento médico y asistencia en emergencias ante picaduras de himenópteros.**

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Java](https://img.shields.io/badge/Language-Java_8-orange?logo=java)
![Firebase](https://img.shields.io/badge/Backend-Firebase-yellow?logo=firebase)
![Status](https://img.shields.io/badge/Status-Stable-blue)

## 📋 Descripción
**Waspy** es un Proyecto de Fin de Grado (TFG) desarrollado para solucionar una problemática real: la gestión de salud y seguridad de pacientes con alergia a avispas/abejas o mastocitosis.

La app permite gestionar medicamentos, tratamientos y citas médicas, pero su funcionalidad crítica es el **Botón S.O.S.**, que funciona incluso sin conexión a internet.

## ✨ Funcionalidades Clave
* **🆘 Sistema S.O.S. Offline:** Envío de coordenadas GPS precisas (`FusedLocationProvider`) vía SMS a contactos de emergencia. Funciona en zonas rurales sin cobertura de datos.
* **💊 Base de Datos Híbrida:** Combina un catálogo público de medicamentos genéricos con una base de datos privada del usuario en **Firestore**.
* **📅 Gestión de Citas:** Calendario médico con notificaciones `AlarmManager` optimizadas para "Doze Mode" (ahorro de batería).
* **🔒 Privacidad Total:** Arquitectura segura con reglas de Firebase y autenticación dual (Email/Google).
* **🖼️ Rendimiento:** Carga asíncrona de imágenes mediante librería **Picasso**.

## 📱 Capturas de Pantalla
| Login | S.O.S. | Medicamentos |
|:---:|:---:|:---:|
| <img src="docs/screenshots/login.png" width="200"/> | <img src="docs/screenshots/sos.png" width="200"/> | <img src="docs/screenshots/meds.png" width="200"/> |

## 🛠️ Stack Tecnológico
* **Lenguaje:** Java 8 (Android Nativo).
* **IDE:** Android Studio Koala.
* **Arquitectura:** MVC + Principio SRP (Single Responsibility).
* **Backend:** Firebase (Auth, Firestore, Storage).
* **APIs:** Google Location Services.

## ⚠️ Instalación y Ejecución
Este proyecto utiliza **Firebase**. Por motivos de seguridad, el archivo `google-services.json` **NO** está incluido en este repositorio.

Para compilar la app, debes:
1.  Crear un proyecto en [Firebase Console](https://console.firebase.google.com/).
2.  Registrar el paquete de la aplicación (`com.tu.paquete.waspy`).
3.  Descargar tu propio `google-services.json`.
4.  Colocarlo en la carpeta `/app` de este proyecto.

## 📄 Documentación Completa
Si quieres ver el detalle técnico, la memoria completa del proyecto está disponible aquí:
👉 **[Descargar Memoria del Proyecto (PDF)](docs/Memoria_Waspy.pdf)**

---
**Autor:** Víctor Alameda Villalba
[LinkedIn](https://www.linkedin.com/in/victor-alameda-villalba/)