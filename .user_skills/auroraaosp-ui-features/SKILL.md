---
name: auroraaosp-ui-features
description: "AuroraAOSP 的界面与交互功能移植：Launcher 动效（ColorOS 开合/打断弹簧、预测式返回、Avium 大文件夹、边缘索引、Lunaris 弹窗）、QS 样式族（Evo 竖滑条、EvolutionX dual shade、InfinityX 预设、squish）、SystemUI 小功能（显秒、网络箭头、UDFPS、NFC 音效）、Settings 个性化、AOD 与防烧屏、应用套件与开机动画。用于接新动效、样式、开关或图标通道时。"
---

# Launcher / SystemUI / Settings 功能移植

## 先读

- `docs/features/README.md`：功能索引表，每行带状态与开关，先看目标功能有没有文档。
- `docs/infinityx-lunaris-auroraos-layers.md`：分层说明，接 QS/Lunaris 前必读。
- `docs/aurora-patch-toggles.md`：开关真源。
- `AGENTS.md`：改动聚焦、能关闭恢复默认、不破坏基础操作与无障碍。

## 通行做法

1. 找到目标功能的开关名与 apply 入口（表里“开关”列）。
2. 只改消费端，不改上游协议；跨层（framework/Settings/SystemUI）用同一能力名。
3. 每个功能都要求：开关默认值明确、可关闭恢复默认、失败降级不崩。
4. 补 `docs/features/<id>-<slug>.md` 并在 README 表格加行。

## Launcher

| 能力 | 开关 | 要点 |
| --- | --- | --- |
| ColorOS 开合/打断弹簧 | `LAUNCHER_COLOROS_APP_TRANSITION_SPRING` | `ji.p`/`ji.q`，开 580ms；v2 已接入 |
| 内容原位放大 | SystemUI spring 补丁 | 400/1.12 |
| 预测式返回全应用 | `predictive_back_always_enforce=1` | 与 Android 17 预测式返回共存 |
| Avium 大文件夹 | `LAUNCHER_AVIUM_LARGE_FOLDERS` | 2×2 + span，网格/菜单 |
| Axion 弹性文件夹 | 同一 apply 链 | L 柄拖拽缩放，不是 widget 框 |
| 文件夹开合弹簧 | `LAUNCHER_COLOROS_FOLDER_SPRING` | 挂在 large-folders apply 上，改 `FolderSpringAnimatorSet` |
| 边缘下滑应用索引 | `LAUNCHER_AVIUM_INDEX` | Avium/Artist EdgeSwipe |
| 桌面长按菜单 | `AURORA_VOLTAGE_LAUNCHER_POPUP`（旧名 `PLASMA_*` 仍见） | Axion `OptionsPopupView` 分行圆角 |
| 小白条防烧屏 | `AURORA_LAUNCHER_BURNIN`（默认关） | 手势条区域亮度维护 |
| Nothing 打断动画 | `AURORA_NOTHING_INTERRUPT_ANIM` | **独立 AuroraNothingLauncher，不改 Launcher3** |
| Lunaris 整包 | `AURORA_LUNARIS_LAUNCHER`（默认关，备用） | 与 Voltage 框架 ABI 不齐，改 cherry-pick 不要整包换 |

## QS / 状态栏

- 样式族：`AURORA_QS_STYLE` / `PLASMA_QS_EVO_DUAL` / `PLASMA_QS_SLIDERS` / `QS_INFINITY`；样式门控 `framework ∈ {1,3}`，消费者按 fw 版本分支。
- Evo 竖滑条走 `qs_widget_*`（framework=3），不叠 dump。
- 下拉 squish：`QS_PIXEL_SHADE_ANIMATION`；渐变取色与隐藏列表在 `AURORA_QS_STYLE` 同链。
- 小功能：`clock_seconds`（显秒）、`aurora_hide_network_activity`（统一隐藏 WLAN/移动箭头及容器）、`aurora_nfc_sounds_enabled`（按当前用户生效）。
- 重启 SystemUI 无响应属已修项（restart-process 死命令 + STATUS_BAR 权限 + kill 回退），别回退到旧实现。

## 锁屏 / AOD / 防烧屏

- Avium 锁屏：`AURORA_AVIUM` / `AURORA_AVIUM_LOCKSCREEN`（万象时钟、胶囊通知、Alive AOD 摇一摇）。
- OLED 防烧屏：`AURORA_OLED_BURNIN_CARE`（默认关）：低分辨率 RGB 累计应力热力图 + Doze 安全护栏 + Settings 预览；改这里要同时看热控与 Doze 行为。
- UDFPS：叠层走 Prism 通道，见 `auroraaosp-prism-glass`；本机未登记指纹时动效无法验收，如实标注。

## Settings / 应用层

- 个性化：`AURORA_PERSONALIZATIONS`、`AURORA_ALPHADROID_PERSONALIZATIONS`（AlphaSettings + AlphaVisuals + ThemeEngine + Dynamic Bar/EdgeLight/UI Styles）。
- 网格自定义：`grid_control` API，入口 AlphaThemePicker。
- 应用套件：`AURORA_BASICSUITE`（10 个基础应用，AuroraKit = M3 + 毛玻璃 + 悬浮底栏）；拨号 `AURORA_DIALER_EXPRESSIVE`（M3E 毛玻璃底栏，树内 Compose material3 1.5.0-alpha16 + 快照模糊）。
- 品牌命名：项目品牌、用户可见文案、ROM 属性（`ro.aurora.*` / `ro.modversion`）与构建输出统一为 `AuroraAOSP` / `aurora`，自有代码位于 `vendor/auroraos`；上游 AOSP 基线为 `uwuAOSP 17.0.182`（仅保留上游物理路径与兼容包名）。禁止再扩散 `Plasma` / `ArtistOS` / `uwuAOSP` / `EvolutionX` 品牌命名。

## 素材与开机动画

- 默认开机动画 `AuroraAOSP-bootanim/phone-z60u`（1116×2480），开关 `AURORA_BOOTANIMATION`。
- 主机工具 `plasma-asset-generator`（Shadertoy 极光 → logo + `bootanimation.zip`），改素材不动设备端代码。

## 验收

- 动画类：连续 3 次进出/打断录屏，帧间无跳变；极值参数下记录温度与帧率。
- AE：`dumpsys gfxinfo` 不高于基线 +2%；无 ANR（连点 5 次同类操作）。
- 每个开关都要验“关掉恢复默认”；没做真机就写“编译通过（真机未验收）”。
