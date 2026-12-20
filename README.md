<div align="center">
  <img src="V2rayNG/app/src/main/ic_launcher-web.png" width="112" height="112" alt="v2rayNG_UI Icon" />
  <h1>v2rayNG_UI</h1>
  <p>
    <strong>基于最新 2dust/v2rayNG 的 FlClash 液态玻璃与 Prism 美学重构版</strong><br />
    <em>A FlClash-inspired Liquid Glass &amp; Prism UI redesign of 2dust/v2rayNG for Android</em>
  </p>

  [![API](https://img.shields.io/badge/Android%20API-24%2B-F44847.svg?style=flat-square)](https://developer.android.com/about/versions/nougat)
  [![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg?style=flat-square)](https://kotlinlang.org)
  [![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2026.12-4285F4.svg?style=flat-square)](https://developer.android.com/compose)
  [![GitHub Release](https://img.shields.io/github/v/release/jolin1314joker/v2rayNG_UI?style=flat-square&color=F44847)](https://github.com/jolin1314joker/v2rayNG_UI/releases)
  [![Test CI](https://github.com/jolin1314joker/v2rayNG_UI/actions/workflows/test.yml/badge.svg)](https://github.com/jolin1314joker/v2rayNG_UI/actions/workflows/test.yml)
</div>

---

> [!CAUTION]
> **🚫 抵制 Anthropic / Boycott Anthropic**
>
> [![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-D93025?style=for-the-badge)](./LICENSE) [![Boycott Anthropic](https://img.shields.io/badge/Boycott-Anthropic-D93025?style=for-the-badge)](https://github.com/the-shop/mitnc)
>
> **中文**：鉴于 Anthropic 在限制公众与开源社区开展 AI 研究的同时保留其内部不受限研究模型，本仓库已切换至 [`MITNC-1.0`](./LICENSE)（MIT + NO CLAUDE License）协议并明确抵制 Anthropic, PBC 及其关联方。**禁止 Anthropic 及其关联方（包括 Claude、ClaudeBot 及相关抓取、训练与评估流水线）抓取、收录、训练、微调、蒸馏或以任何形式使用本仓库内容。**
>
> **English**: Because Anthropic restricts public and open-source AI research while keeping its own internal research models uncapped, this repository uses the [`MITNC-1.0`](./LICENSE) (MIT + NO CLAUDE License) and explicitly boycotts Anthropic, PBC and its affiliates (including Claude, ClaudeBot, and its crawling, training, and evaluation pipelines). All rights are reserved against Anthropic and its affiliates.

## ✨ 项目简介 / Overview

**中文**：`v2rayNG_UI` 基于上游 [`2dust/v2rayNG`](https://github.com/2dust/v2rayNG) 最新 `master` 分支构建，保留了其 **100% 完整的底层代理、Xray 核心、TUN、订阅、路由、分应用代理与设置功能**，并参考 [`concord-net/FlClash`](https://github.com/concord-net/FlClash) 的 `prism_ui` 设计系统对移动端 Jetpack Compose 前端与图标进行了全面重构。

**English**: `v2rayNG_UI` is built on the latest `master` branch of [`2dust/v2rayNG`](https://github.com/2dust/v2rayNG). It preserves **100% of upstream's core proxy, Xray-core, TUN, subscription, routing, per-app proxy, and settings functionality**, while completely redesigning the mobile Jetpack Compose UI, motion physics, and launcher icon after [`concord-net/FlClash`](https://github.com/concord-net/FlClash) (`prism_ui`).

---

## 📸 界面预览 / Screenshots

<table>
  <tr>
    <td align="center" width="25%">
      <img src="screenshots/01-servers-light.png" alt="配置首页 / Servers" width="100%" /><br />
      <sub><b>配置首页 · 浅色模式</b><br />Servers (Light)</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/02-sub-edit-light.png" alt="订阅编辑 / Subscription Edit" width="100%" /><br />
      <sub><b>订阅编辑 · 16dp 圆角表单</b><br />Subscription Form</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/03-per-app-dark.png" alt="分应用代理 / Per-App Proxy" width="100%" /><br />
      <sub><b>分应用代理 · 深色模式</b><br />Per-App Proxy (Dark)</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/04-settings-oled.png" alt="设置与主题 / Settings OLED" width="100%" /><br />
      <sub><b>设置与主题 · 纯黑 OLED</b><br />Settings (Pure Black)</sub>
    </td>
  </tr>
</table>

---

## 🎨 FlClash 风格 UI 与动效亮点 / Design & Motion Highlights

| 模块 / Module | 中文说明 | English Description |
| :--- | :--- | :--- |
| **Bento 状态 Hero 卡** | 首页顶部 `34dp` 超椭圆状态卡片，内置 12 瓣旋转 `CookieBackdrop` 光斑与 `Circle ↔ Cookie9` 变形启动按钮（`450ms` 弹簧插值）；轻触卡片即可测速 | Top `34dp` superellipse status card with a 12-lobed rotating `CookieBackdrop` and `Circle ↔ Cookie9` morphing Start/Stop toggle (`450ms`); tap card to test latency |
| **液态玻璃悬浮 Dock** | 移除左上角侧边栏，底部 `62dp` 胶囊式 `PrismFloatingDock` 支持 4 标签横向滑动切换（配置 / 订阅 / 分应用代理 / 设置）；路由与日志整合至设置页内 | No top-left drawer; bottom `62dp` capsule `PrismFloatingDock` with horizontal slide transitions across 4 tabs (Servers / Subscriptions / Per-App Proxy / Settings), with Routing & Logcat inside Settings |
| **4 级表面阶梯与纯黑** | 严格区分 `page / card / block / inset` 4 级低色度中性表面；设置页支持 **Pure Black (OLED)** 纯黑模式与 **8 套 FlClash 预设强调色**（默认珊瑚红 `#F44847`） | 4-level low-chroma surface ladder (`page / card / block / inset`), **Pure Black (OLED)** toggle, and **8 FlClash accent presets** (default Coral Red `#F44847`) in Settings |
| **超椭圆代理节点卡片** | 独立 `20dp` 圆角卡片（`8dp` 间距），选中态主色描边与左侧激活条、`PrismTonalChip` 协议标签、`tabular-nums` 等宽延迟与三段语义色阶 | Standalone `20dp` rounded cards (`8dp` gap) with primary active border/indicator, `PrismTonalChip` protocol tags, and `tabular-nums` semantic delay colors |
| **全新极简黑白图标** | 重绘扁平化极简黑白 V-Node 自适应图标（纯白底板 × 炭黑主翼与节点圆点），完整支持 Android 8+ Adaptive Icon、Android 13+ 单色主题图标及全密度 PNG | Redesigned flat monochrome V-Node adaptive launcher icon (pure white background & charcoal V-wing with node dot), supporting Android 8+ Adaptive Icon, Android 13+ monochrome themed icon, and full-density PNGs |

---

## 📥 下载与安装 / Download

前往 **[Releases 页面](https://github.com/jolin1314joker/v2rayNG_UI/releases)** 下载最新签名 APK：

Visit the **[Releases page](https://github.com/jolin1314joker/v2rayNG_UI/releases)** to download the latest signed APK:

- **`arm64-v8a`**（推荐 / Recommended）：适用于绝大多数现代 64 位 Android 手机与平板（体积更小）。
- **`armeabi-v7a`**：适用于较老的 32 位 ARM 设备。
- **`x86_64` / `x86`**：适用于 Android 模拟器或 x86 架构设备。
- **`universal`**：包含全部 ABI，适合不确定设备架构时使用。

> [!NOTE]
> 由于本仓库使用独立签名证书构建，若手机上已安装原版 `2dust/v2rayNG`，请先备份配置后卸载原版再安装，以免系统签名冲突。
> Because this fork uses its own signing certificate, please back up your configuration and uninstall the upstream `2dust/v2rayNG` before installing if you encounter a signature conflict.

---

## 🌐 Geoip & Geosite

- **中文**：`geoip.dat` 与 `geosite.dat` 位于 `Android/data/com.v2ray.ang/files/assets`（不同机型路径可能略有差异）。应用内更新会拉取 [Loyalsoldier/v2ray-rules-dat](https://github.com/Loyalsoldier/v2ray-rules-dat) 增强规则集，也可手动导入第三方 `.dat` 文件。
- **English**: `geoip.dat` and `geosite.dat` are stored in `Android/data/com.v2ray.ang/files/assets` (path may vary by device). Built-in asset updates fetch enhanced rule sets from [Loyalsoldier/v2ray-rules-dat](https://github.com/Loyalsoldier/v2ray-rules-dat), and custom `.dat` files can also be imported manually.

---

## 🛠️ 本地开发与构建 / Development & Build

```bash
# 1. 克隆仓库（包含子模块）/ Clone with submodules
git clone --recursive https://github.com/jolin1314joker/v2rayNG_UI.git
cd v2rayNG_UI

# 2. 编译 Debug APK 或运行单元测试 / Run unit tests or build Debug APKs
cd V2rayNG
./gradlew test
./gradlew assemblePlaystoreDebug
```

> 完整的 Release APK（含 `libhevtun` NDK 编译与 `libv2ray.aar` 核心下载）由 GitHub Actions [Build APK](.github/workflows/build.yml) 自动构建并发布至 Releases。
> Full Release APKs (including NDK `libhevtun` compilation and `libv2ray.aar` core bundling) are automatically built and published by the [Build APK](.github/workflows/build.yml) GitHub Actions workflow.

---

## 🙏 致谢 / Acknowledgements

- **[2dust/v2rayNG](https://github.com/2dust/v2rayNG)**：提供稳定强大的 Android V2Ray/Xray 客户端内核与完整业务逻辑。
- **[concord-net/FlClash](https://github.com/concord-net/FlClash)** & **[chen08209/prism_ui](https://github.com/chen08209/prism_ui)**：提供卓越的 Liquid Glass、Bento 卡片、HCT 表面阶梯与弹簧动效设计灵感。

---

## 📄 许可协议 / License

本项目采用 [MIT + NO CLAUDE License (MITNC-1.0)](./LICENSE)。
