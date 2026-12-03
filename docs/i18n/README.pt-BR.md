# IronRack 🏋️‍♂️⚙️

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | **Português (Brasil)** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** é um diário de treino offline-first, rastreador de sobrecarga progressiva e calculadora visual interativa de anilhas olímpicas feito para atletas de força que valorizam privacidade absoluta e zero barreiras de assinatura. Projetado como a alternativa definitiva de código aberto ao Strong e Hevy, o IronRack não exige conta, opera 100% offline e traz uma estética industrial marcante.

---

## 🎨 Identidade Visual: Ferro Forjado e Quadro de Academia
O IronRack foge do visual genérico de apps fitness SaaS com uma estética própria:
- **Superfícies**: Grafite de ferro fundido (`#131518`) combinado com tipografia em tom giz-linho (`#F5F3EE`).
- **Destaques**: Padrão internacional de cores de anilhas de competição (25kg carmesim `#DC2626`, 20kg cobalto `#2563EB`, 15kg ouro `#EAB308`, 10kg esmeralda `#16A34A`).
- **Tipografia**: Títulos industriais condensados em **Barlow Condensed** combinados com números tabulares de carga em **JetBrains Mono**.
- **Superpoder**: Visualizador interativo em Canvas de montagem de anilhas na barra.

---

## ✨ Recursos

### Plano Gratuito (100% Offline, Zero Anúncios, Zero Assinaturas)
- **Registro ilimitado de treinos**: Anote séries, repetições, carga, RPE e RIR com suporte a superséries.
- **Calculadora visual de anilhas**: Visualizador interativo em Canvas para anilhas em kg e lb, barras personalizadas e presilhas fracionadas.
- **Biblioteca offline de exercícios**: Mais de 120 exercícios pré-carregados por grupo muscular e rotinas iniciais (PPL, Superior/Inferior, 5x5).
- **PRs automáticos e 1RM**: Detecção em tempo real de recordes pessoais e cálculo de 1RM estimado (Epley, Brzycki, Lombardi).
- **Suíte de descanso**: Timer integrado com atalho nas Configurações Rápidas e contagem regressiva ao vivo na notificação (`+30s` / `Pular`).
- **Liberdade de dados**: Exportação e importação completa offline em JSON e CSV.

### Plano Pro (IronRack Pro)
- **Planejador de Mesociclos e Periodização**: Blocos de várias semanas com metas calculadas de sobrecarga progressiva e semanas de deload.
- **Mapa de volume e análises**: Equilíbrio semanal detalhado por grupo muscular e controle de fadiga.
- **Estoque personalizado e rampa de aquecimento**: Configure as anilhas exatas da sua academia e gere séries de aquecimento com montagem exata.
- **Coach IA de Mesociclos**: Analisa volume, tendências de RPE e platôs de PR para recomendar progressões inteligentes de peso e repetições.
- **Backups criptografados e relatórios de treino em PDF**.

---

## 🛠️ Edições duais (`foss` vs `play`)
- **`foss`**: 100% código aberto, zero análises/rastreadores, zero dependências de Firebase ou Play Services, APK reproduzível para F-Droid e GitHub Releases.
- **`play`**: Versão AAB para Google Play com suporte opcional a Google OAuth (Credential Manager), sincronização na nuvem via Firebase e coaching IA com Firebase AI Logic.

---

## 🚀 Compilação e testes

### Pré-requisitos
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Comandos de build
```bash
# Compilar APK Debug FOSS
./gradlew assembleFossDebug

# Compilar APK Release FOSS (Reproduzível)
./gradlew assembleFossRelease

# Executar testes unitários JVM e Robolectric
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Garantia de Privacidade
O IronRack não tem **exigência de nuvem**, **nenhuma telemetria** e **nenhum SDK de anúncios de terceiros**. Seus treinos pertencem exclusivamente a você.

---

## 📄 Licença
Licenciado sob a Licença MIT — consulte o arquivo [LICENSE](../../LICENSE) para detalhes.
