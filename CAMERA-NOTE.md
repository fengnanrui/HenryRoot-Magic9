# 相机异常：根因、修复与原版 KernelSU 对照

## 现象

临时 Root 后，部分情况下相机启动即退出或黑屏；`dumpsys media.camera` 显示：

```text
Number of camera devices: 0
```

logcat 可见：

```text
avc: denied { create } ... scontext=u:r:hal_camera_default:s0
    tcontext=u:r:hal_camera_default:s0 tclass=socket permissive=0
CameraUtil: cameraCharacteristics is null
```

## 根因

Root 后 SELinux 策略缺少 `hal_camera_default` 对自身 `socket` 的权限，导致相机 HAL 的 QMI 控制 socket 创建失败、sensor 探测超时并出现 `CamX::Actuator::AcquireResources()` 崩溃/异常。不是普通相机权限弹窗，也不是相机数据或硬件损坏。

## 原版 KernelSU 实测对照（v1.41-magic9.8，官方 v3.3.2 / 32767）

1. 取消勾选“相机 / 相册修复（推荐）”，使用原版 KernelSU v3.3.2 提权；Root 成功后最初 `Number of camera devices: 23`。
2. 启动相机后立即出现上述 `hal_camera_default` socket `avc: denied { create }`，随后 devices 变为 **0**，`com.hihonor.camera` 启动即 `onDestroy`。
3. 使用与 App 相同的两条 `ksud sepolicy patch` 规则补齐并重启 `cameraserver` / `vendor.qti.camera.provider-service_64` 后，设备数恢复 **23**，相机 App 前台显示完整拍照界面（夜景、人像、拍照、录像、ARRI 电影、专业等）。
4. **结论：相机问题不是旧管理器独有，原版 KernelSU 官方最新版同样需要修复，因此“相机 / 相册修复”默认勾选。**

## 修复实现

Root 成功后按 `auto_fix_camera` 勾选（默认 `true`，可取消并持久保存）执行 `fixCameraAfterRoot()`：

- 只给相机 HAL 补齐最小 SELinux 规则：`hal_camera_default` 自身 `socket { create getattr read write ioctl bind connect }` 与 `unix_stream_socket create`。
- 重启相机 provider 与 `cameraserver`，轮询 `dumpsys media.camera` 等待 camera devices > 0（实测 23）。
- 不关闭全局 SELinux（始终 Enforcing）、不清相机数据、不删除模块、不刷写分区。
- 修复日志写入 App“记录”页（如 `CAMERA_READY devices=23 SELinux=Enforcing`）。

## 当前界面

- “越狱后处理”卡片保留“相机 / 相册修复（推荐）”勾选项，**默认勾选、可手动取消**。
- 自 v1.41-magic9.8 起删除“修复相机 / 相册”“打开相机”“打开相册”三个按钮；勾选后 Root 成功时自动执行。
- 若特别想对照原始现象，可取消勾选后再提权；确认能接受设备数为 0 的风险，测试后重新勾选并提权/恢复。

## 验证记录

- v1.41-magic9.4：修复命令与相机界面实开验证；相机/相册正常。
- v1.41-magic9.7：默认组件卸载/恢复后相机 `devices=23`、SELinux=Enforcing。
- v1.41-magic9.8：原版 KernelSU v3.3.2 不修复 → 复现 denial 与 devices 0；修复后 → devices 23、相机 UI 正常（见 `CHANGELOG.md` 与 `PROVENANCE.md`）。
- v1.41-magic9.9：相机逻辑未变，仅名称/仓库/认证与文档标准化。
- v1.41-magic9.10：系统升级到 MagicOS 11.0.0.130 / 内核 g890797（Magic9 AAP-125）后，保持默认勾选“相机 / 相册修复”，提权成功后自动执行；实测 `dumpsys media.camera` 为 `Number of camera devices: 23`、SELinux=`Enforcing`，`root_history` 记录“相机已修复”。本次未重复做“取消勾选 → devices 0”的对照实验。
- v1.41-magic9.11：相机修复逻辑未变，内置 HOneClick 125 家族 16 个内核适配并支持外置内核适配包；2026-12-18 在 Magic9 / g890797 上使用外置适配包完成实机提权，默认相机修复后 `dumpsys media.camera` 为 `Number of camera devices: 23`、SELinux=`Enforcing`，`root_history` 记录“相机已修复”。详见 `CHANGELOG.md` / `PROVENANCE.md`。

## 注意

- 若补齐策略并等待后 devices 仍为 0，先保存“记录”页日志并完整重启；不要在未确认时清相机数据或反复运行漏洞链。
- v1.41-magic9.13：相机修复逻辑未变；升级 125 家族 LKM 到官方 KernelSU v3.3.2（UAPI 7）后，Magic9 / g890797 实机验证 `dumpsys media.camera` 为 `Number of camera devices: 23`、`SELinux=Enforcing`。
