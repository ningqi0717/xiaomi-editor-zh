# 小米编辑器 · Xiaomi Editor 简体中文汉化版

[![Release](https://img.shields.io/github/v/release/ningqi0717/xiaomi-editor-zh?include_prereleases&label=release)](https://github.com/ningqi0717/xiaomi-editor-zh/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Android 9+](https://img.shields.io/badge/Android-9%2B-3ddc84.svg)](https://developer.android.com/about/versions/pie)

> **原作者：[Mohamad Ramadan（@mohamad-boop）](https://github.com/mohamad-boop)**
>
> 本项目是开源 Android 应用 **Xiaomi Editor** 的**非官方简体中文汉化版**。原项目、原始代码及设计归原作者所有；本仓库仅在其 `v0.1.0-beta` 基础上补齐中文界面，并整理发布。原作者并未参与、背书或维护本汉化仓库。

Xiaomi Editor 是一个免费的 Android 主题制作工具，可以直接在手机上制作、编辑 MIUI / HyperOS 主题（`.mtz`），内置主题编辑器、应用图标替换、开机动画工作室、实时预览与重启后重新应用主题的「守护」功能。

本汉化版保留原版功能与界面布局，将应用名称、主要界面、按钮、提示、错误信息及无障碍描述译为简体中文，适合希望直接使用中文界面的 MIUI / HyperOS 用户。

## 下载与安装

请前往 **[GitHub Releases](https://github.com/ningqi0717/xiaomi-editor-zh/releases/tag/v0.1.0-beta-zh1)** 下载。当前版本为 **`v0.1.0-beta-zh1`**，基于上游 **`v0.1.0-beta`**。

| 文件 | 说明 |
| --- | --- |
| [XiaomiEditor-0.1.0-beta-zh1.apk](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/XiaomiEditor-0.1.0-beta-zh1.apk) | 简体中文汉化 APK，直接安装即可 |
| [glossary.csv](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/glossary.csv) | 术语与译文对照表，791 条实际替换记录 |
| [inventory.csv](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/inventory.csv) | 47 个 Kotlin 源文件的 1,913 条字符串字面量盘点 |
| [zh-CN.patch](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/zh-CN.patch) | 相对上游 `v0.1.0-beta` 的 7 个汉化提交补丁 |
| [REPORT.md](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/REPORT.md) | 中文汉化报告：汉化范围、逐项对账、构建与验收 |

- **系统要求**：Android 9（API 28）及以上。
- **应用信息**：显示名称「小米编辑器」，包名 `app.xeditor`，版本 `0.1.0-beta`（`versionCode 1`）。
- **APK SHA-256**：`D88C858BBA2F4B85C7E28DF3207CF7D7523DAADC600D53EB4EB9D9925E05C9CA`

### 安装前必读

> **这个汉化包使用自签名 Debug 证书，与原版的签名不同，不能直接覆盖安装原版。**

1. 如果手机已安装官方原版 Xiaomi Editor，请先备份需要保留的主题、预设和图标配置，再卸载原版。
2. **卸载会清除原版的应用私有数据。** 已经单独导出到公共目录的文件通常不受影响，但仍建议额外备份。
3. 安装本汉化版 APK。Android 可能提示需要允许当前文件管理器或浏览器「安装未知来源应用」。
4. 本包是个人维护的 Debug 签名构建，不是上游官方发布，也不是官方安全更新。后续版本如果更换签名，同样需要先备份再卸载旧版才能安装。

使用 ADB 时，命令示例：

```bash
adb uninstall app.xeditor
adb install XiaomiEditor-0.1.0-beta-zh1.apk
```

## 功能简介

### 主题编辑

- 打开已有的 `.mtz`、通过 Shizuku 读取已安装主题，或从空白工程开始制作。
- 编辑桌面与锁屏壁纸、桌面布局、文件夹与搜索栏背景、最近任务背景、系统颜色和主题调色板。
- 调整状态栏、通知栏、控制中心、音量面板、导航栏、息屏显示等系统界面元素。
- 自定义指纹图标与解锁动画、字体、铃声、通知音和闹钟音。
- 支持混搭（从另一份主题复制部分组件）、自定义资源值、主题描述、预览图、预设及分区重置。

### 应用图标与实时预览

- 导入完整图标包，按 `appfilter.xml` 自动匹配应用；也可逐个搜索、选取、重置或跳过图标。
- 支持图标重新着色、图标遮罩、文件夹形状、动态日历/时钟、图标大小和图标标签颜色。
- 大量编辑页面提供即时预览；指纹等元素可按真实传感器的位置和大小显示预览。

### 开机动画工作室

- 从视频、GIF、图片帧或已有 `bootanimation.zip` 生成开机动画。
- 支持画面尺寸、位置、帧率、时长、循环/播放一次、256/128/64 色调色板压缩等设置。
- 可附带开机声音，添加到当前主题，或单独导出 `bootanimation.zip`、为已 root 设备生成 Magisk 模块。

### 导出、应用与守护

- 导出 `.mtz` 主题文件，或通过 Shizuku 安装到系统主题应用。
- 在仍开放主题管理器直接应用入口的 MIUI / HyperOS 版本上，可直接应用或「应用并保持」。
- **守护（Keeper）** 可在设备重启后重新应用选定的主题；部分读取、写入与权限操作依赖 [Shizuku](https://shizuku.rikka.app/)。

> 实际可用的主题应用方式、开机动画、字体、铃声及守护效果取决于手机型号、系统版本、HyperOS 策略及 root / Shizuku 环境。

## 简体中文汉化说明

- **上游基线**：`mohamad-boop/xiaomi-editor` 标签 `v0.1.0-beta`，提交 `270b4df0807b844d4a7975462477a5f9d8769796`。
- **实际替换**：共 **791** 条 = 783 个 Kotlin 可见字符串字面量 + 7 个原始模板内嵌元数据字段 + 1 个 Android 应用名称资源。
- **源码范围**：Git 差异涉及 28 个 `.kt` 文件与 `res/values/strings.xml`，共 703 行新增、703 行删除；没有新增依赖，没有改动业务逻辑、布局或主题处理流程。
- **保留内容**：标识符、资源键、文件路径、MIME、命令与脚本、XML 标签、格式占位符、稳定协议值，以及上游 `LICENSE` 和版权声明均保持原样。
- **验收结果**：`compileDebugKotlin` 与 `assembleDebug` 构建成功，零编译错误；最终 APK 已核对中文标签、运行时常量、ZIP 完整性与签名；在 Xiaomi 真机上完成安装、启动及中文首屏确认。
- **已知边界**：翻译针对 Xiaomi Editor 自身界面。Android 系统、第三方主题编辑器、图标包或系统主题应用自身显示的文字不在汉化范围内。尚未逐项点击全部流程或在真机上验证所有主题、字体、铃声和守护效果。

完整的逐项统计、补丁可重现性说明及验收记录见 [汉化报告](https://github.com/ningqi0717/xiaomi-editor-zh/releases/download/v0.1.0-beta-zh1/REPORT.md)。

## 兼容性说明

- 应用面向 MIUI / HyperOS 主题格式与系统能力设计，不同系统版本的可用功能不同。
- HyperOS 3 的主题应用只应用带有小米许可的主题，并会移除其他主题。Xiaomi Editor **不会创建或伪造许可文件，也不会绕过主题应用的许可校验**；在这类系统上只负责导出完成的主题，由用户自行选择其他工具处理。
- 解锁动画的启用开关、已安装主题读取、主题安装与部分权限设置可能需要 Shizuku。
- 本汉化版没有修改上述上游行为，因此汉化不会改变原版的主题兼容性或权限边界。

## 从源码构建

项目使用 Kotlin、Jetpack Compose 与 Android Gradle Plugin；本汉化版基于上游构建配置验证了以下环境：

- JDK 17
- Android SDK Platform 34
- Gradle 8.9（仓库附有 Gradle Wrapper；也可使用兼容的本地 Gradle）
- Build-Tools 34.0.0

在仓库根目录执行：

```bash
./gradlew assembleDebug
```

Windows 用户可使用仓库自带的 `build.bat`，或通过配置好 `JAVA_HOME` 与 `ANDROID_HOME` 的 Gradle 运行同一任务。生成的 APK 位于 `app/build/outputs/apk/debug/`。

> 仓库提供的是汉化源码，不包含签名密钥或预先放入版本库的 APK；请从 Releases 下载经核验的成品。自行构建的 APK 会使用你本机的 Debug 签名，签名不同则无法覆盖安装其他构建。

### 维护者参考

- `zh-CN.patch` 由上游基线 `270b4df0807b844d4a7975462477a5f9d8769796` 之后的 **7 个汉化代码提交**生成，可独立应用到上游源码并复现汉化后的源码树。
- 本仓库在 7 个汉化代码提交之后另有 README 等文档提交；文档改动不计入 `zh-CN.patch`，也不计入上述 791 条界面替换。
- 上游原始英文说明已完整保存在 [README.en.md](README.en.md)，供对照与追溯。

## 致谢与署名

- **原作者**：[Mohamad Ramadan（@mohamad-boop）](https://github.com/mohamad-boop)——Xiaomi Editor 的作者，原始项目地址：[mohamad-boop/xiaomi-editor](https://github.com/mohamad-boop/xiaomi-editor)。
- **HyperIcons 作者**：Stephen Benjamin——Xiaomi Editor 起始于其 MIT 开源的 HyperIcons，图标包匹配与 `.mtz` 图标构建等能力源自该项目。
- **Shizuku 作者**：[RikkaApps / Shizuku](https://github.com/RikkaApps/Shizuku)——为本应用需要 shell 权限的功能提供支持。
- **简体中文汉化与整理**：本仓库维护者（[ningqi0717](https://github.com/ningqi0717)），非原项目官方团队。

本项目与小米公司无关联，也未获其认可或背书。Xiaomi、MIUI、HyperOS、POCO 等为其各自权利人的商标。

## 许可证

原始项目及本汉化修改均遵循 **MIT License**。上游版权声明完整保留于 [LICENSE](LICENSE)：

- Copyright (c) 2026 Mohamad Ramadan
- Copyright (c) 2026 Stephen Benjamin（HyperIcons，本项目的起始基础）

如发现译文错误、遗漏或排版问题，欢迎在本仓库提交 Issue 或 Pull Request；涉及原版功能缺陷时，也建议同时反馈至[上游仓库](https://github.com/mohamad-boop/xiaomi-editor)。
