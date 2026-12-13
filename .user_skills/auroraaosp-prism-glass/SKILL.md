---
name: auroraaosp-prism-glass
description: "Prism 主题引擎与液态玻璃/锁屏视觉：prism-engine 与 runtime 能力通道（system.lockscreen/icons/qs_header/udfps/haptics/glass，wallpaper 与 font 为 reserved）、.prism 主题包与 glass.json 参数、PrismLiquidGlass AGSL 光学、挂载矩阵、锁屏时钟（ClockStyle/Scene host）、热重载与降级。用于改玻璃光学、锁屏时钟/天气、主题包、表盘选择与 Studio 时。"
---

# Prism 引擎、液态玻璃与锁屏

## 先读

- `docs/features/20261203-prism-lockscreen-glass-depth.md`（当前实现与 §9.1 真机回填、§10 未验收项）。
- `docs/features/20261204-lockscreen-audit.md`（八处光学错误 + 挂载矩阵 + 缺失能力清单）。
- `docs/GOAL-20261203-lockscreen-glass.md`、`GOAL-lockscreen-glass.md`（目标与验收口径）。
- `docs/HANDOVER-20261203-prism-a17-lockscreen.md`（构建/调试/坑）。

## 结构

| 层 | 位置 | 备注 |
| --- | --- | --- |
| engine | `vendor/auroraos/prism-engine` | truth；`source/external/aurora-prism-engine` 由 `scripts/prepare-uwu-prism-engine.py` 生成，不改副本 |
| runtime | `prism-runtime`（`SystemContracts`/`PackIo`/`SystemCapabilities`） | schema 与校验、`RESERVED` 与 `reservedWarnings` |
| 消费端 | `frameworks/base`（`PrismIconRegistry` 在 `core/`、SystemUI、SettingsExt、Launcher） | 补丁集 `patches/uwu/prism-consumers` |
| Studio | `AuroraPrismStudio`（`org.prismengine.studio`） | 主题包校验、导出、应用/回退 |
| 主题包 | `vendor/auroraos/prism-studio/prism-studio/themes/{md3-expressive,win10-metro}` | `system/lockscreen.json`、`system/glass.json` |

## 能力通道

- 已消费：`system.icons`、`system.qs_header`、`system.udfps`、`system.haptics`、`system.lockscreen.v1`、`system.glass.v1`。
- reserved：`system.wallpaper.v1`、`system.font.v1` → 在能力集合里标 `RESERVED`，打包期给警告，不静默。
- 主题包声明了不消费的通道，必须产生警告而不是“看起来生效”。

## 液态玻璃（PrismLiquidGlass）

实现：`frameworks/base/packages/SystemUI/src/com/android/systemui/prism/PrismLiquidGlass.kt`，承载复用 `AuroraShadeGlass` 的 `SurfaceControl` backdrop + shader Binder，参数可注入。

参数（`system/glass.json`）：`enabled`、`refraction`、`blurRadius`、`edgeHighlight`、`tint`、`chromatic`、`cornerRadius`。改主题包即时生效靠 `THEME_CHANGED` 热重载。

光学八条（现状都是错的，修的时候按这个走）：

1. **挂载目标**：玻璃是容器级，不是文字级。别挂 `*Clock*` 文字（现实现 `findLockClockView()` 就是错在挑文字），挂时钟组容器 / 通知堆叠 / 媒体卡 / 底部快捷区。
2. **位移场**：用归一化 SDF `nd = clamp(-d/thickness, 0, 1)` 构造 `profile = pow(nd, p)`，沿法线连续增大；现在的 `rim = smoothstep` 让板内位移恒 0，只剩圆角模糊。
3. **模糊**：可分离高斯 9–13 tap（`sigma ≈ radius/2`），或背景层用原生 `setBackgroundBlurRadius` + shader 只做折射边光。8-tap 盒式在大半径会出方块和色带。
4. **色散**：三通道独立位移场 `bend*(1±k)`，中心零边缘最大；不是共用采样点缩放系数。
5. **边光**：Fresnel `pow(1 - dot(normal, viewDir), n)` + 内侧极窄高光带 + 外侧细描边（参考 penguin `GlassRim.kt` 双层）。
6. **形变**：按压弹簧（`dampingRatio 0.62 / stiffness 520`，回落 `0.38`）联动 `cornerRadius`/`tint alpha`/`refraction`；静止圆角矩形永远像贴纸。
7. **捕获通道**：glass layer 在捕获源之上、显式 `setPostProcess(SAMPLE_BEHIND)` 且 `setBackgroundBlurRadius(0)`；不要用 1px blur 去骗 opaque 判定。
8. **降级**：启动探测（`SurfaceControl.registerShader` + 一次 1×1 试渲染）并缓存结果；不支持直接 blur-only、不建 shader。去掉 `applyBlurOnly` 里的死参数。

参数要夹取合理区间：极值组合（`refraction=1.0 blur=30 edge=1.0 chromatic=0.5 tint=#5514FF8A corner=40`）会出绿色透镜，那是越界放大。

## 挂载矩阵

| 区域 | 目标 | 现状 |
| --- | --- | --- |
| QS 面板 | `quick_settings_panel`（回退 `qs_frame`；Scene 下取不到） | 已接，整窗透镜 AE 2.8% |
| 锁屏时钟组 | Scene `ComposeView` 里的时钟容器（**不是** `FlexClockTextView`） | 已接，603×328 板，默认 AE 0.27% |
| 通知卡 / Shelf | `expandableNotificationRow` / `notificationShelf` | 未接 |
| 底部快捷区 / 媒体卡 | `end_buttons` / media 容器 | 树内不存在，要先补控件 |

开关 `lock:false` 时要能干净移除、不留残留 layer。

## 锁屏时钟

- Penguin `ClockStyle` 在 `source/frameworks/base/packages/SystemUI/src/com/android/systemui/clocks/`，资源在 `res-keyguard-clock/`（95 个 layout + 字体 + `raw/keep.xml`）。
- A17 cerro 用 Scene 锁屏（`scene_container_root_composable`），legacy `KeyguardClockStyleSection` 不会被调用；宿主补丁是 `patches/uwu/penguin-clock/scene-clock-host.patch`（`ClockRegionElementProvider.kt` 里当 `lock_screen_custom_clock_style != 0` 时用 `AndroidView` 承载）。
- 双通道互斥：Scene 生效时禁用 legacy addViews，否则双时钟。
- 手选表盘优先：用户选择写独立偏好，主题包只在无手选时写入；当前 `style 43` 崩溃、`style 93`（Metro）在 Scene 锁屏下不被绘制（表盘库只在 AOD/legacy 可见）。
- 表盘预览必须先做离线 inflate 全量（Robolectric/host 测试跑 95 个 layout），**不要拿真机当第一道测试**。

## 素材来源

- 位移场/色散路线：Kyant0/AndroidLiquidGlass；结构与三层拆分：penguin；观感对照：LiquidTab。
- 项目已取消许可证限制，GPL / Apache 代码都可直接移植，不再做许可避让；实现类 KDoc 里注明出处即可。

## 验收

- 参数逐项扫描截图（六个参数各一组）；QS 与锁屏各留视觉证据。
- 切主题即时生效、失败降级不崩、`lock:false` 无残留。
- `dumpsys gfxinfo` 的 AE 不高于基线 +2%。
- 只做到编译/挂载就打“未验收”，别写可用。
