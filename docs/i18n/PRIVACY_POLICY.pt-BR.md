# IronRack — Política de Privacidade

**Última atualização:** 2026-12-03 · **ID do pacote:** `io.appfactory.ironrack`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | **Português (Brasil)** | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Armazenamento offline em primeiro lugar
Todos os treinos, séries, recordes pessoais, exercícios próprios, rotinas próprias, mesociclos e preferências são armazenados **100% localmente no seu dispositivo** usando Android Room e DataStore. Os recursos principais de treino não exigem conexão com a internet.

## 2. Zero anúncios e zero rastreadores
O IronRack contém **zero SDKs de publicidade**, **zero análises comportamentais** e **zero bibliotecas de rastreamento de terceiros**. Seus dados de treino nunca são vendidos ou compartilhados.

## 3. Modo offline de código aberto (Edição `foss`)
A compilação de código aberto `foss` (distribuída no F-Droid, IzzyOnDroid e GitHub Releases) declara **zero chamadas de rede** e zero dependências do Firebase ou Play Services. Todos os registros e backups permanecem exclusivamente no armazenamento local do aparelho.

## 4. Sincronização opcional na nuvem (Edição `play`)
O login é estritamente opcional. Se você optar por entrar com o Google ou e-mail/senha na versão da Google Play, seus backups de treino e preferências são criptografados em trânsito e armazenados em um espaço isolado do IronRack no Firestore (`iron-rack`) restrito ao seu ID de usuário. Você pode sair com um toque ou excluir permanentemente sua conta na nuvem e backups sincronizados a qualquer momento em **Ajustes**.

Além disso, ao assinar o IronRack Pro na Google Play e tocar em análise de bloco, o app envia apenas um resumo de treino (número de sessões, semana do mesociclo, unidade e fadiga — nunca seu e-mail) ao **Google Gemini (Firebase AI Logic)** para recomendações de progressão; offline, o motor heurístico local assume automaticamente.

## 5. Controle local e portabilidade de dados
Você tem controle total dos seus dados o tempo todo:
- Exporte seu diário completo para JSON ou CSV a qualquer momento em **Ajustes** (ou backup criptografado AES-256-GCM no IronRack Pro).
- Limpe arquivos temporários do cache de exportação com um toque sem afetar treinos salvos.
- Exclua permanentemente sua conta na nuvem e backups sincronizados diretamente pelo aplicativo ou pelo [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Política oficial do editor e links
- Política de privacidade do editor: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Exclusão de conta e dados na web: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Aviso de treino e condicionamento físico
O IronRack é um diário de treino, calculadora de anilhas e ferramenta de sobrecarga progressiva — **não** um dispositivo médico ou serviço certificado de treinamento. As estimativas de 1RM e sugestões do Coach IA são apenas informativas. Treine sempre dentro dos seus limites e confira fisicamente a carga na barra antes de levantar.
