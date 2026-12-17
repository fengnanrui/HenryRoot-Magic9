# 构建来源与验证记录

## 当前发布信息

| 项目 | 值 |
|---|---|
| App 名称 | HenryRoot |
| 项目 / 仓库 | HenryRoot-Magic9 · `fengnanrui/HenryRoot-Magic9` |
| 版本名 | `1.41-magic9.13` |
| versionCode | `55` |
| 应用包名 | `com.aap.temproot.magic9`（固定，与官方 `com.aap.temproot` 共存） |
| APK 文件 | `release/HenryRoot-Magic9-v1.41-magic9.13.apk` |
| APK SHA-256 | `d62ae2eaf4cefa2d4b99a92afb7d1f313c054bcf9bec4cb2a44c35914949b26f`（29170534 字节） |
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
  - `app/assets/cve125/ko_syms-125.txt`（v1.41-magic9.13 重生成，完整 242 符号；原 `src/kernelsu/assets/syms/AAP-125.txt` 225 符号已逐项核对一致）：`6957682b3393f316c9f244dbd3d0c9996c753ed00b5f6d35c81bd0ebc60bdfe4`（8440 字节；不要与 HOneClick 通用 `assets/ko_syms-125.txt` 的 `57ffa303…` 混淆）
  - `app/assets/cve125/ksu-template-125.ko`（KernelSU 官方 v3.3.2 `lkm-aarch64-android16-6.12_kernelsu.ko` 改写 vermagic 为 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`，GPL-2.0）：`67a84a4556194f695ab39b22d7fd6973f37bd78dd4c125dffb83bfd466368903`（472659 字节）
  - `assets/ksu_grant`：`ddb5fa4ab100f49e24248423983a7875b34ffa0d3efc649a76ee5e38271e0d4f`（418248 字节）；`assets/ksu_grant.sh`：`20eb77f225b91c344c1d8d7e99f029f570fe649b1c74bc59f9c0f31b91858271`；`assets/root_stage.sh`：`15f6840970a97ceb9d0876dc8061a3934a6585001f3853a8366b9481f0a1b20d`
  - **MLM-125（g52d15df，v1.41-magic9.11）**：`assets/exp/MLM-125` → `app/assets/cve125-mlm/exp125`：`2604166f166e3db6f4aa3eab1295475aa42cb9a0911d186e984bbbcd24a44ad1`（442248 字节）；v1.41-magic9.13 更新 `app/assets/cve125-mlm/ko_syms-125.txt`：`94b8c382440008d601522d669de17e109da5266307be22a85153d901db6645f0`（8440 字节，完整 242 符号）；`app/assets/cve125-mlm/ksu-template-125.ko`：`36605ec4725f8ba4b14a553b0b5d76e8063e1aa46acbb8fd6b51b8293f85abc6`（472659 字节，KernelSU v3.3.2 6.12 KMI 改写 vermagic 为 `6.12.81-android16-6-g52d15df5db87-abogki576042287-4k`）。其余 4 个文件与 AAP-125 同哈希。
  - **v1.41-magic9.11 其余 14 个内置 125 家族适配（全部来自 HOneClick 2.1-beta2）**：
  - 公共文件（所有目录同哈希）：`ko_patch` `2d39eec056f5893c794fb7fe96cb4dc237418d961e2d83ee5f54b456aa99b36e`（420520 字节）、`ksu_grant` `ddb5fa4ab100f49e24248423983a7875b34ffa0d3efc649a76ee5e38271e0d4f`（418248 字节）、`ksu_grant.sh` `20eb77f225b91c344c1d8d7e99f029f570fe649b1c74bc59f9c0f31b91858271`（122 字节）、`root_stage.sh` `15f6840970a97ceb9d0876dc8061a3934a6585001f3853a8366b9481f0a1b20d`（476 字节）。
  - 各目录逐文件 SHA-256（v1.41-magic9.13 当前值；`exp125` 仍来自 `assets/exp/<TAG>`，`ksu-template-125.ko` 来自 KernelSU 官方 v3.3.2 按 KMI LKM 并改写目标 vermagic，`ko_syms-125.txt` 为完整符号表 242/243/246 行；WKL 例外见下）：

| HOneClick tag | 目标内核 release | 资产目录 | `exp125` SHA-256 | `ko_syms-125.txt` SHA-256 | `ksu-template-125.ko` SHA-256 |
|---|---|---|---|---|---|
| `AAP-125` | `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k` | `cve125` | `d285482a5a971bc8810a85b21faed2ae8cf9451ece22932c58210740aae59087` | `6957682b3393f316c9f244dbd3d0c9996c753ed00b5f6d35c81bd0ebc60bdfe4` | `67a84a4556194f695ab39b22d7fd6973f37bd78dd4c125dffb83bfd466368903` |
| `MLM-125` | `6.12.81-android16-6-g52d15df5db87-abogki576042287-4k` | `cve125-mlm` | `2604166f166e3db6f4aa3eab1295475aa42cb9a0911d186e984bbbcd24a44ad1` | `94b8c382440008d601522d669de17e109da5266307be22a85153d901db6645f0` | `36605ec4725f8ba4b14a553b0b5d76e8063e1aa46acbb8fd6b51b8293f85abc6` |
| `AAK-125` | `6.6.139-android15-8-g160d27909d27-abogki586174352-4k` | `cve125-aak` | `cf10cc36a0ac02948afebcf7a0aea1a81f12940b65788820059e7eb2ffe69104` | `9a9b569364abe3c7e217117a98e91e1f98a7a69398dfac38d2880f668fd726ef` | `ccb4d893f4550572729c3158632c26228be19e9641fd398906063ec68101a4ea` |
| `BRM-125` | `6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k` | `cve125-brm` | `ee768f2562b3fc460415b8b63f1d5306d15932f1c4272913bc6cb5a4050b80c4` | `d6942e592ac654e31a2f743583d0e6b9df06a3f40b92fbe48ffe61dd0f62d49c` | `1c838e2261e52f40a17c50efd62b0610cc537734f79a353c93e9531e579dc310` |
| `BRS-125` | `6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k` | `cve125-brs` | `82db58cc556de97a7219df6aa2a4b628ddf68f73b30f10e7a44ca3707c36255a` | `313e435b1435ae3303b3dd2222bed126aa8d4dfefcf2265d30ac7f9e8830dbe1` | `3737e865b16a8ec05369e921847724ccd811ba68c3c4136f02f9c8d2f1df0383` |
| `BVL-125` | `6.1.157-android14-11-geea2a15bc40e` | `cve125-bvl` | `6109bb699bab1c3e5f0061796c55135f940c2f45d69d29acad0e3e88f13add99` | `1c6ccfa6f40f7d120adeffb2883d683437d9283f058155669be0a019e2e9fbf5` | `979aea03a5a072ff9c1d9403bd79e9029618e711aee67ce85859dfd3ba7d401a` |
| `CGA-125` | `6.1.157-android14-11-g2089e0a5e930` | `cve125-cga` | `a37258792929f501833ec855eed24913192f79082b3cd10d2805585dbf7cf57f` | `ae78d969e2220c416ea57759624462add5a42f40fb5cc277018fe4a4576edef7` | `9611439777b834ccbac3a2cb42e95476525396990c308045581fb7bafc51df53` |
| `CGL-125` | `6.1.157-android14-11-g17aaa32c57d4` | `cve125-cgl` | `75dd2ee35a312c8ff5afe361eaa3621444c9d8c6d053a30b9346f78842a7bb63` | `ae78d969e2220c416ea57759624462add5a42f40fb5cc277018fe4a4576edef7` | `8c37b64a3ab945c83d226f9d27112b765c70aacb593d7e071003bdbac42ea1b3` |
| `DNP-125` | `6.1.157-android14-11-ge27fb19dd3b8` | `cve125-dnp` | `5727523f651ad725baf3b17f7d5b3b954c20ba9e2d13419d048c994b426a8756` | `22c9ebb9ab745d4760a40232af3fa2d1cc7a136f4e47327da613633fd7933666` | `86b6a5f7e34996df6727a490286abdb4ad9ce971ca3da19cd807e745c305fd57` |
| `ELI-125` | `5.15.194-android13-8-00038-g853eb7b6b965-ab15936612` | `cve125-eli` | `016b880b4296684c341085adbced62cd6196e718e1c235e44fb3a42009443399` | `d7a8ad55e0189c4c29649180d37262decb474f6c8457d0b11c56ecd76fe41eb6` | `055d975fec34f8fca8426ec6c7fc0c10fc90c5e2c39d80680bf9d65ec539dddf` |
| `FCP-125` | `6.1.157-android14-11-g0587e0ec075e` | `cve125-fcp` | `ac17b1d6125c521b84bcab36d01596133d01a7b809ac2310ebad96c4d3f05f04` | `1c6ccfa6f40f7d120adeffb2883d683437d9283f058155669be0a019e2e9fbf5` | `e6b37548710809695b06a284f3b2ca84926a7844ceca4ddf33288d55f89c775d` |
| `PGS-125` | `5.15.194-android13-8-gd1cdcc28f0f7` | `cve125-pgs` | `a503719cb6752f567d590cfcab9969bd9195617af2c181b6a3ad5187526c44e1` | `5cc3b151ed19a4cb3e30051ec945cd77332e51a8c27a454dd2ff90788e1d71f4` | `0b0a94bd08b2de81d472fb2fc1b85c35c4059e6eadd604c587e17efe16169f7b` |
| `ROD2-125` | `6.1.157-android14-11-gce4c681b9fb2` | `cve125-rod2` | `47d72c19ddb77751ff745f5b388f2af5d6a5a146700288bb9471e171021cea34` | `77beca4746fa7c91f78070f31c44dda4287da08a36d50148fe68ae0ade6c901e` | `b142869e37312b320ed2aa309ddf8954aebb2d60ba4c5fadadfe687cdcb801d2` |
| `ROL-125` | `6.1.157-android14-11-gff6ee03ef986` | `cve125-rol` | `c52dbb4e08b1bd2183a7d987def667625352e8434d769d992a04bd9e43301ee9` | `4c44efedb73e5721a5bf5391689cac569538fd3aa01db335e8c7af9414789b52` | `c79ae21c706fc4c859e42f01922656aa031205516a6a8d66c6851fa31f504c92` |
| `VKJ-125` | `6.6.118-android15-8-gc901ea41aa32-ab15981388-4k` | `cve125-vkj` | `8d6ce1c57c5deb445ff1ce2df17886ff893dd110cabe68511e66709381aad9d3` | `20f87ec181310a3da8bb4fbee80139f9d3968296d3b7e2c406414a04b4cf0681` | `8fdcc89d83fe343b089dd3380bbfea045f0bc049b41b1205520c94bfc2eba823` |
| `WKL-125/117` | `6.18.21-android17-5-gfee2325de189-abogki572422516-4k` | `cve117-wkl` | `013031d5c796e47d70b904981d6ccdf26874211a1c14589eea5b9ea41ffbf8b2` | `9b709db47b7d0764f159b767b580a15af7538a8ddb45073579315862728e78b5` | `65f97719c104c37df5303e8be3d00b4f20e0026e12be7b1bcbf4a383581c1ba2` |

  - `WKL-125/117` 按 HOneClick `RUNTIME_ASSETS.md` / `docs/99491-125/README.md` 复用 117 资产：`assets/exp117`、`src/kernelsu/assets/ko_syms-117.txt`、`src/kernelsu/assets/ksu-template-117.ko`（均复制到 `app/assets/cve117-wkl/` 并改名为统一文件名）。
  - 每个内置适配目录同时复制 `LICENSE` 与 `THIRD-PARTY-NOTICES.md`；HOneClick 的 `ko_patch.c` 为 GPL-2.0-only；`exp125` 属上游研究代码，HOneClick 对其再分发许可未单独明确（个人研究用途）；Honor 固件派生符号数据无开源许可声明。许可证与声明副本见 `licenses/HOneClick-LICENSE`、`licenses/HOneClick-THIRD-PARTY-NOTICES.md` 及各 `app/assets/cve125*/`、`app/assets/cve117-wkl/` 目录。
- 漏洞链与公开研究：CVE-2026-99491（主链）、CVE-2026-98260（备用）、CVE-2026-53361（备用）；公开适配参考 HOneClick、woshigenm/CVE-2026-98260、Aoki-Shinshi/CVE-2026-53361（许可见各自资产目录）。
- 运行通道：[Shizuku](https://github.com/RikkaApps/Shizuku) / Shizuku-Next、无线调试、USB ADB。

## v1.41-magic9.13 (55) 修复 KernelSU 管理器提示“需要更新内核”

- **根因**：`v1.41-magic9.12` 及之前，g142 使用官方 KernelSU v3.3.2 LKM（UAPI 7），但 16 个 125 家族内置适配仍沿用 HOneClick 2.1-beta2 的 **v3.3.1 LKM（version 32680 / UAPI 5）**；管理器为 v3.3.2（32767-7），其 `requiresNewKernel = managerUAPIVersion > kernelUAPIVersion` 判定成立，于是工作正常却提示“需要更新内核”。
- **修复**：16 个内置适配（`cve125` / `cve125-*` / `cve117-wkl`）的 `ksu-template-125.ko` 全部替换为 KernelSU 官方 v3.3.2 按 KMI 构建的 LKM（5.15 / 6.1 / 6.6 / 6.12 / 6.18 五个官方 release 资产），只改写 `.modinfo` vermagic 为目标内核 release；`ko_syms-125.txt` 同步补齐为新 LKM 的全部 undefined 符号（5.15 为 246、6.1 为 243、6.6/6.12/6.18 为 242 行），避免仅保留旧 225 符号表时新 LKM 有 19 个未解析符号导致 `finit_module` 失败（已在 g890797 对比验证：旧 225 符号表失败，完整 242 符号表 `PATCHED=242 MISSING=0` 加载成功）。
- **符号表来源与校验**：AAP-125 来自实机 `/proc/kallsyms`（还原 link 地址）；BRM-125 来自 HOneClick `assets/syms-brm125.txt`；WKL 来自 `assets/syms-117.txt`；其余 13 个（MLM/AAK/BRS/BVL/CGA/CGL/DNP/ELI/FCP/PGS/ROD2/ROL/VKJ）从荣耀 OTA 全量包远程提取 `boot` 分区、`boot.img` kernel，经 `vmlinux-to-elf` 恢复 kallsyms；与原 HOneClick `syms/<TAG>.txt` 的 225/226/229 个符号逐项对照，除 PGS 既定 `__ubsan_handle_cfi_check_fail_abort -> __ubsan_handle_cfi_check_fail` fallback 外 0 不一致，新符号 0 缺失。
- **外置包与工具**：`tools/make-125-pack.sh` 对已知 16 个 tag 直接复用更新后的 `app/assets/...` v3.3.2 LKM + 完整符号表；未知 tag 可用 `KSU332_LKM` / `KSU332_SYMS` 指定，否则提示仍会用旧 v3.3.1。设备上已有的旧外置包需用新脚本重生成，或删除外置目录改用内置载荷。
- **版本/构建**：`1.41-magic9.13 (55)`；APK 29,170,534 字节，SHA-256 `d62ae2eaf4cefa2d4b99a92afb7d1f313c054bcf9bec4cb2a44c35914949b26f`；v3 签名通过；`aapt2` 确认 versionCode 55 / versionName 1.41-magic9.13。
- **实机验证（2026-12-18，Magic9 / g890797，外置适配包同步更新为 v3.3.2 LKM + 242 符号）**：
  - 覆盖安装 `.13` 后重启，开机 381 秒在 Shizuku 通道点击「开始提权」成功：`/proc/modules` 出现 `kernelsu 253952 0 - Live`，`su -c id` 为 `uid=0(root) gid=0(root) groups=0(root) context=u:r:ksu:s0`；后处理完成后 `getenforce=Enforcing`、`dumpsys media.camera` 为 `Number of camera devices: 23`；`root_history` 追加 `[12-18 02:44:55] 越狱成功（KernelSU）` 与 `[12-18 02:45:14] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；…`。
  - 强制停止并重开 KernelSU 管理器（`me.weishu.kernelsu`）：首页显示 `LKM`、`工作中 [越狱模式]`、`版本：32767-7`，管理器版本 `v3.3.2 (32767-7)`，**“需要更新内核”提示消失**；`/data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`。
  - 对比实验：同一 v3.3.2 LKM 仅配旧 225 符号表时 `finit_module` 失败（19 个新增 undefined 符号未解析）；换完整 242 符号表后加载成功。16 个内置适配均已写入对应完整符号表（5.15 246 / 6.1 243 / 6.6·6.12·6.18 242 行，PGS 使用既定 ubsan fallback）。

## v1.41-magic9.12 (54) 放开 5 分钟与同开机失败重试限制

- **代码改动**：
  - `MainActivity.run()`：`up < MIN_UPTIME_SEC (300)` 不再调用 `waitForUptime()` / 弹倒计时，只追加 `[!] 开机时间不足 5 分钟（仅提示，不等待、不拦截，直接继续…）` 并继续 99491/备用链流程。
  - `PARKED` 命中与 `exp.bootid` 命中从“弹需要重启对话框 + return”改为仅追加 `[!] ... 仅提示，继续尝试` 后继续；`KernelSU 已加载但 su 不可用` 改为提示日志。
  - `showFailureDialog()` 改为提示可直接再次点击「开始提权」重试（多次失败再建议重启）；Shizuku 提示、USB 帮助文案同步更新。
  - `app/assets/cve98260/run.sh`：同开机 `PARKED` 只提示、清理标记后继续；`tools/pc-usb-root/` 与 `app/assets/pc-usb-root/` 的 `usb_root.sh` / `usb_root.ps1` 同步把 5 分钟等待、PARKED、exp.bootid 与 su 不可用改为提示不退出。
- **版本/构建**：`1.41-magic9.12 (54)`；APK 28,781,414 字节，SHA-256 `53b0fe5f9652046ce905177066efa2b1f7da851488c460154177795f0a0edcdd`；v3 签名通过；`aapt2` 确认 versionCode 54 / versionName 1.41-magic9.12。
- **实机验证（2026-12-18，Magic9 / g890797 / 外置适配包，版本 `1.41-magic9.12`）**：
  - 覆盖安装后重启，开机约 36 秒启动 App 显示 `1.41-magic9.12`、状态“内核已匹配 外置适配包（g890797cbdad4）”；约 51 秒点击「开始提权」立即进入执行（未弹 5 分钟倒计时/等待），随后上游漏洞链触发重启（新 boot_id、uptime 36 秒，无过夜 root）。
  - 新开机 60 秒启动 Shizuku；待 uptime 314 秒后把当前 boot_id 写入 `/data/local/tmp/cve99491/exp.bootid` 与 `/data/local/tmp/cve99491/PARKED` 模拟“本次开机已尝试 + PARKED”标记；再次点「开始提权」未被拦截，约 20 秒后（uptime 380 秒）`/proc/modules` 有 `kernelsu ... Live`、`su -c id` 为 `uid=0(root) gid=0(root) groups=0(root) context=u:r:ksu:s0`。
  - 随后 USB ADB 掉线，未及读取 `getenforce` / camera devices 与 `root_history`（相机修复逻辑本版未改；如设备重连另行补充）。

## v1.41-magic9.11 (53) 多内核扩展、外置适配包与放开按钮门槛

- **代码改动**：
  - `Assets.java`：新增 `EMBEDDED_125`（16 个内核 release → 资产目录 / tag）与 `embedded125Tag()` / `embedded125Prefix()` / `isEmbedded125()`；`extract125(ctx, release)` 优先外置包，其次按 release 选择 16 个内置适配之一，最后回退 AAP-125；保留 `externalPackDir()`、`has125Pack()`、`copyFile()`；外置目录为 `getExternalFilesDir(null)/kernels/<release>/`，要求 7 个必选文件非空，可选 `ksud`，目录名拒绝 `/` 与 `..`。
  - `MainActivity.java`：`is125Kernel()` 支持全部 16 个内置适配 + 外置包；`kernelAdapterLabel()` / `kernelAdapterShort()` 外置包优先于同名内置 release，其余显示 `g<hash> / <TAG>`；`KERNELS` 扩至 26 个内核、`MODEL_VERSIONS` 扩至 50 条机型/内核映射（HOneClick 36 个 11.0.0.125 构建的代表性型号，含多个前缀/共用机型）；`supportsKernel(99491)` 自动接受所有内置适配与外置包；`configureMagic9Defaults()` 对 Magic9 匹配任意已适配当前内核；启动时扫描外置包并写日志。
  - **放开按钮门槛**：`run()` 开始时若所选目标与当前内核不一致，只要 `preferredChainForKernel(currentKernel())` 非空，就自动把 `targetKernelRelease` / `targetKernelShort` 对齐当前内核、保存并继续提权；仅当前内核无载荷时阻断。漏洞链摘要、关于/支持机型/数据库对话框文案同步为“125 家族 16 内核”。
  - 新增 `tools/make-125-pack.sh`，从 HOneClick 目录按 tag 生成外置包并校验文件、计算 SHA-256、打印推送命令。
- **资产来源**：全部来自 [HOneClick](https://github.com/superboyyy/HOneClick) v2.1-beta2；16 个内置适配文件的来源路径与 SHA-256 见上方“上游来源”表。每个适配目录包含 `exp125`、`ko_patch`、`ko_syms-125.txt`、`ksu-template-125.ko`、`ksu_grant`、`ksu_grant.sh`、`root_stage.sh`、`LICENSE`、`THIRD-PARTY-NOTICES.md`。
- **覆盖内核**：`5.15.194`（ELI/PGS）、`6.1.157`（BVL/CGA/CGL/DNP/FCP/ROD2/ROL）、`6.6.118`（VKJ）、`6.6.139`（AAK/BRS）、`6.12.81`（AAP/MLM）、`6.18.21`（BRM/WKL-117）；上游备注：PGS/PGT/PGT20 cred trace 可能不可用、ROL cred_link 为实验性、WKL 复用 117 资产。除 `g142` 与 `g890797 / AAP-125` 外，其余均为上游实验状态，未在本机逐内核实机验证。
- **版本/构建**：`1.41-magic9.11 (53)`；APK 28,781,414 字节，SHA-256 `5c4bb4b78bb94d6da5c2adc52a4a3c6f098db4a1c9d73173498b57d6a7ec7a05`；v3 签名通过；`aapt2` 确认 versionCode 53 / versionName 1.41-magic9.11；APK 内共 16 个 `cve125*` / `cve117-wkl` 资产目录。
- **外置包生成测试**：`tools/make-125-pack.sh` 对 `AAP-125` 与 `MLM-125` 均成功生成 7+ 文件包并输出预期 SHA-256；LKM vermagic 检查对 MLM 找到 `6.12.81-android16-6-g52d15df5db87-abogki576042287-4k`。
- **实机验证（外置适配包路径，2026-12-18，Magic9 MLY-AN00 / MagicOS 11.0.0.130 / g890797）**：
  - 将 AAP-125 的 7 个文件推到 `/sdcard/Android/data/com.aap.temproot.magic9/files/kernels/6.12.81-android16-6-g890797cbdad4-abogki586174351-4k/` 后启动 App，界面显示 `内核已匹配 外置适配包（g890797cbdad4）`；日志出现 `[*] 检测到外置内核适配包: 外置适配包 / g890797cbdad4`。
  - 开机 528 秒（约 8 分 48 秒）点击“开始提权”，日志显示 `[*] 使用 外置适配包 / g890797cbdad4 适配载荷（Magic9）`、`[*] 125 资源已解出`、`[*] 部署 125 工作目录`、`[*] 执行 CVE-2026-99491（外置适配包 / g890797cbdad4 / Magic9）…`。
  - Root 后检查：`/proc/modules` 出现 `kernelsu ... Live`；`su -c id` 为 `uid=0(root) gid=0(root) groups=0(root) context=u:r:ksu:s0`；`getenforce=Enforcing`；`su -c /data/adb/ksud -V` 为 `ksud 3.3.2 (uapi: 7)`；`dumpsys media.camera` 为 `Number of camera devices: 23`。
  - `temp_root.xml`：`target_kernel_short=g890797`、`target_kernel_release=6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`、`chain=cve99491`、`manager=me.weishu.kernelsu`；`root_history` 记录 `[12-18 00:12:35] 越狱成功（KernelSU）`、`[12-18 00:12:56] 越狱后处理：相机已修复；荣耀遥测已处理；运营商信息收集已处理；行为认证 / 反作弊已处理；`。
  - 最终 APK 已覆盖安装并启动确认：界面显示版本 `1.41-magic9.11` 与“主链 · g142/g890797 已验证 · 125 家族 16 内核”；已有 Root 状态保持（`uid=0`、`Enforcing`、camera devices=23）。其余 15 个内置内核未在本机逐一切换实机验证。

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
- v1.41-magic9.11 的 16 个内置 125 家族适配中，仅 g890797 / AAP-125 在本机实机验证；其余 15 个内置适配（含 MLM-125）为 HOneClick 上游适配/实验状态，未在对应内核真机验证。g890797 的外置适配包路径已于 2026-12-18 实机验证成功（见上）。
- v1.41-magic9.12 放开 5 分钟等待与同开机重试拦截，均为提示不阻断；详见下方 .12 段。
