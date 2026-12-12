# AuroraAOSP 环境加固 v2 与统一伪装中心（VoltageOS 对齐 + 防游戏封号架构）

日期：2026-12-12  
分支：`AuroraAOSP/aurora-patches` @ `feat/env-hide-v2-and-spoof-hub`

## 1. 目标与范围

1. **移除 CatShare**：从 `vendor/uwu/config/common.mk` 的 `PRODUCT_PACKAGES` 剔除，并在 `verify-out` 阶段做产物零残留校验。
2. **清除 `user` 构建的 `adb_root` 与 SELinux `adbroot`**：对齐 VoltageOS `ab2d382c`，将 `adb_root` 包与 `adbroot.te` / `adbd.te` / `file_contexts` / `system_server.te` 移入 `adbroot_debug/`，严格限制仅在 `eng` 构建生效。
3. **收紧自定义属性与清理残留**：
   - `ro.aurora.*`、`ro.uwu.*`、`ro.modversion` 从全局可读的 `build_prop` 收紧为 `system_internal_prop(aurora_version_prop)`，第三方 `untrusted_app` 不可读。
   - 删除 `vendor/uwu/sepolicy/private/seapp_contexts` 中的 `org.evolution.updater` 残留。
   - 对齐 VoltageOS `bea49260`，在 `vendor/uwu/build/envsetup.sh` 规范 `BUILD_USERNAME=android-build` 与 12 位小写 hex `BUILD_HOSTNAME`。
4. **VoltageOS 17 级 Bionic `custom_rom_hide` 升级（按进程 Zygote 位掩码 + 防王者荣耀封号）**：
   - 位置：`patches/uwu/env-hide-v2/aurora_env_hide.{h,cpp}`。
   - 默认位掩码为 `0`（100% 透传，零 Hook、零 memfd），白名单模式下未勾选的游戏（如 `com.tencent.tmgp.sgame`）与纯原生 AOSP 完全一致。
   - 6 项独立开关：`cmdline`、`selinux/vintf`、`rro/maps`、`faccessat ENOENT`、`props`、以及**默认关闭的 `mounts/statfs`（分区表/挂载隐藏）**。
5. **统一「环境隐藏与伪装」设置中心（融合 VoltageOS Spoof + Aurora 现有隐藏 + 代理式黑白名单）**：
   - 位置：`patches/uwu/env-hide-v2/AuroraEnvHideConfig.kt`、`AuroraSpoofHubActivity.kt`。
   - 原生 Compose 实现，直接融入 `uwuSettingsExt`，统一承接 Bionic 环境隐藏（白名单/黑名单 + 6 项微调）、Keybox/PIF、HideAppList 与 HideDeveloperStatus。

## 2. 本机应用与预演步骤

```bash
cd /data/AuroraAOSP
# 1. 拉取 feat/env-hide-v2-and-spoof-hub
git clone --depth=1 -b feat/env-hide-v2-and-spoof-hub \
  https://github.com/AuroraAOSP/aurora-patches.git /tmp/aurora-patches-env

# 2. 先 dry-run 预演检查（不改文件）
python3 /tmp/aurora-patches-env/scripts/apply-aurora-env-hardening.py check --source /data/AuroraAOSP/source

# 3. 正式应用 CatShare 删除 + adb_root/SELinux 隔离 + property_contexts 收紧 + envsetup 规范化
python3 /tmp/aurora-patches-env/scripts/apply-aurora-env-hardening.py apply --source /data/AuroraAOSP/source

# 4. 编译 sepolicy / adbd / uwuSettingsExt 并跑产物静态门禁
cd /data/AuroraAOSP/source && source build/envsetup.sh && lunch aurora_cerro-cp2a-user
build/soong/bin/mio --plain -j10 sepolicy adbd uwuSettingsExt
bash /tmp/aurora-patches-env/scripts/verify-aurora-env-v2.sh out
```

## 3. 待真机验收项

- `user` 包刷入后运行 `bash /tmp/aurora-patches-env/scripts/verify-aurora-env-v2.sh device` 确认 `adbroot`、`CatShare`、`build_prop` 均零残留。
- 白名单仅勾选支付宝（关闭 `mounts/statfs`），冷启验证支付宝实人/转账与王者荣耀正常对局无异常。
- 视实机开机 AVC 日志进一步收口 `aurora_ksu_grant` 的 `permissive_domains_on_user_builds` 豁免。
