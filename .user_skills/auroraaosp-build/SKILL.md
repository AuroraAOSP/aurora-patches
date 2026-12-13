---
name: auroraaosp-build
description: "构建 AuroraAOSP（aurora_cerro-cp2a-userdebug / Android 17，uwuAOSP 17.0 上游基线）：envsetup+lunch、uni 模块与 otapackage、后台 systemd 服务与日志跟踪、并发与内存限制、siso_lock 残留、Soong 重新生成、APK/dex/资源产物核对。用于编 SystemUI/services/framework/Settings/uwuSettingsExt、OTA 全量、编译报错与卡住时。"
---

# AuroraAOSP 构建

## 先读

- `AGENTS.md`：「编译在 Codex 外的独立后台进程中运行，按主机资源限制内存与并发；通过日志和退出状态跟踪，不在工具会话内持有长编译进程」。
- `README.md`「新版移植与构建」。
- 待验证功能对应的 `docs/features/*.md`（它会写清该编哪个模块、产物在哪）。

## 环境

- 构建树：Linux 宿主机，通常是 `/data/AuroraAOSP/source`。Windows 上的 `C:\AuroraAOSP` 是仓库/文档副本，**不能编译**。
- 产品：`aurora_cerro-cp2a-userdebug`（输出 `aurora_cerro-ota.zip`，上游兼容 `uwu_cerro`）。
- 入口：`scripts/build-cerro.sh`、`scripts/start-uwu-build.py`；设备树未接时先 `bash scripts/prepare-uwu-cerro-manifest.sh`，再在 `source/` 里 `repo sync` 并接入 `aurora_cerro.mk` 产品定义。

```bash
cd /data/AuroraAOSP/source
source build/envsetup.sh
lunch aurora_cerro-cp2a-userdebug
./build/soong/bin/uni -j10 SystemUI        # 模块
./build/soong/bin/uni -j12 otapackage      # 官方 OTA 路径
```

## 后台编译（默认做法）

- 用用户级 systemd 服务跑，例如 `systemctl --user start aurora-build`；执行完查 `systemctl --user status` 与日志文件（`/tmp/uni-*.log`、`out/verbose.log.gz`）。
- 提交前确认服务退出码为 0；日志里 Warn 级以上的错误要逐条看，不要只看“BUILD SUCCESSFUL”字样。
- 不在工具会话里前台挂 25–40 分钟的 `uni`；需要跟进就轮询日志与服务状态。

## 资源与并发

- 单模块 `-j8`～`-j10`，全量 OTA `-j12` 视内存下调。**绝不并发跑两个 `uni`**。
- Soong graph 重新生成可能很久，属正常等待，不要中途 kill。
- `out/soong/.siso_lock` 里出现 `pid=1` 时，只有确认没有任何 `uni / soong_ui / siso / runa` 进程后才可以删；不确定就先查进程再动。
- 设备发烫时不要跑全量 host 构建；先让设备冷却。

## 产物核对（编译过 ≠ 可用）

- SystemUI：`out/target/product/cerro/system_ext/priv-app/SystemUI/SystemUI.apk`
  - `unzip -l` 查 layout/字体是否存在（受 `shrink_resources` 影响）。
  - dex 里查类：`PrismLiquidGlass`、`PrismGlassSupport`、`PrismUdfpsOverlay`、`PrismUdfpsIconView`、`PrismClockPickerActivity`、`PrismClockThemeStartable`、`ClockStyle`、`WeatherViews`。
- services / framework：`services.jar` 内查 `isTrustedPrismWriter`；`framework` 整包编（`PrismIconRegistry` 在 `core/`）。
- uwuSettingsExt：`out/target/product/cerro/system_ext/priv-app/uwuSettingsExt/uwuSettingsExt.apk`，dex 查 `DepthWallpaperActivity`、`WallpaperSubjectExtractorService`、`PortraitSegmenter`、`LockscreenWeatherSettingsActivity`；`assets/` 四个 `.tflite`；Manifest 三个新组件。
- 中断的构建（例如被叫停的 `uni`）留下的 out 产物**不能**当成“已修复版本”。

## 常见失败

- 新增资源缺失 → 先查 `raw/keep.xml` 与 Android.bp 的 `-0`/shrink 配置。
- `ClassNotFoundException: com.android.systemui.weather.*` → 资源和类没一起搬，按 `docs/features/20261203-prism-lockscreen-glass-depth.md` 补。
- 依赖 tflite 编译失败 → 查 `external/tensorflow`、`external/tflite-support` 与 Android.bp 依赖名。
- privapp 权限失败不在编译期暴露，刷机后才炸 `system_server`；改权限时同步白名单。

## 交付口径

- 写清：编了哪些目标、退出码、日志路径、产物路径与大小、dex/资源核对结果。
- 只做了“编译通过”就写“编译通过（真机未验收）”，不要写成可用。
