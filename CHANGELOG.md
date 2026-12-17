# 更新日志（CHANGELOG）

当前版本：**v1.41-magic9.13 (55)** · 默认 Root 管理器：**原版 KernelSU v3.3.2 官方版**

## v1.41-magic9.13 (55) — 修复 125 家族 LKM 版本过旧导致 KernelSU 提示“需要更新内核”

- **问题**：提权后 KernelSU 管理器显示 `版本：32680-5`（内核 UAPI 5）而管理器为 `v3.3.2 (32767-7)`（UAPI 7），首页出现“需要更新内核”。根因是 g142 的 LKM 已升级到官方 v3.3.2，但 125 家族 16 个内置适配仍用 HOneClick 2.1-beta2 的 v3.3.1 LKM。
- **修复**：16 个内置适配（AAP/MLM/AAK/BRM/BRS/BVL/CGA/CGL/DNP/ELI/FCP/PGS/ROD2/ROL/VKJ/WKL-117）的 `ksu-template-125.ko` 全部换成 KernelSU 官方 v3.3.2 按 KMI LKM 并改写目标 vermagic；`ko_syms-125.txt` 升级为完整符号表（242/243/246 行，原 225/226/229 行缺 19 个新符号，直接加载会失败）。实机 g890797 验证旧符号表失败、完整 242 符号表成功加载，管理器显示 `工作中 [越狱模式] 版本：32767-7`，不再提示更新内核。
- **覆盖与校验**：13 个缺失内核的 boot 从荣耀 OTA 远程提取并由 `vmlinux-to-elf` 恢复符号表；全部 16 个 tag 与原 HOneClick 符号表逐项核对 0 差异（PGS 保留既定 ubsan fallback）。`tools/make-125-pack.sh` 同步支持复用新资产；旧外置包需重新生成或删除。
- **构建**：`1.41-magic9.13 (55)`；APK 29,170,534 字节，SHA-256 `d62ae2eaf4cefa2d4b99a92afb7d1f313c054bcf9bec4cb2a44c35914949b26f`；v3 签名通过。
- **实机验证（2026-12-18，Magic9 / g890797 / 外置包已同步更新）**：
  - 覆盖安装 `.13` 并重启，开机 381 秒通过 Shizuku 提权成功：`kernelsu ... Live`、`su -c id` 为 `uid=0(root) gid=0(root) groups=0(root) context=u:r:ksu:s0`；后处理完成后 `getenforce=Enforcing`、`Number of camera devices: 23`，`root_history` 追加 `[12-18 02:44:55] 越狱成功（KernelSU）` 与 `[12-18 02:45:14] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；…`。
  - 强制停止并重开 KernelSU 管理器：显示 `LKM / 工作中 [越狱模式] / 版本：32767-7`，管理器版本 `v3.3.2 (32767-7)`，**不再出现“需要更新内核”**；`/data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`。
  - 对比：旧 225 符号表加载 v3.3.2 LKM 时 `finit_module` 失败（19 个新符号未解析）；完整 242 符号表成功。

## v1.41-magic9.12 (54) — 放开 5 分钟与同开机失败重试限制（仅提示不拦截）

- **移除 5 分钟强制等待**：`run()` 中开机时间 `< 300 秒` 时不再调用 `waitForUptime()` 弹倒计时窗，只追加 `[!] 开机时间不足 5 分钟（仅提示，不等待、不拦截，直接继续；如失败可稍后重试或重启后再试）` 并立即执行。
- **移除同开机失败/已尝试阻断**：`PARKED` 标记与 `exp.bootid` 命中时只追加提示日志并继续，不再弹「需要重启」对话框；`KernelSU 已加载但 su 不可用` 也改为提示，可重启后再试。失败弹窗明确提示可直接再次点击「开始提权」重试；多次失败再建议重启。
- **同步其他入口**：`assets/cve98260/run.sh` 同开机 `PARKED` 改为提示并移除标记继续尝试；PC USB 脚本 `tools/pc-usb-root/usb_root.sh` / `usb_root.ps1` 与 `app/assets/pc-usb-root/` 副本同步改为 5 分钟/标记只提示不退出；界面提示文案同步更新。
- **验证与说明**：v1.41-magic9.12 构建/版本为 `54` / `1.41-magic9.12`，APK 28,781,414 字节，SHA-256 `53b0fe5f9652046ce905177066efa2b1f7da851488c460154177795f0a0edcdd`。实测在开机约 1 分钟时点击「开始提权」会立即进入执行（不等 5 分钟），随后上游漏洞链触发重启；说明 5 分钟稳定性窗口仍存在，但已按要求改为提示而非拦截。
- **实机验证（2026-12-18，外置适配包仍生效）**：
  - 开机约 55 秒（不足 5 分钟）点击「开始提权」立即进入执行、未等倒计时；随后上游链触发重启。
  - 重启后待开机 314 秒，把当前 boot_id 写入 `/data/local/tmp/cve99491/exp.bootid` 与 `PARKED` 模拟同开机已尝试/失败标记，再点击「开始提权」；未见拦截（不弹“需要重启”），开机 380 秒时 `kernelsu` 已 `Live`、`su -c id` 返回 `uid=0(root) context=u:r:ksu:s0`。随后 USB ADB 掉线，未及复核相机与历史记录。详见 `PROVENANCE.md`。

## v1.41-magic9.11 (53) — 多内核扩展、未来内核外置适配包与放开按钮门槛

- **内置 HOneClick 125 家族 16 个内核适配**：
  - 新增 `app/assets/` 下 16 个适配目录：`cve125`（AAP-125）、`cve125-mlm`（MLM-125）、`cve125-aak`、`cve125-brm`、`cve125-brs`、`cve125-bvl`、`cve125-cga`、`cve125-cgl`、`cve125-dnp`、`cve125-eli`、`cve125-fcp`、`cve125-pgs`、`cve125-rod2`、`cve125-rol`、`cve125-vkj`，以及 `cve117-wkl`（WKL-125 复用 HOneClick 117 资产）。每个目录含 `exp125`、`ko_patch`、`ko_syms-125.txt`、`ksu-template-125.ko`、`ksu_grant`、`ksu_grant.sh`、`root_stage.sh`、`LICENSE`、`THIRD-PARTY-NOTICES.md`。
  - `Assets.java` 新增 `EMBEDDED_125` 注册表（release → 资产目录 / tag）及 `embedded125Tag()` / `embedded125Prefix()` / `isEmbedded125()`；`extract125(ctx, release)` 改为按当前 release 选择对应内置资产（外置包仍最优先）。
  - 覆盖内核：`5.15.194` ELI/PGS，`6.1.157` BVL/CGA/CGL/DNP/FCP/ROD2/ROL，`6.6.118` VKJ，`6.6.139` AAK/BRS，`6.12.81` AAP/MLM，`6.18.21` BRM/WKL（117）；`MainActivity` 的 `KERNELS` 扩至 26 个内核、`MODEL_VERSIONS` 扩至 50 条机型映射；每个内核按 `uname -r` 自动识别并走 KernelSU 官方 99491 分支。
  - 验证状态：`AAP-125`（g890797）与 `g142` 已验证；其余 15 个内置适配为 HOneClick 2.1-beta2 上游适配/上游实验（未在本机逐内核实机验证）；上游注意 PGS/PGT/PGT20、ROL、WKL 的限制。
- **外置内核适配包（面向未来 OTA 内核，无需重编 APK）**：
  - App 启动时扫描 `/sdcard/Android/data/com.aap.temproot.magic9/files/kernels/<uname-r>/`；目录名与当前 `uname -r` 完全一致且包含 7 个非空文件（`exp125`、`ko_patch`、`ko_syms-125.txt`、`ksu-template-125.ko`、`ksu_grant`、`ksu_grant.sh`、`root_stage.sh`；可选 `ksud`）时登记为外置 125 适配包。
  - `supportsKernel(99491)` 自动接受外置包内核；`Assets.extract125(ctx, release)` **优先**读取外置包（拷贝到 App 外部 `bin125/` 供 shell 使用），未提供 `ksud` 时使用内置原版 KernelSU v3.3.2 `ksud`；删除目录即回退内置资产。
  - 日志提示 `检测到外置内核适配包: 外置适配包 / g<hash>`，状态显示 `外置适配包（g<hash>）`；`kernelAdapterLabel()` / `kernelAdapterShort()` 对外置包优先于同名内置 release 显示；仍仅支持原版 KernelSU 官方管理器和 99491 链。
  - 新增 `tools/make-125-pack.sh`：从 HOneClick 目录按 tag 生成外置包（校验 7 个文件、提示 LKM vermagic、打印 SHA-256 与 `adb push` 命令）；已对 AAP-125、MLM-125 生成测试通过。
  - 安全校验：外置目录名限制不含 `/` 或 `..`；必须 7 个文件非空；符号表仍是每内核独立版本，不能用通用 `ko_syms-125.txt`。
- **放开按钮门槛（自动对齐当前内核）**：
  - 点击“开始提权”时，如果所选机型/内核与当前内核不一致，但当前内核有内置适配或外置适配包，自动把目标对齐到当前内核、保存并继续，不再被子型号/旧目标选择阻断；仅当前内核无载荷时弹窗提示。
  - 更新漏洞链摘要/关于文案为“g142/g890797 已验证 · 125 家族 16 内核”；数据库对话框显示外置包、全部机型/内核状态。
- **实机验证（外置适配包路径，2026-12-18，Magic9 MLY-AN00 / MagicOS 11.0.0.130 / g890797）**：
  - 将 AAP-125 的 7 个文件放入 `/sdcard/Android/data/com.aap.temproot.magic9/files/kernels/6.12.81-android16-6-g890797cbdad4-abogki586174351-4k/` 后，App 日志出现 `检测到外置内核适配包: 外置适配包 / g890797cbdad4`、`使用 外置适配包 / g890797cbdad4 适配载荷（Magic9）`；开机 528 秒点击“开始提权”成功。
  - Root 后：`su -c id` 为 `uid=0(root) ... context=u:r:ksu:s0`；`/proc/modules` 有 `kernelsu ... Live`；`getenforce=Enforcing`；`ksud 3.3.2 (uapi: 7)`；`dumpsys media.camera` 为 `Number of camera devices: 23`。
  - `temp_root.xml` 记录：`[12-18 00:12:35] 越狱成功（KernelSU）`、`[12-18 00:12:56] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；`；`target_kernel_short=g890797`、`target_kernel_release=6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`、`chain=cve99491`、`manager=me.weishu.kernelsu`。
  - 最终 APK 已覆盖安装并确认版本 `1.41-magic9.11`、界面显示“125 家族 16 内核”，已有 Root 与相机状态正常（camera devices=23、Enforcing）；其余 15 个内置内核未在本机逐一切换实机验证。
- **版本/构建**：`1.41-magic9.11 (53)`；APK 28,781,414 字节，SHA-256 `5c4bb4b78bb94d6da5c2adc52a4a3c6f098db4a1c9d73173498b57d6a7ec7a05`；v3 签名通过；`aapt2` 确认 versionCode 53 / versionName 1.41-magic9.11。

## v1.41-magic9.10 (52) — 适配 MagicOS 11.0.0.130 / g890797（Magic9 / AAP-125）

- **系统升级背景**：设备从 MagicOS 11.0.0.117 / g142 升级到 `11.0.0.130(C00E126R101P2)`（Android 17 / SDK 37，安全补丁 `2026-12-01`），内核变为 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`，旧 `g142` 载荷不再匹配；升级后 `su` 不存在、SELinux Enforcing。
- **接入 HOneClick 2.1-beta2 的 AAP-125 99491 适配**：
  - 新增 `app/assets/cve125/`：`exp125`（`exp/AAP-125`，442248 字节，SHA-256 `d285482a5a971bc8810a85b21faed2ae8cf9451ece22932c58210740aae59087`）、`ko_patch`（420520 字节，`2d39eec056f5893c794fb7fe96cb4dc237418d961e2d83ee5f54b456aa99b36e`）、`ko_syms-125.txt`（`syms/AAP-125.txt`，7824 字节，`5d60e3d8e2c2f5262d1e19599070c0b20e82970196ce5ca70d46cee37dff229c`）、`ksu-template-125.ko`（`lkm/AAP-125.ko`，405309 字节，`fc3827ea54cc4393451a9509ef79b37fddff4649c4a5ae849277c14691679dc6`）、`ksu_grant`（`ddb5fa4ab100f49e24248423983a7875b34ffa0d3efc649a76ee5e38271e0d4f`）、`ksu_grant.sh`、`root_stage.sh`。
  - 运行时仍使用原版 KernelSU v3.3.2 官方 `ksud`（`08f891d2…`）；`g890797` 当前仅支持原版 KernelSU 官方管理器。`g142` 流程和 KernelSU Next 支持不变。
  - `Assets.extract125()` 解出 125 资源；`MainActivity` 新增 `REL_125`、99491 125 分支：部署到 `WORK` 与 `/data/local/tmp` 固定名，写入 `exp.bootid` 标记，执行 `./exp125 --stage pwn --no-avc --spray 512`，确认 `LOADKSU DONE module_live=1` 后执行 `ksu_grant` 并验收 `su -c id`。
- **修复升级后目标/漏洞链未自动切换**：
  - `loadTargetSelection()` 在已保存的目标内核与当前内核不一致且当前内核在机型库内时，优先匹配当前内核；
  - `configureMagic9Defaults()` 不再把 Magic9 硬编码为 `g142`，改为按 `Os.uname().release` 匹配 `MODEL_VERSIONS`，并自动选用首选 99491 主链；
  - `supportsKernel(CHAIN_99491, …)` 同时接受 `g142` 与 `g890797`；`CHAIN_53361` 仍只匹配 `g142`。
- **UI/数据库与清理同步**：`g890797` 条目标记为“Magic9 / AAP-125（实机验证）”；漏洞链摘要、支持机型、内核载荷说明改为 `g142 / g890797 已验证`；已验证/实验数量更新为 2；`clean.sh` 增加 125 暂存文件清理。相机修复与默认勾选项未改动。
- **版本**：`1.41-magic9.10 (52)`；APK 18399879 字节，SHA-256 `1502ab6626b997860e6c8d404a3d76bb3c371f1a0786c4ced2ce89aebde4b572`。

### 实机验证（2026-12-17）

1. **手动验证载荷（干净重启 + ADB shell uid 2000）**：
   - 首次误用 HOneClick 通用 `assets/ko_syms-125.txt`（7945 字节），`exp125` 输出 `PATCHED=215 MISSING=10`，`finit_module flags=0 rc=-1 errno=8 (Exec format error)` → `module_live=0`；重启后改用 `syms/AAP-125.txt`（7824 字节），输出 `XINDEX_REPAIRED=0`、`PATCHED=225 MISSING=0`、`[ksu] finit_module flags=0 rc=0 errno=0 (Success)`、`module_live=1 enforce=1`、`LOADKSU DONE module_live=1`。
   - `su -c id` 返回 `uid=0(root) gid=0(root) groups=0(root) ... context=u:r:ksu:s0`；`getenforce` 为 `Enforcing`；`/proc/modules` 为 `kernelsu ... Live`；`ksud 3.3.2 (uapi: 7)`。
2. **HenryRoot App 端到端验证（干净重启 + Shizuku-NEXT）**：
   - Shizuku-NEXT server 以 `uid=2000(shell) u:r:shell:s0` 运行（通过其 `libshizuku.so` 由电脑 ADB 启动），App 授权显示 `pingBinder=true`、`permission=GRANTED`、`server uid=2000`。
   - 打开升级后的 App `1.41-magic9.10`，自动选中“荣耀 Magic9 / g890797 / CVE-2026-99491”；开机 334 秒点击“开始提权”，日志依次出现 `使用 g890797 / AAP-125 适配载荷（Magic9）`、`执行 CVE-2026-99491（AAP-125 / Magic9）…`、`LOADKSU DONE module_live=1`。
   - Root 成功后：`/proc/modules` 出现 `kernelsu`；`su -c id` 为 `uid=0 ... context=u:r:ksu:s0`；`/data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`；`getenforce=Enforcing`；`dumpsys media.camera` 为 `Number of camera devices: 23`。
   - App `temp_root.xml` 的 `root_history` 写入：`[12-17 23:39:49] 越狱成功（KernelSU）`、`[12-17 23:40:08] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；`；`target_kernel_short=g890797`、`chain=cve99491`、`manager=me.weishu.kernelsu`。
   - 说明：电脑端 USB 脚本仍内置 g142 载荷，未在 g890797 上单独跑 USB 脚本；g890797 实机验证使用 App 内 Shizuku 通道。相机修复默认勾选并执行；本次未重复做“取消勾选 → devices 0”的对照实验。

## v1.41-magic9.9 (51) — GitHub 发布标准化

- **统一名称**：项目名 `HenryRoot-Magic9`，App 名 `HenryRoot`，不再在发布文件名或当前文档标题中使用旧管理器名称；默认且唯一推荐原版 KernelSU 官方版。
- **版本命名规范**：`1.41-magic9.<序号>`，`versionCode = 50 + 序号`；本版 `1.41-magic9.9 (51)`。APK 文件名 `HenryRoot-Magic9-v1.41-magic9.9.apk`，源码/发布包 `HenryRoot-Magic9-v1.41-magic9.9.zip`。
- **更新检查指向新仓库**：`UPDATE_REPO=fengnanrui/HenryRoot-Magic9`、`GITHUB_URL=https://github.com/fengnanrui/HenryRoot-Magic9`；设置页/关于页“检查更新”和“GitHub 项目”直接对应新仓库。
- **清理旧管理器残留**：移除 manifest 中的旧包查询、管理器识别/下载备注分支、`English` 说明和 PC USB 工具中的旧管理器选项；PC USB 工具默认 `kernelsu`，仅保留 `kernelsu` / `ksunext` 两种选择。早期版本的历史记录保留在下方，不影响当前使用。
- **GitHub 仓库标准化**：增加 MIT `LICENSE`、`THIRD-PARTY-NOTICES.md`、标准英文文件名、`.github/workflows/build.yml`、`.github/ISSUE_TEMPLATE/bug_report.yml`、`signing/README.txt`；源码调整到仓库根目录，`README.md` / `CHANGELOG.md` / `CAMERA-NOTE.md` / `PROVENANCE.md` / `SHA256SUMS` 完整提供。
- **构建脚本输出改名**：产物改为 `out/HenryRoot-Magic9.apk`；`build.sh` 支持带空格的路径，keystore 支持 `signing/app.keystore` 或根目录 `app.keystore`。
- **构建校验**：`aapt2 dump badging` 确认包名 `com.aap.temproot.magic9`、`versionCode=51`、`versionName=1.41-magic9.9`；APK v3 签名验证通过；SHA-256 `6e5c6c9ade806be69f015e4c11acee3fcf33c2da08c05ea113c0faff03f96e3b`。

本源码是 HonorTempRoot v1.41 的第三方修改版，不是 HonorTempRoot 或 TimerRoot 官方版本。品牌改名为 **HenryRoot**，包名仍为 `com.aap.temproot.magic9`，用于与官方 `com.aap.temproot` 共存和覆盖升级。

## 界面与功能

- 品牌与文案：主页标题、应用名、通知/日志/更新检查 UA 统一为 HenryRoot；保留 HonorTempRoot 上游漏洞链与原版 KernelSU 官方管理器流程。
- 底部四标签：**主页 / 记录 / 终端 / 关于**。
  - **主页**：漏洞模型、Root 管理器选择、运行通道、越狱后处理与清理。
  - **记录**：自动保存每次 Root 成功/失败、越狱后处理、相机修复、模块卸载/恢复和软重启记录，并可复制或清空；同时保留本次运行日志。
  - **终端**：在 App 内执行 ADB shell 命令，可勾选 `su` 以 Root 身份执行；复用当前 Shizuku / 无线调试通道。
  - **关于**：版本与包名、Magic9 临时 Root 项目说明、参考项目链接（主要列出 HonorTempRoot、HOneClick、KernelSU 官方等 Magic9 相关项目；不写 TimerRoot 项目）。
- 保留并明确展示“漏洞模型（漏洞链）”：CVE-2026-99491 / 98260 / 53361 及原有风险说明。
- 保留“Root 管理器选择”，保存用户选择；仅首次无有效选择时默认原版 KernelSU 官方管理器。
- 保留设置、电源、USB/无线/Shizuku 通道、内核详情、临时文件清理与执行日志。

## 越狱后处理（统一卡片）

- 相机 / 相册修复：**默认勾选**（可手动取消），Root 成功后第一步执行，避免后续关闭调试/软重启影响修复。
  - 为 `hal_camera_default` 补齐自身 `socket` SELinux 权限，重启相机 provider / cameraserver 并轮询 `dumpsys media.camera` 等待设备数大于 0（实测 23）。
  - 不关闭全局 SELinux（保持 Enforcing）、不删除模块、不清空相机数据、不刷写分区。
  - v8 起删除“修复相机 / 相册”“打开相机”“打开相册”三个按钮，只保留勾选项。
- 其余勾选项分别独立持久保存（默认值如下）：
  - `关闭开发者模式`（默认关闭）：`settings put global development_settings_enabled 0`；不会主动修改 `adb_enabled`。
  - `关闭 USB 调试`（默认关闭）：`settings put global adb_enabled 0`；会断开 USB ADB，部分系统也可能影响无线 ADB。
  - `关闭无线调试`（默认关闭）：`settings put global adb_wifi_enabled 0`；会断开无线调试（免 Shizuku 通道）。
  - `禁用安全弹窗`（默认关闭）：关闭风险检测/病毒查杀/反诈云查/无线安全检测等 Settings 键，并允许非市场安装、关闭 ADB 安装确认弹窗。
  - `卸载荣耀遥测`（**默认勾选**）：卸载 `com.hihonor.hiview`、`com.hihonor.hiviewpush`、`com.hihonor.hiviewtunnel` 与 `com.hihonor.android.chr`（HnChrService，用户体验计划遥测）。
  - `卸载运营商信息收集`（**默认勾选**）：卸载 `com.hihonor.regservice`、`com.hihonor.android.UEInfoCheck`、`com.hihonor.android.AutoRegSms`。
  - `卸载行为认证 / 反作弊`（**默认勾选**）：卸载 `com.hihonor.behaviorauth`（HnBehaviorAuth，含 `HwBehaviorBotDetector` / `getBotDetectResult`，HiView 四件套之一，本地分析点击/滑动/加速度判断自动脚本）。
  - `卸载杀毒插件`（默认关闭，可选）：只卸载 `com.hihonor.securitypluginbase`（系统管家病毒查杀插件，含 AntivirusService / AntivirusAbilityProvider 及奇虎/Avlsec/AntiFraud 插件）；**不卸载也不禁用** `com.hihonor.securityserver`。
  - `越狱后软重启`（默认关闭）：最后执行 `setprop ctl.restart zygote`，仅重启 Android 用户空间，保留内核临时 Root；App 与 Shizuku 需重新打开。
- 新增“恢复已卸载模块”按钮：通过 `cmd package install-existing --user 0 <包名>` 恢复 HiView / CHR 遥测、运营商信息收集、行为认证、杀毒插件；并确保 SecurityServer 已安装且启用。

## 遥测组件调研与副作用

- **HiView 三件 + BehaviorAuth（网上常称“HiView 四件套”）+ CHR**：HiView / HiViewPush / HiViewTunnel 可读取/统计应用安装与使用信息、设备标识与日志回传、接收云端推送；BehaviorAuth 根据触摸和传感器数据判断自动脚本；`com.hihonor.android.chr`（HnChrService）为“用户体验计划”遥测/日志采集组件。实测均可 `pm uninstall -k --user 0` 成功并可恢复；影响主要是日志/诊断/用户体验改进相关功能。
- **运营商三件套**：RegService（移动，`HnCmccDm`）、UEInfoCheck（电信/联通）、AutoRegSms（电信自动注册短信）。它们会采集设备/网络/应用等信息用于运营商终端管理；实测均可卸载并恢复。个别运营商/机型在罕见情况下可能影响自动注册或 VoLTE/APN，恢复即可。
- **杀毒插件 / 安全公共服务（逆向核对）**：`com.hihonor.securitypluginbase` 是系统管家病毒查杀插件基座（AntivirusService / AntivirusAbilityProvider），可卸载/恢复，影响仅为病毒查杀插件缺失，默认关闭可选；`com.hihonor.securityserver` 为 `sharedUserId=android.uid.system`、persistent 多 split 认证包，负责 `SafetyCtrlService`（应用身份签名 `getSafetySignature`）、HnFaceRecognizeService（人脸）、HnUnifiedAuthService（统一认证）、InterDevAuthService（跨设备认证）、HnAntiPeepingService（防窥）、HnBioInfoSyncService（人脸/生物信息同步）、TrustCircleManagerService（信任环）、HwDeviceGroupAuthService（设备组认证）、HwUniKeystoreService、HnAntiTheftDetectionService（连接查找设备）。实测 `pm uninstall` 报 `DELETE_FAILED_ABORTED`、`pm disable-user` 仍为 enabled，且社区反馈误删会黑屏/影响人脸与认证，因此**不再提供卸载，保持默认启用**。
- **行为认证 / 反作弊**：属于安全/认证链的一环，极少数情况下可能影响支付、指纹等认证，默认勾选但可取消或一键恢复。
- 设置项可用 `settings put` 恢复：`global app_check_risk 1`、`system hsm_antivirus 1`、`global fraud_cloud_security_check 1`、`global wifi_cloud_security_check 1`、`secure adb_install_need_confirm 0`、`secure install_non_market_apps 1`；`global development_settings_enabled` / `adb_enabled` / `adb_wifi_enabled` 可在设置中重新打开。
- 所有卸载均带 `-k --user 0`，保留数据且无需刷写分区；完整重启后临时 Root 失效，需要重新提权。

## 载荷与安全

- 不再内置旧版管理器载荷；使用原版 KernelSU v3.3.2 (32767) 最新官方 `ksud` 与 `lkm-aarch64-android16-6.12_kernelsu.ko`。
- KernelSU Next 仍从已安装 APK 提取载荷；备用链仍按上游要求限制 KernelSU 官方管理器。
- `assets/pc-usb-root/` 更新为 Magic9 专用 USB 恢复脚本及对应原版 KernelSU v3.3.2 载荷；USB 脚本在 Root 成功后仍会执行相机保护与就绪等待。
- 保留完整内核匹配、PARKED、已 Root、重复执行和开机安全窗口检查，未修改竞态参数。
- 5 分钟倒计时的界面说明：它是上游漏洞链的内存状态/喷溅稳定窗口，不是 Root 服务启动耗时，也不保证成功；倒计时可取消。
- 实机验证：`1.41-magic9.7 (49)` 安装覆盖成功；默认勾选项为荣耀遥测（HiView 三件 + CHR）、运营商信息收集、行为认证/反作弊；越狱后处理在“已处于 Root”检测流程中执行成功：`CAMERA_READY devices=23 SELinux=Enforcing`，上述 8 个组件卸载成功，`Browser/相机` 入口正常；可选杀毒插件勾选后仅卸载 `com.hihonor.securitypluginbase`，`com.hihonor.securityserver` 进程保持运行且 `enabled=1`；恢复按钮全部装回（含 CHR 与杀毒插件）；`su -c id` 为 `uid=0`。卸载后复测相机 devices=23、Enforcing，相机/相册入口与系统服务正常；安全弹窗/开发者模式 Settings 命令已实测并恢复原值；软重启命令实测后内核临时 Root 保留、`su` 仍为 uid=0、camera devices=23、SELinux=Enforcing。

## 包名与许可

- 包名 `com.aap.temproot.magic9`，与官方版共存；签名与上一优化版一致，可覆盖升级。
- 保留 HonorTempRoot 上游 LICENSE、NOTICE、README 与致谢。
- TimerRoot 的 MIT LICENSE 见 `TIMERROOT-LICENSE`；`app/res/drawable/bg_landscape.jpg` 来自同一公开 TimerRoot 提交。
- 关于页主要参考 Magic9 项目，不列 TimerRoot 项目；更新检查地址仍保留上游 `LJ6776/HonorTempRoot`，上传到自己的仓库后可在 `MainActivity.java` 修改 `UPDATE_REPO` / `GITHUB_URL`。


## v1.41-magic9.7 逆向核对记录（REA / jadx / 实机）

- **BehaviorAuth（`com.hihonor.behaviorauth` v11.1.0.1）**：manifest 仅 1 个 exported 服务 `HwBehaviorAuthService`，无任何 `uses-permission`（包括无 INTERNET）；代码只读取调用方传入的 `OnceData`（触屏点/传感器），用 assets 内置 `BotModel.tap` / `BotModel.swipe` 的本地 libsvm 模型算机器人/自动脚本风险分，`getBotDetectResult()` 返回 0~100 分；不做用户认证、不参与指纹/人脸/密钥库。服务权限 `com.hihonor.permission.BEHAVIOR_AUTH_INTERNAL`（signatureOrSystem）在 `dumpsys package` 中仅授予 `com.hihonor.appmarket`（荣耀应用市场）。卸载只影响应用市场“风险检测/模拟触屏检测”这一可选能力，不影响系统登录/支付/指纹/人脸认证，默认勾选保留。
- **SecurityServer（`com.hihonor.securityserver` v12.1.0.1）**：base APK `sharedUserId=android.uid.system`、`persistent=true`，并拆分为 `HnUnifiedAuthService`、`HnLocalFaceIdAuth`、`HnUniKeystoreService`、`HnDeviceGroupAuth`、`HnTrustCircleManager`、`HnAntiTheftDetectionService`、`BioInfoSync` 等 split；提供人脸识别、统一认证、跨设备认证、防窥、生物信息同步、信任环、设备组认证、UniKeystore、防盗检测与 `SafetyCtrlService`（系统管家调用 `getSafetySignature`，用 HwKeystore 的 `alias_purchase_mode_ec_sign_verify` 做应用身份签名）。职责覆盖认证核心且不可禁用/卸载，影响过大，故 v1.41-magic9.7 起不提供卸载，保持启用。
- **SecurityPluginBase（`com.hihonor.securitypluginbase` v17.0.0.001）**：只有 `AntivirusService` / `AntivirusAbilityProvider`，依赖奇虎、Avlsec、AntiFraud 病毒引擎插件，属于系统管家“病毒查杀”插件，不承担用户/设备认证；只作为可选项，默认不勾选，勾选时仅卸载本包，不动 SecurityServer。
- **运营商三件套**：`com.hihonor.regservice`（Richinfo DM/MTSdk，`dmkey=A100008208`，采集应用使用时长、网络/WiFi/蓝牙/电池/位置等上报移动终端管理）；`com.hihonor.android.UEInfoCheck`（资源中文名“电信联通数据自注册”，向 `zzhc.vnet.cn` / `dm.wo.com.cn:18080/register` 上报 IMEI/ICCID/IMSI/基站/版本信息）；`com.hihonor.android.AutoRegSms`（中国电信 SIM 自动注册短信，开机/SIM 切换/VoLTE 注册后向 10659401 发送数据短信，携带 MEID/IMSI/版本信息）。均非用户认证组件，卸载只影响运营商自注册/终端管理；默认勾选，恢复即可恢复。
- **HiView 三件 + CHR**：HiView 负责日志/诊断采集与 UeInfo/Log/EventInfoFlow Provider；HiViewPush 仅推送通道；HiViewTunnel 负责用户体验计划日志上传及开关界面（`UserExperienceProvider`）；CHR（HnChrService）负责 MDLog/DataFoundation/通信体验报告/重连模型等。均非认证组件；默认勾选，其中 CHR 已实机验证卸载/恢复，卸载后相机、相册、电话、通知与系统服务正常。
- **DataPulse（`com.honor.datapulse`）**：逆向 manifest 仅为隐私中心“数据脉搏”界面（无 service/receiver 上传逻辑），非遥测上传组件，未加入默认清理。


## v1.41-magic9.8 更新（原版 KernelSU 最新版 + 相机复核 + 可折叠界面）

- **切换原版 KernelSU v3.3.2（32767，2026-12-12 最新版）**：移除旧版管理器选项及其内置 ksud/LKM 载荷，安装包由约 22 MB 降至约 17 MB；默认选择并优先选择原版 KernelSU；内置 `assets/ksud`（APK `libksud.so` 同哈希 `08f891d2…`）与 `assets/kernelsu.ko`（`88dfa463…`，对应 `lkm-aarch64-android16-6.12_kernelsu.ko`），PC USB 载荷同步替换。管理器 APK 见发布包 `manager/KernelSU_v3.3.2_32767-release.apk`。
- **原版 KernelSU 实机测试**：卸载旧版管理器并重启后，用原版 KernelSU 管理器 + v3.3.2 载荷跑通 99491 主链；`/proc/modules` 出现 `kernelsu`、`ksud 3.3.2 (uapi: 7)`、`su` 为 `uid=0 context=u:r:ksu:s0`、SELinux=Enforcing、记录为“越狱成功（KernelSU）”。
- **相机对照实验（重要）**：
  - 关闭“相机 / 相册修复”勾选，原版 KernelSU Root 后立即观察 `Number of camera devices: 23`；但启动相机后出现 `avc: denied { create } ... scontext=u:r:hal_camera_default:s0 tcontext=u:r:hal_camera_default:s0 tclass=socket permissive=0`，随后设备数降到 **0**，`com.hihonor.camera` 启动即 `onDestroy`、`Cameraserver` 提示 `cameraCharacteristics is null`。
  - 用 App 相同两条 `ksud sepolicy patch` 规则补齐并重启 provider/cameraserver 后，设备数恢复 23，相机 UI 正常前台，夜景/人像/拍照/录像等控件完整。
  - 结论：**相机异常不是旧版管理器独有，原版 KernelSU 最新版同样需要该修复**，因此“相机 / 相册修复”保持**默认勾选**（v8 起可手动取消并持久保存）。
- **界面精简（Magic9 四个页面）**：
  - 长说明文字自动收起为 2 行，尾部提供“展开 ▾ / 收起 ▴”，点击文字或按钮均可展开。
  - 漏洞链、运行通道、Root 管理器列表默认收起，仅显示当前摘要（如“当前：CVE-2026-99491 · 主链 · g142 已验证”“当前通道：Shizuku”“当前选择：KernelSU v3.3.2”），可手动展开选择。
  - 越狱后处理只默认显示 4 个关键勾选项（相机修复、荣耀遥测、运营商信息收集、行为认证），其余开发者模式/USB/无线调试/安全弹窗/杀毒插件/软重启收进“更多选项”，可展开。
  - 删除“修复相机 / 相册”“打开相机”“打开相册”三个按钮，只保留勾选项与“Root 验证与管理”“SELinux 状态与模式”“恢复已卸载模块”。
  - “开始提权”改为大号圆角绿色渐变按钮（高度约 104dp、白色粗体、点击/禁用状态），更醒目。
  - 关于页移除旧版管理器按钮，改为 KernelSU 官方（Root 管理器）；副标题改为“KernelSU 官方版”。
- **实机 UI review**：已用 `uiautomator dump` + 截图检查主页（收起/展开更多选项）、记录、终端、关于四页，标签/选项/折叠行为/按钮文字均正常；“开始提权”大按钮显示正常；无“打开相机/打开相册/修复相机/相册”残留按钮。
