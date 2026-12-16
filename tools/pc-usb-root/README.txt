电脑 USB ADB 直接提权工具（CVE-2026-99491 / g142）

这个工具在电脑上运行，只使用电脑的 USB ADB 连接。
不需要手机上的 Shizuku，也不需要先打开荣耀临时 root 工具 APP。

适用设备
- 荣耀 WIN（AAP-AN00）
- Android 17，内核 6.12.58-android16-6-g142ddad31e60-abogki576095858-4k
- 手机至少安装一个 KernelSU 系管理器；默认使用 KernelSU 官方
- 不适用于其他内核版本

电脑要求
- Windows 10/11，或 Linux / macOS
- 已安装 Android platform-tools（adb），并且 adb 在 PATH 中
- 手机开启 USB 调试，USB 连接电脑并在手机上允许调试

使用方法
1. 把整个文件夹复制到电脑（不要只复制脚本，payload 目录也需要）。
2. 手机连接电脑，确认电脑执行 `adb devices` 能看到设备。
3. 推荐先重启手机并等待至少 5 分钟，因为同一开机周期只能安全执行一次。
4. Windows：双击 usb_root.bat。
   Linux/macOS：在终端进入本目录，执行 `chmod +x usb_root.sh && ./usb_root.sh`。
5. 期间保持手机亮屏，不要触摸屏幕、不要切换应用。
6. 看到“临时 ROOT 成功”后，打开手机上的 KernelSU 管理器确认状态是“工作中”。

管理器选择
默认使用原版 KernelSU 官方版（kernelsu）。
如果想用其他已安装管理器，可以带参数运行：
  Windows:
    usb_root.bat -Manager ksunext
  Linux/macOS:
    ./usb_root.sh --manager ksunext

支持的管理器包名：
  kernelsu : me.weishu.kernelsu
  ksunext  : com.rifsxd.ksunext

脚本会做什么
- 检查设备、内核版本、当前是否已经 root、PARKED/exp.bootid 标记、开机时间
- 如果开机不足 5 分钟，会自动等待
- 把 payload 推到手机 /data/local/tmp/cve99491
- 非 KernelSU 管理器会从已安装 APK 中提取 ksud/LKM
- 运行 99491 提权
- 最后检查 su -c id 是否为 uid=0

常见问题
- 提示 PARKED 或 exp.bootid：当前开机已经失败/运行过一次，必须完整重启手机并等待 5 分钟后再试。
- 已经显示临时 root 成功：不要在同一开机周期再运行。
- 提示找不到 adb：先安装 platform-tools，或把 adb 所在目录加入 PATH。
- 提示管理器未安装：先在手机上安装对应管理器，或者使用默认 kernelsu。
- 如果手机弹出 KernelSU 授权提示，请点允许。
- 本次 root 仅在当前开机有效，重启后失效。

注意
- 这是内核提权工具，请只在自己的设备上使用，风险自负。
- 不要把本文件夹公开上传到公共网盘。
- payload 中只有 g142 的已验证完整载荷；其他内核需要新的 profile/符号表。
