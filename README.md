# HenryRoot-Magic9

[![Build](https://github.com/fengnanrui/HenryRoot-Magic9/actions/workflows/build.yml/badge.svg)](https://github.com/fengnanrui/HenryRoot-Magic9/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

荣耀 Magic9（MLY-AN00 / MagicOS 11 / Android 17）临时 Root 工具，基于公开的 [HonorTempRoot](https://github.com/LJ6776/HonorTempRoot) v1.41 修改，界面风格参考 TimerRoot。

- **App 名称**：HenryRoot
- **项目名称 / 仓库**：`HenryRoot-Magic9`（`fengnanrui/HenryRoot-Magic9`）
- **当前版本**：`v1.41-magic9.10 (52)`
- **应用包名**：`com.aap.temproot.magic9`（固定，可与官方 `com.aap.temproot` 共存并覆盖升级）
- **默认 Root 管理器**：原版 **KernelSU 官方版 v3.3.2 (32767)**，内置官方 `ksud` + `android16-6.12` LKM
- **Root 有效期**：仅本次开机有效，不刷写分区、不清数据
- **当前适配**：旧内核 `g142`，以及升级后的 MagicOS `11.0.0.130` / 内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`（Magic9 / AAP-125）

> 仅用于本人设备或已获得明确授权的设备上的安全研究与学习。使用本工具可能触发内核崩溃或重启，请自行评估风险。

## 下载安装

1. 安装官方 KernelSU 管理器：`manager/KernelSU_v3.3.2_32767-release.apk`（或到 [KernelSU Releases](https://github.com/tiann/KernelSU/releases) 下载最新版）。
2. 安装 HenryRoot：`release/HenryRoot-Magic9-v1.41-magic9.10.apk`。
3. 打开 HenryRoot，选择运行通道（Shizuku / 无线调试 / USB 调试），等待开机满 5 分钟后点击“开始提权”。
4. 提权成功后按“越狱后处理”勾选项自动执行清理与维护；建议保持 **相机 / 相册修复** 默认勾选。

> 更新检查与“关于 → GitHub 项目”已指向 `fengnanrui/HenryRoot-Magic9`。发布新版本时请同步更新 `app/AndroidManifest.xml` 的 `versionCode` / `versionName` 与 `MainActivity.java` 中的版本说明。

## 功能

- 四标签界面：**主页 / 记录 / 终端 / 关于**。
- 长说明默认收起为 2 行，可点击“展开 ▾ / 收起 ▴”；漏洞链、运行通道、Root 管理器、更多选项默认收起并显示关键摘要，可手动展开。
- “开始提权”为大号圆角绿色渐变按钮。
- 漏洞链：
  - **CVE-2026-99491**（主链，g142 与 g890797 / Magic9 AAP-125 均已实机验证）
  - **CVE-2026-98260**（实验备用，g142 / g3a7ac / gfde）
  - **CVE-2026-53361**（实验备用，仅 g142）
- Root 管理器：默认原版 KernelSU 官方版；保留 KernelSU Next 可选。`g890797 / AAP-125` 载荷当前仅支持原版 KernelSU 官方管理器。
- 越狱后处理：
  - **相机 / 相册修复（默认勾选，可取消）**：补齐 `hal_camera_default` 的 SELinux socket 权限，重启相机 provider / cameraserver 并等待 camera devices 就绪；不关闭全局 SELinux、不删模块、不清相机数据。**实测原版 KernelSU 不修复也会出现相机 devices 23→0，因此建议保持勾选。**
  - 默认卸载荣耀遥测（HiView 三件 + CHR）、运营商信息收集三件、行为认证 / 反作弊（HnBehaviorAuth）。
  - 更多选项（折叠）：关闭开发者模式 / USB 调试 / 无线调试、禁用安全弹窗、可选卸载杀毒插件 `HnSecurityPluginBase`（保留 `SecurityServer`）、软重启。
  - 恢复已卸载模块。
- 记录页自动保存每次 Root、软重启、相机修复、模块卸载/恢复记录；终端页支持 ADB shell 与 `su`。
- 已删除旧版“修复相机 / 相册”“打开相机”“打开相册”按钮，仅保留勾选项。

## MagicOS 11.0.0.130 / g890797 适配（v1.41-magic9.10）

系统升级到 MagicOS `11.0.0.130(C00E126R101P2)`（Android 17 / SDK 37，安全补丁 `2026-12-01`，内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`）后，旧 `g142` 载荷不再匹配。本版接入 [HOneClick 2.1-beta2](https://github.com/superboyyy/HOneClick) 的公开 `AAP-125` 99491 适配资产：

- `app/assets/cve125/exp125`：AAP-125 99491 利用程序（`exp/AAP-125`，SHA-256 `d285482a…`）
- `app/assets/cve125/ko_patch`：LKM 符号修补工具（SHA-256 `2d39eec0…`）
- `app/assets/cve125/ko_syms-125.txt`：按内核使用的 `syms/AAP-125.txt` 符号子集（SHA-256 `5d60e3d8…`；必须使用该文件，不能用通用 `assets/ko_syms-125.txt`）
- `app/assets/cve125/ksu-template-125.ko`：`lkm/AAP-125.ko` 官方 KernelSU LKM 模板（SHA-256 `fc3827ea…`）
- `app/assets/cve125/ksu_grant`、`ksu_grant.sh`、`root_stage.sh`：HOneClick 的 KernelSU root fd 引导脚本/工具
- 运行时仍使用内置原版 KernelSU v3.3.2 `ksud`（SHA-256 `08f891d2…`）

App 会自动识别当前内核并把目标切到 `g890797`、把主链切到 `CVE-2026-99491`；`g142` 流程与相机修复/默认勾选项保持不变。

**实机验证（2026-12-17，Magic9 MLY-AN00，升级后的 11.0.0.130）**

- 干净重启后由 Shizuku-NEXT（server uid 2000 / `u:r:shell:s0`）提供 shell，在 HenryRoot `1.41-magic9.10` 点击“开始提权”，日志出现 `LOADKSU DONE module_live=1`。
- `/proc/modules` 出现 `kernelsu`；`/data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`；`su -c id` 为 `uid=0(root) ... context=u:r:ksu:s0`；`getenforce` 为 `Enforcing`。
- 记录页/`root_history` 记录“越狱成功（KernelSU）”与“越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理”。
- `dumpsys media.camera` 为 `Number of camera devices: 23`；相机修复仍默认勾选并保持 SELinux Enforcing。
- 失败排查记录：第一次直接使用通用 `assets/ko_syms-125.txt` 时输出 `PATCHED=215 MISSING=10` 且 LKM 加载 `Exec format error`；改用 `syms/AAP-125.txt` 后输出 `PATCHED=225 MISSING=0`、`finit_module rc=0`、`module_live=1`。同一开机周期失败后必须重启再试。

> 说明：电脑端 USB 脚本（`tools/pc-usb-root` / `app/assets/pc-usb-root`）目前仍内置 `g142` 载荷；`g890797` 请在 App 内使用 Shizuku 或无线调试通道提权。

## 界面预览

| 主页 | 越狱后处理 | 记录 | 关于 |
|---|---|---|---|
| ![主页](docs/screenshots/home.png) | ![越狱后处理](docs/screenshots/post-root.png) | ![记录](docs/screenshots/records.png) | ![关于](docs/screenshots/about.png) |

## 名称与版本规范

| 项目 | 规范 | 示例 |
|---|---|---|
| 仓库 / 项目名 | `HenryRoot-Magic9` | `fengnanrui/HenryRoot-Magic9` |
| App 名称 | `HenryRoot` | — |
| 版本名 | `1.41-magic9.<序号>` | `1.41-magic9.10` |
| versionCode | `50 + 序号` | `52` |
| APK | `release/HenryRoot-Magic9-v<版本>.apk` | `HenryRoot-Magic9-v1.41-magic9.10.apk` |
| 发布包 | `HenryRoot-Magic9-v<版本>.zip` | `HenryRoot-Magic9-v1.41-magic9.10.zip` |
| Git 标签 | `v<版本>` | `v1.41-magic9.10` |

当前版本及以后默认且推荐 **KernelSU 官方版**，发布文件名与仓库文档中不再使用旧管理器名称。

## 文档

- [CHANGELOG.md](CHANGELOG.md) — 功能变更、逆向核对与验证记录
- [CAMERA-NOTE.md](CAMERA-NOTE.md) — 相机异常根因、原版 KernelSU 对照实验与修复
- [PROVENANCE.md](PROVENANCE.md) — 构建来源、签名、SHA 与实机验证记录
- [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) — 第三方项目与许可证说明
- [SHA256SUMS](SHA256SUMS) — 发布文件校验值

## 构建

环境要求：JDK 17（或兼容 JDK 8 语法）、Android SDK Platform 35、Build Tools 34.0.0。

```bash
export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"   # Linux 可为 /opt/android-sdk 或 $ANDROID_HOME
export PATH="$ANDROID_SDK_ROOT/build-tools/34.0.0:$PATH"
bash build.sh
```

产物：`out/HenryRoot-Magic9.apk`（v3 签名）。

- 构建脚本会优先使用 `signing/app.keystore`，不存在时回退到根目录 `app.keystore`。
- 签名信息见 [signing/README.txt](signing/README.txt)（测试密钥，keystore 密码 `123456`，alias `honor`）。
- 内置原版 KernelSU v3.3.2 官方载荷：
  - `app/assets/ksud` — SHA-256 `08f891d2a58e530458d9ee0554734a351449a9b9b5929fe30287fc728b133bc4`
  - `app/assets/kernelsu.ko` — SHA-256 `88dfa46395894a77bce9faeb617546a602f6b415c919c6253ffe7c8e5946ff85`
  - `app/assets/cve125/exp125` — SHA-256 `d285482a5a971bc8810a85b21faed2ae8cf9451ece22932c58210740aae59087`
  - `app/assets/cve125/ko_syms-125.txt` — SHA-256 `5d60e3d8e2c2f5262d1e19599070c0b20e82970196ce5ca70d46cee37dff229c`
  - `app/assets/cve125/ksu-template-125.ko` — SHA-256 `fc3827ea54cc4393451a9509ef79b37fddff4649c4a5ae849277c14691679dc6`

## GitHub Actions

- `.github/workflows/build.yml`：push / PR / 手动触发构建 APK 并上传 artifact。
- `.github/workflows/release.yml`：推送 `v*` 标签时构建并创建 GitHub Release，自动上传带版本号的 APK 与 `SHA256SUMS`。

## 致谢

- [HonorTempRoot](https://github.com/LJ6776/HonorTempRoot)
- [TimerRoot](https://github.com/kpgc10kai/TimerRoot)（界面风格参考）
- [KernelSU](https://github.com/tiann/KernelSU)
- [KernelSU Next](https://github.com/KernelSU-Next/KernelSU-Next)
- [Shizuku](https://github.com/RikkaApps/Shizuku)
- [HOneClick](https://github.com/superboyyy/HOneClick)

## License

[MIT](LICENSE) · 第三方组件许可见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。
