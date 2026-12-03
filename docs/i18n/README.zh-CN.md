# 铁架 (IronRack) 🏋️‍♂️⚙️

> **语言:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **简体中文** | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**铁架（IronRack）**是一款专为重视绝对隐私与零订阅门槛的力量训练者打造的离线优先健身记录应用、渐进超负荷追踪器与交互式可视化杠铃片配重计算器。作为 Strong 和 Hevy 的开源替代方案，铁架无需注册账号，100% 离线运行，并具备硬核的工业美学设计。

---

## 🎨 设计理念：锻铁与镁粉健身房
铁架摒弃了千篇一律的通用健身 SaaS 界面，采用独具辨识度的工业视觉风格：
- **表面色彩**：粗犷铸铁石墨黑 (`#131518`) 搭配镁粉亚麻白 (`#F5F3EE`) 排版。
- **强调色系**：严格参照国际比赛杠铃片标准色标（25kg 绯红 `#DC2626`、20kg 钴蓝 `#2563EB`、15kg 金黄 `#EAB308`、10kg 翠绿 `#16A34A`）。
- **字体搭配**：工业风窄体 **Barlow Condensed** 标题搭配等宽对齐的 **JetBrains Mono** 重量读数。
- **核心亮点**：交互式 Canvas 杠铃袖套配重可视化视图。

---

## ✨ 功能特性

### 免费版（100% 离线、零广告、零订阅）
- **无限次训练记录**：记录每组重量、次数、组数、RPE（自觉用力程度）和 RIR，完整支持超级组。
- **可视化杠铃片配重计算器**：支持 kg 和 lb 杠铃片的交互式袖套视图，支持自定义空杆重量及小片/比赛卡箍。
- **离线动作库**：按肌群分类的 120+ 内置动作，搭配经典入门模板（推拉腿 PPL、上下肢分化、5×5）。
- **自动 PR 与 1RM 估算**：实时检测个人纪录（PR），并使用 Epley、Brzycki 和 Lombardi 公式估算极限 1RM。
- **组间休息计时套件**：内置休息计时器，提供快捷设置磁贴与带 `+30s` / `Skip` 按钮的前台实时倒计时通知。
- **数据完全自由**：支持完整的离线 JSON 和 CSV 备份导出与导入。

### Pro 专业版（铁架 Pro）
- **中周期与周期化规划器**：规划多周训练周期块，自动计算渐进超负荷递增目标与减载周。
- **容量热力图与分析**：深度追踪每周各肌群训练容量平衡度与疲劳状态。
- **自定义器械库存与热身组生成**：配置健身房现有的杠铃片对数，自动生成带有精确挂片方案的热身组。
- **AI 中周期教练**：分析训练量、RPE 趋势和 PR 平台期，智能推荐合理的重量与次数进阶。
- **AES-256-GCM 加密备份与 PDF 训练进度报告**。

---

## 🛠️ 双风味构建（`foss` 与 `play`）
- **`foss`**：100% 开源、零分析与追踪、零 Firebase/Play Services 依赖，面向 F-Droid 与 GitHub Releases 的可复现构建 APK。
- **`play`**：面向 Google Play 的 AAB 发布包，支持可选的 Google OAuth（Credential Manager）、Firebase 云同步以及基于 Firebase AI Logic 的 AI 教练。

---

## 🚀 构建与测试

### 环境要求
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### 构建命令
```bash
# 构建 FOSS 调试版 APK
./gradlew assembleFossDebug

# 构建 FOSS 正式版 APK（可复现构建）
./gradlew assembleFossRelease

# 运行 JVM 单元测试与 Robolectric 测试
./gradlew testFossDebugUnitTest
```

---

## 🛡️ 隐私承诺
铁架坚持**无需云端**、**无遥测数据**、**无第三方广告 SDK**。您的训练数据完全只属于您自己。

---

## 📄 开源协议
基于 MIT License 开源 — 详情请参阅 [LICENSE](../../LICENSE) 文件。
