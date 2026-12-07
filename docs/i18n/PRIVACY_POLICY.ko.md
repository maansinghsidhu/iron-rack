# 아이언랙 — 개인정보 처리방침

**최종 업데이트:** 2026-12-03 · **패키지 ID:** `io.appfactory.ironrack`

> **언어:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | **한국어** | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 오프라인 우선 저장
모든 운동, 세트, 개인 기록, 맞춤 종목, 맞춤 루틴, 메소사이클 및 환경설정은 Android Room과 DataStore를 사용하여 **100% 사용자 기기 내부에 로컬로 저장**됩니다. 핵심 트레이닝 기능에는 인터넷 연결이 전혀 필요하지 않습니다.

## 2. 광고 제로 및 추적 제로
아이언랙에는 **광고 SDK**, **행동 분석 도구**, **타사 추적 라이브러리**가 전혀 포함되어 있지 않습니다. 사용자의 운동 데이터는 절대 판매되거나 외부와 공유되지 않습니다.

## 3. 오픈소스 오프라인 모드 (`foss` 플레이버)
오픈소스 `foss` 빌드(F-Droid, IzzyOnDroid, GitHub Releases 배포)는 **네트워크 호출이 전혀 없으며** Firebase 또는 Play Services 의존성을 포함하지 않습니다. 모든 운동 일지와 백업은 오직 기기의 로컬 저장소에만 남습니다.

## 4. 선택적 클라우드 동기화 (`play` 플레이버)
계정 로그인은 전적으로 선택 사항입니다. Google Play 빌드에서 Google 또는 이메일/비밀번호로 로그인을 선택하면 운동 백업과 트레이닝 설정이 전송 중 암호화되어 사용자 ID별로 엄격히 격리된 아이언랙 Firestore 워크스페이스(`iron-rack`)에 저장됩니다. 언제든지 **설정**에서 한 번의 탭으로 로그아웃하거나 클라우드 계정 및 동기화된 백업을 영구 삭제할 수 있습니다.

또한 Google Play 버전에서 IronRack Pro를 사용하여 훈련 블록 분석을 누르면, 점진적 과부하 조언 생성을 위해 요약 훈련 지표(세션 수, 주차, 무게 단위, 피로도 점수 — 이메일 제외)만 **Google Gemini (Firebase AI Logic)**로 전송됩니다. 오프라인 상태에서는 로컬 휴리스틱 엔진이 자동으로 실행됩니다.

## 5. 로컬 저장소 제어 및 데이터 이동성
사용자는 언제든지 자신의 데이터를 완벽하게 제어할 수 있습니다:
- **설정**에서 언제든 전체 운동 일지를 JSON 또는 CSV 형식으로 내보낼 수 있습니다(아이언랙 Pro에서는 AES-256-GCM 암호화 백업 지원).
- 저장된 운동 기록에 영향을 주지 않고 한 번의 탭으로 임시 내보내기 캐시 파일을 정리할 수 있습니다.
- 앱 내부에서 직접 또는 [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)을 통해 클라우드 계정과 동기화된 백업을 영구 삭제할 수 있습니다.

## 6. 공식 게시자 정책 및 링크
- 게시자 개인정보 처리방침: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- 웹 계정 및 데이터 삭제: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. 피트니스 및 트레이닝 면책 조항
아이언랙은 운동 일지, 바벨 원판 계산기, 점진적 과부하 보조 유틸리티이며, 의료 기기나 공인 코칭 서비스가 **아닙니다**. 추정 1RM 지표와 AI 코칭 제안은 정보 제공 목적일 뿐입니다. 항상 본인의 역량 내에서 안전하게 운동하고 리프팅 전 실제 바벨 원판 중량을 직접 확인하세요.
