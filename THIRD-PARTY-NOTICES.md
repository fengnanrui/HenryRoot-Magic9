# 第三方声明 / Third-Party Notices

本项目基于公开研究与开源项目整理，感谢上游作者：

- **HonorTempRoot**（临时 Root 漏洞链与整体思路）  
  https://github.com/LJ6776/HonorTempRoot
- **TimerRoot**（界面风格参考）  
  MIT License · Copyright (c) 2026 kpgc10kai
- **KernelSU 官方版**（Root 管理器，v3.3.2 官方载荷）  
  https://github.com/tiann/KernelSU · GPL-3.0
- **KernelSU Next**（可选管理器）  
  https://github.com/KernelSU-Next/KernelSU-Next
- **Shizuku / Shizuku API**  
  https://github.com/RikkaApps/Shizuku
- **HOneClick**（v2.1-beta2，`g890797 / AAP-125` 99491 适配资产与脚本）  
  https://github.com/superboyyy/HOneClick · MIT License（Copyright (c) 2026 superboyyy；见 `licenses/HOneClick-LICENSE` 与 `licenses/HOneClick-THIRD-PARTY-NOTICES.md`）
- **CVE-2026-98260 公开适配**  
  https://github.com/woshigenm/CVE-2026-98260
- **CVE-2026-53361 研究**  
  https://github.com/Aoki-Shinshi/CVE-2026-53361
- Android Debug Bridge / Shizuku helper libraries and assets packaged in `libs/`.

`app/assets/cve98260/`、`app/assets/cve53361/` 与 `app/assets/cve125/` 内保留各自上游的 LICENSE / 声明；内置 KernelSU 载荷来自官方 KernelSU v3.3.2 release，遵循其原始许可证。若与上游许可证有冲突，以上游文件为准。

## HOneClick `AAP-125` 资产说明（v1.41-magic9.10）

- 来源：`superboyyy/HOneClick` v2.1-beta2（release `HOneClick-2.1-Beta-2.apk`），资产路径 `assets/exp/AAP-125`、`assets/ko_patch`、`src/kernelsu/assets/syms/AAP-125.txt`、`src/kernelsu/assets/lkm/AAP-125.ko`、`assets/ksu_grant`、`assets/ksu_grant.sh`、`assets/root_stage.sh`，已原样复制到 `app/assets/cve125/`（符号表重命名为 `ko_syms-125.txt`）。
- 许可证状态（据 HOneClick `THIRD_PARTY_NOTICES.md` / `ASSET_PROVENANCE.md`）：项目整体 MIT；`ko_patch.c` 为 GPL-2.0-only（Copyright (C) 2026 woshigenm）；`exp125` 为上游研究代码，尚未明确再分发许可；KernelSU LKM 声明 `license=GPL`，HOneClick 树内未包含完整对应模块源码；Honor 固件派生符号数据无开源许可声明。以上仅供学习交流，详见上游文件与 `licenses/HOneClick-*`。
- 运行时 `ksud` 使用本项目内置的原版 KernelSU 官方 v3.3.2（`app/assets/ksud`），不是 HOneClick 的 ksud。
