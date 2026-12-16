# 构建来源与验证记录

## 当前发布信息

| 项目 | 值 |
|---|---|
| App 名称 | HenryRoot |
| 项目 / 仓库 | HenryRoot-Magic9 · `fengnanrui/HenryRoot-Magic9` |
| 版本名 | `1.41-magic9.9` |
| versionCode | `51` |
| 应用包名 | `com.aap.temproot.magic9`（固定，与官方 `com.aap.temproot` 共存） |
| APK 文件 | `release/HenryRoot-Magic9-v1.41-magic9.9.apk` |
| APK SHA-256 | `6e5c6c9ade806be69f015e4c11acee3fcf33c2da08c05ea113c0faff03f96e3b` |
| 签名方案 | APK Signature Scheme v3（`signing/app.keystore`，alias `honor`） |
| 管理器 APK | `manager/KernelSU_v3.3.2_32767-release.apk`（SHA-256 `6ec8cf9be90b88328e9298702b43be42c1d12f8843c34dddf8de6bee38115790`） |

> 说明：`build.sh` 每次构建可能因 ZIP 条目时间戳产生不同 APK 字节；上表 SHA-256 对应随本发布包提供的 APK。

## 上游来源

- 基础项目：[HonorTempRoot](https://github.com/LJ6776/HonorTempRoot) v1.41（Magic9 第三方修改版，非官方版本）。
- 界面风格参考：[TimerRoot](https://github.com/kpgc10kai/TimerRoot)（MIT，Copyright (c) 2026 kpgc10kai）。
- Root 管理器：[KernelSU 官方版](https://github.com/tiann/KernelSU) v3.3.2 (32767)；可选保留 KernelSU Next。
- 内置官方载荷与 KernelSU v3.3.2 APK 内文件同哈希：
  - `app/assets/ksud`：`08f891d2a58e530458d9ee0554734a351449a9b9b5929fe30287fc728b133bc4`
  - `app/assets/kernelsu.ko`：`88dfa46395894a77bce9faeb617546a602f6b415c919c6253ffe7c8e5946ff85`
- 漏洞链与公开研究：CVE-2026-99491（主链）、CVE-2026-98260（备用）、CVE-2026-53361（备用）；公开适配参考 HOneClick、woshigenm/CVE-2026-98260、Aoki-Shinshi/CVE-2026-53361（许可见各自资产目录）。
- 运行通道：[Shizuku](https://github.com/RikkaApps/Shizuku) / Shizuku-Next、无线调试、USB ADB。

## v1.41-magic9.9 (51) 发布标准化

- 统一名称：`HenryRoot-Magic9` / App `HenryRoot`；构建产物 `out/HenryRoot-Magic9.apk`。
- 更新检查指向 `fengnanrui/HenryRoot-Magic9`；删除 manifest/Java/PC USB 工具中的旧管理器残留选项，PC USB 默认 `kernelsu`，仅保留 `kernelsu` / `ksunext`。
- 仓库结构：源码位于仓库根目录；加入 MIT `LICENSE`、`THIRD-PARTY-NOTICES.md`、`CHANGELOG.md`、GitHub Actions（`build.yml` / `release.yml`）、Issue 模板、签名说明、`SHA256SUMS`、`docs/screenshots/` 界面预览。
- 构建脚本：支持带空格路径；优先使用 `signing/app.keystore`，否则回退根目录 `app.keystore`。
- 校验：`aapt2 dump badging` 确认 `com.aap.temproot.magic9 / versionCode=51 / versionName=1.41-magic9.9`；`apksigner verify` 为 v3 签名通过；APK 约 17 MB。
- 本版业务代码未改动相机修复、漏洞链或默认勾选逻辑，仅做版本、仓库地址、文案、命名与构建标准整理。

## 界面与功能验证（v1.41-magic9.8 构建，UI 与当前一致）

- 四标签：主页 / 记录 / 终端 / 关于。
- 长说明自动收起 2 行并可“展开 ▾ / 收起 ▴”；漏洞链、运行通道、Root 管理器、更多选项默认收起显示关键摘要，可手动展开。
- 越狱后处理默认显示并勾选：相机 / 相册修复、荣耀遥测（HiView 三件 + CHR）、运营商信息收集、行为认证 / 反作弊；更多选项收进折叠组。
- 已删除“修复相机 / 相册”“打开相机”“打开相册”按钮；“开始提权”为大号圆角绿色渐变按钮。
- 关于页显示版本、包名与 KernelSU 官方参考入口。
- 截图与 UI dump：`research/camera-diagnosis/ui-v8-*.png` / `*.xml`；精简预览位于本仓库 `docs/screenshots/`。

## 原版 KernelSU v3.3.2 实机验证（v1.41-magic9.8 构建）

- 卸载旧管理器并重启，安装官方 KernelSU v3.3.2 (32767) 管理器；用内置官方载荷跑通 99491 主链：`/proc/modules` 出现 `kernelsu`，`ksud -V` 输出 `ksud 3.3.2 (uapi: 7)`，`su -c id` 为 `uid=0 context=u:r:ksu:s0`，`getenforce` 为 `Enforcing`；记录页显示“越狱成功（KernelSU）”。
- 相机关闭修复对照与修复验证详见 [CAMERA-NOTE.md](CAMERA-NOTE.md)：官方 KernelSU 未修复也会 `devices 23→0`，修复后恢复 `devices=23` 且相机 UI 正常。
- 默认 8 个组件（HiView 三件 + CHR、运营商三件、HnBehaviorAuth）卸载/恢复成功；可选杀毒插件仅卸载 `com.hihonor.securitypluginbase`，`com.hihonor.securityserver` 保持运行且 `enabled=1`；应用市场/系统管家可正常启动。
- 专项逆向核对（v1.41-magic9.7）：
  - `com.hihonor.behaviorauth`：本地 libsvm 触屏/滑动 Bot 检测，无 INTERNET 权限；仅 `com.hihonor.appmarket` 持有 `BEHAVIOR_AUTH_INTERNAL`；不参与系统人脸/指纹/统一认证/支付认证，默认勾选保留。
  - `com.hihonor.securityserver`：`android.uid.system` persistent 多 split 认证包，覆盖人脸、统一认证、跨设备认证、防窥、设备组、信任环、UniKeystore、防盗与 `SafetyCtrlService`；不可禁用/卸载，故保留启用，不提供卸载。
  - `com.hihonor.securitypluginbase`：仅病毒查杀插件，可选卸载并已实机验证卸载/恢复。
  - HiView 三件 + CHR、运营商三件套：均为遥测/信息收集组件，非认证组件；默认勾选卸载。
- 约束：不刷写分区、不清用户/相机数据、SELinux 保持 Enforcing、Root 仅本次开机有效；有 Root 时只检测不重复提权。

## 验证状态备注

- v1.41-magic9.8 及之前版本完成了原版 KernelSU 提权、相机对照、默认组件卸载/恢复与 UI 四页 review。
- 设备在最后一次重启后 USB 暂未重新枚举 ADB；v1.41-magic9.9 的 APK 已完成本地构建、版本/签名校验，但尚未在设备端完成覆盖安装后的二次 UI 回归；本版仅调整版本号、仓库地址、文案与命名，不涉及提权/相机逻辑。
