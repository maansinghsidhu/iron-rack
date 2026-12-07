# アイアンラック — プライバシーポリシー

**最終更新日:** 2026-12-03 · **パッケージID:** `io.appfactory.ironrack`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | **日本語** | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. オフラインファースト保存
すべてのワークアウト、セット、自己ベスト、カスタム種目、カスタムルーティン、メソサイクル、および設定は、Android Room と DataStore を使用して**100%お使いの端末内にローカル保存**されます。基本トレーニング機能にインターネット接続は一切不要です。

## 2. 広告ゼロ＆トラッカーゼロ
アイアンラックには**広告SDK**、**行動分析トラッカー**、**サードパーティの追跡ライブラリ**が一切含まれていません。あなたのトレーニングデータが販売または共有されることはありません。

## 3. オープンソース・オフラインモード（`foss` フレーバー）
オープンソースの `foss` ビルド（F-Droid、IzzyOnDroid、GitHub Releases で配布）は、**ネットワーク通信ゼロ**であり、Firebase や Play Services への依存関係を持ちません。すべての記録とバックアップは端末内のローカルストレージのみに保持されます。

## 4. 任意のクラウド同期（`play` フレーバー）
アカウントへのログインは完全に任意です。Google Play ビルドで Google またはメール／パスワードを使用してログインした場合、ワークアウトのバックアップとトレーニング設定は通信経路上で暗号化され、ユーザーIDごとに厳格に分離されたアイアンラック専用 Firestore ワークスペース（`iron-rack`）に保存されます。**設定**画面からワンタップでログアウトしたり、クラウドアカウントと同期済みバックアップをいつでも完全に削除できます。

さらに Google Play 版で IronRack Pro を利用し「トレーニングブロック分析」を実行すると、進行提案生成のため トレーニング要約（セッション数、週数、単位、疲労スコアなど — メールアドレスや個人識別情報は含みません）のみが **Google Gemini (Firebase AI Logic)** に送信されます。オフライン時はローカルヒューリスティックが自動実行されます。

## 5. ローカル保存の管理とデータポータビリティ
ユーザーは常に自身のデータを完全に管理できます：
- **設定**画面からいつでも全ログを JSON または CSV 形式でエクスポートできます（アイアンラック Pro では AES-256-GCM 暗号化バックアップも利用可能）。
- 保存済みのワークアウト記録に影響を与えることなく、一時的なエクスポートキャッシュファイルをワンタップで削除できます。
- アプリ内から直接、または [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack) からクラウドアカウントと同期済みバックアップを永久に削除できます。

## 6. 公式パブリッシャーポリシーとリンク
- パブリッシャーのプライバシーポリシー: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Webからのアカウントおよびデータ削除: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. フィットネスおよびトレーニングに関する免責事項
アイアンラックはワークアウト記録、バーベルプレート計算、漸進性過負荷の補助ツールであり、医療機器や認定コーチングサービスでは**ありません**。推定1RM指標およびAIコーチの提案は情報提供のみを目的としています。常に自身の能力の範囲内でトレーニングを行い、挙上前に実際のバーベルプレート重量をご自身で確認してください。
