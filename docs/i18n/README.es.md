# IronRack 🏋️‍♂️⚙️

> **Idiomas:** [English](../../README.md) | **Español** | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** es un diario de entrenamiento offline, rastreador de sobrecarga progresiva y calculadora visual interactiva de discos olímpicos diseñada para atletas de fuerza que valoran la privacidad absoluta y cero muros de suscripción. Concebida como la alternativa definitiva de código abierto a Strong y Hevy, IronRack no requiere cuenta, funciona 100% sin conexión y presenta una estética industrial auténtica.

---

## 🎨 Identidad visual: Hierro Forjado y Pizarra de Gimnasio
IronRack se aleja de los diseños genéricos de apps fitness SaaS con una propuesta propia:
- **Superficies**: Grafito de hierro fundido (`#131518`) combinado con tipografía tono magnesio-lino (`#F5F3EE`).
- **Acentos**: Código de colores internacional de discos de competición (25kg carmesí `#DC2626`, 20kg cobalto `#2563EB`, 15kg oro `#EAB308`, 10kg esmeralda `#16A34A`).
- **Tipografía**: Títulos industriales condensados en **Barlow Condensed** junto a cifras tabulares de peso en **JetBrains Mono**.
- **Superpoder**: Visualizador interactivo en Canvas de carga de discos en la barra.

---

## ✨ Funcionalidades

### Nivel Gratuito (100% Offline, Cero Anuncios, Cero Suscripciones)
- **Registro ilimitado de entrenos**: Registra series, repeticiones, peso, RPE (Esfuerzo Percibido) y RIR con soporte para superseries.
- **Calculadora visual de discos**: Visualizador interactivo en Canvas para discos en kg y lb, barras personalizadas y topes fraccionados.
- **Biblioteca offline de ejercicios**: Más de 120 ejercicios precargados por grupo muscular y rutinas iniciales (PPL, Torso/Pierna, 5x5).
- **PRs automáticos y 1RM**: Detección en tiempo real de récords personales y estimación de 1RM (Epley, Brzycki, Lombardi).
- **Suite de descanso**: Temporizador integrado con acceso rápido en Ajustes Rápidos y notificación en vivo con acciones (`+30s` / `Saltar`).
- **Libertad de datos**: Exportación e importación completa sin conexión en JSON y CSV.

### Nivel Pro (IronRack Pro)
- **Planificador de Mesociclos y Periodización**: Bloques de varias semanas con objetivos calculados de sobrecarga progresiva y semanas de descarga.
- **Mapa de volumen y analítica**: Balance semanal detallado por grupo muscular y seguimiento de fatiga.
- **Inventario personalizado y rampas de calentamiento**: Configura los discos exactos de tu gimnasio y genera series de calentamiento con carga exacta.
- **Coach IA de Mesociclos**: Analiza volumen, tendencias de RPE y estancamientos de PR para recomendar progresiones inteligentes de peso y repeticiones.
- **Copias cifradas e informes de entrenamiento en PDF**.

---

## 🛠️ Ediciones duales (`foss` vs `play`)
- **`foss`**: 100% código abierto, cero analítica/rastreadores, cero dependencias de Firebase o Play Services, APK reproducible para F-Droid y GitHub Releases.
- **`play`**: Compilación AAB para Google Play compatible con Google OAuth opcional (Credential Manager), sincronización en la nube con Firebase y coaching IA vía Firebase AI Logic.

---

## 🚀 Compilación y pruebas

### Requisitos previos
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Comandos de compilación
```bash
# Compilar APK Debug FOSS
./gradlew assembleFossDebug

# Compilar APK Release FOSS (Reproducible)
./gradlew assembleFossRelease

# Ejecutar pruebas unitarias JVM y Robolectric
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Garantía de privacidad
IronRack no tiene **requisito de nube**, ni **telemetría**, ni **SDKs publicitarios de terceros**. Tus entrenamientos te pertenecen exclusivamente a ti.

---

## 📄 Licencia
Publicado bajo la Licencia MIT — consulta el archivo [LICENSE](../../LICENSE) para más detalles.
