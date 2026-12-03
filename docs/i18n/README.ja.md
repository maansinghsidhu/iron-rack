# アイアンラック (IronRack) 🏋️‍♂️⚙️

> **言語:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **日本語** | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**アイアンラック（IronRack）**は、完全なプライバシーとサブスクリプション不要の自由を重視するストレングスアスリート向けに作られた、オフラインファーストの筋トレ記録アプリ、漸進性過負荷トラッカー、そして対話型の視覚的バーベルプレート計算機です。Strong や Hevy に代わる究極のオープンソース選択肢として設計されており、アカウント登録不要・100%オフライン動作・無骨なインダストリアルデザインを備えています。

---

## 🎨 デザインアイデンティティ：鍛造アイアン＆チョークボードジム
アイアンラックは、画一的なフィットネスSaaSデザインから脱却した独自の美学を採用しています：
- **サーフェス**: 鋳鉄グラファイト (`#131518`) にチョークリネン (`#F5F3EE`) のタイポグラフィを調和。
- **アクセント**: 国際競技用プレート規格カラー（25kg クリムゾン `#DC2626`、20kg コバルト `#2563EB`、15kg ゴールド `#EAB308`、10kg エメラルド `#16A34A`）。
- **タイポグラフィ**: インダストリアルなコンデンスト体 **Barlow Condensed** の見出しと、等幅数値表示に優れた **JetBrains Mono** の組み合わせ。
- **コア体験**: 対話型 Canvas バーベルプレート装着スリーブビジュアライザー。

---

## ✨ 主な機能

### 無料プラン（100% オフライン・広告ゼロ・サブスクゼロ）
- **無制限のワークアウト記録**: セット、レップ数、重量、RPE（自覚的運動強度）、RIR をスーパーセット対応で記録。
- **視覚的バーベルプレート計算機**: kg／lb プレート両対応の対話型スリーブビジュアライザー、カスタムシャフト重量、分数・競技用カラーに対応。
- **オフライン種目ライブラリ**: 筋群別に整理された120種目以上の内蔵種目と、定番ルーティン（PPL、上半身/下半身、5×5）を搭載。
- **自動PR＆推定1RM**: リアルタイムの自己ベスト検知および Epley・Brzycki・Lombardi 式による1RM推定。
- **レストタイマー機能**: クイック設定タイルおよび `+30s` / `Skip` 操作可能なライブフォアグラウンド通知カウントダウン。
- **データの自由**: オフラインでの完全な JSON / CSV バックアップの書き出し・読み込みに対応。

### Proプラン（アイアンラック Pro）
- **メソサイクル＆ピリオダイゼーション計画**: 漸進性過負荷の目標値とディロード週を自動計算する複数週トレーニングブロック。
- **ボリュームヒートマップ＆分析**: 週間部位別ボリュームバランスと疲労度トラッキングを可視化。
- **ジムプレート在庫設定＆ウォームアップ生成**: ジムの保有プレート枚数を設定し、正確なプレート配置付きのウォームアップセットを自動生成。
- **AIメソサイクルコーチ**: ボリューム、RPE推移、PR停滞を分析して最適な重量・レップ数の漸進を提案。
- **暗号化バックアップ＆PDFトレーニングレポート**。

---

## 🛠️ デュアルフレーバー構成（`foss` vs `play`）
- **`foss`**: 100% オープンソース、アナリティクス／トラッカーゼロ、Firebase・Play Services 依存ゼロ、F-Droid および GitHub Releases 向けの再現可能APK。
- **`play`**: 任意の Google OAuth（Credential Manager）、Firebase クラウド同期、Firebase AI Logic による AI コーチングに対応する Google Play AAB リリース。

---

## 🚀 ビルドとテスト

### 必要環境
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### ビルドコマンド
```bash
# FOSS デバッグAPKのビルド
./gradlew assembleFossDebug

# FOSS リリースAPKのビルド（再現可能ビルド）
./gradlew assembleFossRelease

# JVM ユニットテスト＆Robolectricテストの実行
./gradlew testFossDebugUnitTest
```

---

## 🛡️ プライバシー保証
アイアンラックは**クラウド必須なし**、**テレメトリなし**、**サードパーティ広告SDKなし**を徹底しています。トレーニング記録は完全にあなただけのものです。

---

## 📄 ライセンス
MIT License の下で公開されています — 詳細は [LICENSE](../../LICENSE) をご覧ください。
