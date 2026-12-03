# 아이언랙 (IronRack) 🏋️‍♂️⚙️

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | **한국어** | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**아이언랙(IronRack)**은 완벽한 프라이버시와 구독 장벽 없는 자유를 중시하는 스트렝스 리프터를 위해 제작된 오프라인 우선 헬스 운동 일지, 점진적 과부하 트래커 및 인터랙티브 시각적 바벨 원판 계산기입니다. Strong과 Hevy를 대체하는 궁극의 오픈소스 대안으로 설계되었으며, 계정이 필요 없고 100% 오프라인으로 작동하며 강렬한 인더스트리얼 미학을 갖추고 있습니다.

---

## 🎨 디자인 아이덴티티: 단조 아이언 & 초크보드 짐
아이언랙은 천편일률적인 피트니스 SaaS 디자인에서 벗어난 독창적인 스타일을 추구합니다:
- **표면(Surfaces)**: 원초적인 주철 그래파이트(`#131518`)와 초크 린넨(`#F5F3EE`) 타이포그래피의 조화.
- **강조 색상(Accents)**: 국제 대회용 원판 컬러 규격 적용(25kg 크림슨 `#DC2626`, 20kg 코발트 `#2563EB`, 15kg 골드 `#EAB308`, 10kg 에메랄드 `#16A34A`).
- **타이포그래피**: 인더스트리얼 콘덴스드 **Barlow Condensed** 디스플레이 제목과 가독성 높은 **JetBrains Mono** 고정폭 중량 표기.
- **핵심 기능**: 인터랙티브 Canvas 바벨 원판 적재 슬리브 시각화 도구.

---

## ✨ 주요 기능

### 무료 티어 (100% 오프라인, 광고 제로, 구독 제로)
- **무제한 운동 기록**: 세트, 횟수, 중량, RPE(운동 자각도), RIR을 슈퍼세트 지원과 함께 기록.
- **시각적 바벨 원판 계산기**: kg/lb 원판을 지원하는 인터랙티브 슬리브 시각화, 바벨 무게 커스텀 및 분수/대회용 칼라 지원.
- **오프라인 종목 라이브러리**: 부위별로 정리된 120개 이상의 기본 종목과 스타터 루틴(PPL, 상하체 분할, 5×5) 제공.
- **자동 PR 및 1RM 계산**: 실시간 개인 기록(PR) 감지와 Epley, Brzycki, Lombardi 공식 기반 추정 1RM 산출.
- **휴식 타이머 스위트**: 빠른 설정 타일 바로 가기 및 `+30s` / `Skip` 버튼이 포함된 실시간 포그라운드 알림 카운트다운.
- **데이터 자유**: 완전한 오프라인 JSON 및 CSV 백업 내보내기 및 가져오기 지원.

### Pro 티어 (아이언랙 Pro)
- **메소사이클 및 주기화 플래너**: 점진적 과부하 목표와 디로드 주간을 자동 계산하는 다주간 트레이닝 블록.
- **볼륨 히트맵 및 분석**: 주간 근육 부위별 볼륨 균형과 피로도를 심층 추적.
- **맞춤 원판 재고 및 웜업 생성기**: 보유한 원판 쌍 개수를 설정하고 정확한 원판 조합의 웜업 세트를 자동 생성.
- **AI 메소사이클 코치**: 볼륨, RPE 추세, PR 정체기를 분석하여 최적의 중량·횟수 증가 전략을 추천.
- **암호화 백업 및 PDF 트레이닝 리포트**.

---

## 🛠️ 듀얼 플레이버 (`foss` vs `play`)
- **`foss`**: 100% 오픈소스, 분석/트래커 제로, Firebase/Play Services 의존성 제로, F-Droid 및 GitHub Releases용 재현 가능 APK.
- **`play`**: 선택적 Google OAuth(Credential Manager), Firebase 클라우드 동기화, Firebase AI Logic 기반 AI 코칭을 지원하는 Google Play AAB 빌드.

---

## 🚀 빌드 및 테스트

### 사전 요구 사항
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### 빌드 명령어
```bash
# FOSS 디버그 APK 빌드
./gradlew assembleFossDebug

# FOSS 릴리즈 APK 빌드 (재현 가능 빌드)
./gradlew assembleFossRelease

# JVM 유닛 및 Robolectric 테스트 실행
./gradlew testFossDebugUnitTest
```

---

## 🛡️ 프라이버시 보장
아이언랙은 **클라우드 필수 요구 없음**, **원격 측정 없음**, **타사 광고 SDK 없음**을 원칙으로 합니다. 여러분의 운동 기록은 오직 여러분만의 것입니다.

---

## 📄 라이선스
MIT License에 따라 배포됩니다 — 자세한 내용은 [LICENSE](../../LICENSE) 파일을 참고하세요.
