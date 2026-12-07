# 铁架 (IronRack) — 隐私政策

**最后更新：** 2026-12-03 · **应用包名：** `io.appfactory.ironrack`

> **语言:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | **简体中文** | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 离线优先存储
所有训练记录、组数、个人纪录、自定义动作、自定义计划、中周期及偏好设置均使用 Android Room 与 DataStore **100% 存储在您的设备本地**。核心训练功能无需任何网络连接。

## 2. 零广告与零追踪
铁架不包含任何**广告 SDK**、**行为分析工具**或**第三方追踪库**。您的训练数据绝不会被出售或分享。

## 3. 开源纯离线模式（`foss` 版本）
开源 `foss` 构建版本（通过 F-Droid、IzzyOnDroid 和 GitHub Releases 分发）**不发起任何网络请求**，且不包含 Firebase 或 Play Services 依赖。所有训练日志和备份均完全保留在设备本地存储中。

## 4. 可选云端同步（`play` 版本）
登录账号完全为可选项。如果您在 Google Play 版本中选择使用 Google 或邮箱密码登录，您的训练备份和训练偏好将在传输过程中加密，并存储在严格按用户 ID 隔离的铁架专属 Firestore 工作区（`iron-rack`）中。您可以随时在**设置**中一键退出登录，或永久删除云端账号及同步备份。

此外，若您在 Google Play 版解锁 IronRack Pro 并点击分析训练周期，应用仅会向 **Google Gemini (Firebase AI Logic)** 发送精简训练摘要指标（训练次数、周期周次、重量单位与疲劳评分——绝不包含您的邮箱或个人账号信息）以生成进阶建议；离线时自动使用本地启发式引擎。

## 5. 本地存储控制与数据可迁移性
您始终对自己的数据拥有完全控制权：
- 随时在**设置**中将完整训练日志导出为 JSON 或 CSV 格式（铁架 Pro 支持 AES-256-GCM 加密备份）。
- 一键清理临时导出缓存文件，不会影响已保存的训练记录。
- 直接在应用内或通过 [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack) 永久删除云端账号及同步备份。

## 6. 官方发布者政策与链接
- 发布者隐私政策：[Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- 网页端账号与数据删除：[Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. 健身与训练免责声明
铁架是一款训练日志、杠铃片计算器及渐进超负荷辅助工具——**并非**医疗设备或专业执教服务。估算 1RM 指标和 AI 教练建议仅供参考。请始终在自身能力范围内安全训练，并在试举前亲自核对物理杠铃片的实际重量。
