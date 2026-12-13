---
name: qingchen-welcome-pet-widget
description: "维护 QingChenWindows 的首次开机欢迎页、顶部 MiniDock、任务栏顶部隐藏、通知顶部居中、桌面数字时钟、Lively 动态壁纸和 VPet 桌宠。用于修改纯文字欢迎页、补装预装应用、在欢迎页弹 UXThemePatcher 安装、配置 dock 自动隐藏、让应用知道顶部站位、换 Lively 壁纸、替换或修复桌宠时。"
---

# 欢迎页、顶栏、时钟与桌宠

## 先读

- `C:\QingChenWindows\AGENTS.md`。
- `C:\QingChenWindows\assets\welcome\welcome-ui.ps1`、`welcome-apply.ps1`、`theme-apply.ps1`、`theme-machine.ps1`、`repair-apps.ps1`。
- `C:\QingChenWindows\sg11\MaoyuNing\Config\MiniDock.ini`。
- 现有 `NekoClock.ps1`、VPet 包和启动项。

## 欢迎页

必须满足：

- 低模糊猫羽雫壁纸背景，保证文字可读；模糊是低强度，不要糊成色块。
- 整页纯文字，不放开关、按钮、复选框、下拉框等控件。
- 状态只用文字和文字特效表达，例如淡入、逐字、呼吸、下划线、光标动画。
- 文案为猫娘风格，自然可爱，不堆砌语气词；不要刻意写“猫羽雫风格/颜色”。
- 页面底部放操作提示，例如等待、正在应用、需要安装时的下一步。
- 自动提交/自动继续，不要求用户点“下一步”。
- 应用补齐：检测预装应用是否装齐，缺失就在欢迎页补装，并显示文字状态。
- UXThemePatcher：检测 `uxtheme.dll` 哈希；未打补丁就弹出正常安装窗口，用户安装后继续。
- 长任务不阻塞 UI；用状态文本和进度文本反馈，不要加进度条控件。

实现要点：

- 用 WPF 或无边框窗口，透明背景叠在壁纸上；文字用 TextBlock/TextEffects，不用 Button。
- 顶部状态、中央主文案、底部提示三段式；不要堆太多行。
- 失败时显示可读原因和下一步，不静默退出。
- 结束后关闭欢迎页并启动桌面组件。

## MiniDock 与任务栏

目标配置：

- `Mode=1`、`Reserve=0`、`Edge=0`
- `TaskHide=2`、`TaskTop=0`、`TaskPeek=1`
- `StatusBar=1`、`SbHeight=36`、`SbTopGap=0`、`SbMaxAvoid=1`、`SbFloat=0`、`SbSideGap=0`
- `SbAutoHide=0`，底部 dock 自动隐藏
- 不保留独立顶栏，默认用 MiniDock 顶部 StatusBar

任务栏：

- 自定义 Windhawk 模组 `qingchen-taskbar-top` 默认 `taskbarLocation=top`、`hideTaskbar=1`。
- 隐藏优先用 MiniDock 自带能力；模组里隐藏时必须同时 `SHAppBarMessage(ABM_REMOVE)` 和 `ShowWindow(SW_HIDE)`，避免应用仍按旧站位布局。
- 要让应用和桌面知道顶部站位：任务栏/StatusBar 的高度、边距、避让要一致，窗口最大化不能压到顶栏下面。
- 按 Ctrl 时临时显示任务栏作为逃生入口；定时器复查，避免被系统重新显示。
- 改完重启 Explorer 验证：桌面工作区、最大化窗口、全屏应用、开始菜单弹出位置都正确。

## 通知

- Windhawk 通知模组：`monitor=1`、`horizontalPlacement=center`、`verticalPlacement=top`、`verticalDistanceFromScreenEdge=44`、`animationDirection=fromTop`。
- 验证普通通知、应用通知、专注助手状态下的位置。

## 数字时钟

- 现有 `NekoClock.ps1` 为 WPF 桌面挂件；保持无边框、可拖动、置底/桌面层，不挡窗口。
- 字体、颜色、圆角、阴影与主题一致；不要用刺眼纯白或高饱和色。
- 开机自启，异常退出能重启；提供关闭入口。

## Lively Wallpaper

- 确认 Lively 已安装，且 `.NET Desktop Runtime 9` 已安装；缺就补。
- 壁纸用已审素材，全年龄可爱向；动态壁纸不要高负载，优先低帧率/低 CPU 方案。
- 配置写入 Lively 自己的设置或启动参数，不修改其安装目录。
- 验证：登录后自动播放、切换桌面不黑屏、退出 Lively 后壁纸恢复。

## 桌宠

优先顺序：

1. 现成开源桌宠 + 现成皮肤（VPet 优先）。
2. 现成免费桌宠的可用皮肤。
3. 自制仅作最后兜底。

要求：

- 不自行生成图片；不自制抠图，除非通过 `qingchen-asset-qa` 的检查。
- 不使用已知不合格素材：`NekoPet\shizuku_chibi.png`、`ears_clean.png`、6,182 帧批量改造 VPet 皮肤。
- NaOS 里的 `1609410001280_0.mp4` 是 25 秒猫羽雫睡眠动画，不是可交互桌宠；不要把它当桌宠交付。
- 桌宠必须可退出、可关闭自启、不挡任务栏和顶栏、CPU/内存可接受。
- VPet 安装包和设置放 `sg11\MaoyuNing\Apps\VPet\` 或等价目录；首次启动生成配置后可重复启动。
- 如果使用 VPet 创意工坊模型，先确认下载通道和授权；下载不到就明确说明，不要用坏素材凑数。

## 验证

- 欢迎页：首启能看到、文字可读、无控件、自动继续、应用补齐、UXT 弹窗。
- 顶栏：状态栏在顶部、dock 自动隐藏、窗口不被遮挡。
- 通知：顶部居中。
- 时钟：登录后出现、可拖动、不挡窗口。
- Lively：动态壁纸播放、.NET 9 已装。
- 桌宠：启动、退出、自启、资源占用。
- 结果写进 `work\` 日志和设计文档。
