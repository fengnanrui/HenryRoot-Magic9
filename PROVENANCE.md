# 构建来源与验证记录

## 当前发布信息

| 项目 | 值 |
|---|---|
| App 名称 | HenryRoot |
| 项目 / 仓库 | HenryRoot-Magic9 · `fengnanrui/HenryRoot-Magic9` |
| 版本名 | `1.41-magic9.10` |
| versionCode | `52` |
| 应用包名 | `com.aap.temproot.magic9`（固定，与官方 `com.aap.temproot` 共存） |
| APK 文件 | `release/HenryRoot-Magic9-v1.41-magic9.10.apk` |
| APK SHA-256 | `1502ab6626b997860e6c8d404a3d76bb3c371f1a0786c4ced2ce89aebde4b572`（18399879 字节） |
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
- **g890797 / AAP-125 适配资产**：来自 [HOneClick](https://github.com/superboyyy/HOneClick) v2.1-beta2（`superboyyy/HOneClick`，MIT，Copyright (c) 2026 superboyyy）的公开适配；资产路径与校验：
  - `assets/exp/AAP-125` → `app/assets/cve125/exp125`：`d285482a5a971bc8810a85b21faed2ae8cf9451ece22932c58210740aae59087`（442248 字节）
  - `assets/ko_patch` → `app/assets/cve125/ko_patch`：`2d39eec056f5893c794fb7fe96cb4dc237418d961e2d83ee5f54b456aa99b36e`（420520 字节）
  - `src/kernelsu/assets/syms/AAP-125.txt` → `app/assets/cve125/ko_syms-125.txt`：`5d60e3d8e2c2f5262d1e19599070c0b20e82970196ce5ca70d46cee37dff229c`（7824 字节；不要与 HOneClick 通用 `assets/ko_syms-125.txt` 的 `57ffa303…` 混淆）
  - `src/kernelsu/assets/lkm/AAP-125.ko` → `app/assets/cve125/ksu-template-125.ko`：`fc3827ea54cc4393451a9509ef79b37fddff4649c4a5ae849277c14691679dc6`（405309 字节；`vermagic=6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`，模块声明 GPL）
  - `assets/ksu_grant`：`ddb5fa4ab100f49e24248423983a7875b34ffa0d3efc649a76ee5e38271e0d4f`（418248 字节）；`assets/ksu_grant.sh`：`20eb77f225b91c344c1d8d7e99f029f570fe649b1c74bc59f9c0f31b91858271`；`assets/root_stage.sh`：`15f6840970a97ceb9d0876dc8061a3934a6585001f3853a8366b9481f0a1b20d`
  - HOneClick 的 `ko_patch.c` 为 GPL-2.0-only；`exp125` 属上游研究代码，HOneClick 对其再分发许可未单独明确（个人研究用途）；Honor 固件派生符号数据无开源许可声明。许可证与声明副本见 `licenses/HOneClick-LICENSE`、`licenses/HOneClick-THIRD-PARTY-NOTICES.md`。
- 漏洞链与公开研究：CVE-2026-99491（主链）、CVE-2026-98260（备用）、CVE-2026-53361（备用）；公开适配参考 HOneClick、woshigenm/CVE-2026-98260、Aoki-Shinshi/CVE-2026-53361（许可见各自资产目录）。
- 运行通道：[Shizuku](https://github.com/RikkaApps/Shizuku) / Shizuku-Next、无线调试、USB ADB。

## v1.41-magic9.10 (52) 新内核适配与实机验证

- **适配对象**：MagicOS `11.0.0.130(C00E126R101P2)`（Android 17 / SDK 37，安全补丁 `2026-12-01`），内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`，型号荣耀 Magic9 `MLY-AN00`。
- **代码改动**：新增 `Assets.extract125()` 和 `app/assets/cve125/`；`MainActivity` 增加 `REL_125`、99491 125 执行分支（固定 `/data/local/tmp` 暂存名、`exp.bootid`、`exp125 --stage pwn --no-avc --spray 512`、`ksu_grant`、`su -c id` 验收）；`supportsKernel` 支持 `g890797`；修复 `loadTargetSelection()` 与 `configureMagic9Defaults()` 在 OTA 后仍指向 `g142` 的问题并自动选择 99491；更新 UI 文案/已验证计数；`clean.sh` 增加 125 暂存清理。版本 `1.41-magic9.10 (52)`。
- **构建校验**：`aapt2 dump badging` 确认包名 `com.aap.temproot.magic9`、versionCode `52`、versionName `1.41-magic9.10`；`apksigner verify` 为 APK Signature Scheme v3 通过；APK 18399879 字节，SHA-256 `1502ab6626b997860e6c8d404a3d76bb3c371f1a0786c4ced2ce89aebde4b572`。
- **实机验证（最终 APK 覆盖安装后，干净重启）**：
  - 升级后初始环境：`uname -r` 为 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`，`getenforce=Enforcing`，`su` 不存在，`/proc/modules` 无 kernelsu。
  - 手动链初次使用通用 `assets/ko_syms-125.txt` 失败（`PATCHED=215 MISSING=10`，`finit_module ... errno=8 Exec format error`，`module_live=0`）；重启后改用 `syms/AAP-125.txt` 成功（`PATCHED=225 MISSING=0`，`finit_module flags=0 rc=0`，`module_live=1`，`LOADKSU DONE module_live=1`）。
  - 最终 App 端到端：Shizuku-NEXT server `uid=2000 / u:r:shell:s0`，HenryRoot `1.41-magic9.10` 自动选中 `荣耀 Magic9 / g890797 / CVE-2026-99491`；开机 334 秒点击“开始提权”，日志含 `使用 g890797 / AAP-125 适配载荷（Magic9）` 与 `LOADKSU DONE module_live=1`；`/proc/modules` 为 `kernelsu ... Live`；`su -c id` 为 `uid=0(root) gid=0(root) ... context=u:r:ksu:s0`；`getenforce=Enforcing`；`/data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`；`dumpsys media.camera` 为 `Number of camera devices: 23`。
  - App 共享偏好 `temp_root.xml`：`target_kernel_short=g890797`、`target_kernel_release=6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`、`chain=cve99491`、`manager=me.weishu.kernelsu`；`root_history` 记录 `[12-17 23:39:49] 越狱成功（KernelSU）` 与 `[12-17 23:40:08] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；`。
  - `g890797` 当前仅支持原版 KernelSU 官方管理器；`g142` 路径、相机修复与默认勾选逻辑未改动；PC USB 脚本仍为 g142 版（g890797 实机使用 App 内 Shizuku 通道）。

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
- v1.41-magic9.9 已完成本地构建、版本/签名校验，但未在设备端完成覆盖安装后的二次 UI 回归；该版仅调整版本号、仓库地址、文案与命名。
- v1.41-magic9.10 已完成升级后 g890797 的最终 APK 干净重启实机验证（Shizuku 通道），g142 分支与 KernelSU Next 分支未在本次升级后重测；USB 电脑端 g890797 载荷未单独实测。
