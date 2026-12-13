---
name: qingchen-windows-theme
description: "为 QingChenWindows（Windows 11 LTSC 26100）设计、移植、落地和验证完整系统主题。用于新增或修改猫羽雫风格主题、msstyles/shellstyle、系统图标、鼠标指针、系统声音、锁屏/登录/OOBE、资源管理器、开始菜单、通知中心、任务栏，处理 UXThemePatcher 未签名主题适配、旧版 Win10 主题移植到 Win11，或排查主题不生效、资源管理器崩溃、图标/光标/声音只换了一半的问题。"
---

# QingChenWindows 完整主题

## 先读

1. `C:\QingChenWindows\AGENTS.md` 的“用户长期要求”。
2. `C:\QingChenWindows\docs\猫羽雫主题-调研与设计.md` 当前版本。
3. 相关脚本：`assets\welcome\theme-apply.ps1`、`theme-machine.ps1`、`welcome-apply.ps1`。
4. 现有素材清单与 `work\*-status.txt`、`work\*.log`，不要凭记忆判断已装内容。

## 基线

- 系统：Windows 11 Enterprise LTSC 2024，26100.1742。
- ISO 内 DWM 等二进制实际版本：10.0.26100.1591；做主题/资源替换按实际二进制版本取，不按 1742 硬套。
- 主题必须适配 Windows 11 控件、圆角、Mica、深浅色和缩放；不能只放壁纸。
- 不默认引入 7TSP；图标优先手工替换 `dll`/`mui` 或使用可信的图标包安装脚本。

## 主题来源与移植

1. 先确认来源主题是否原生支持 Win11；优先 Win11 版。
2. 只有 Win10 版时，复制完整主题目录到 `work\_theme_port\` 后再改，不直接在原目录上试。
3. 必须保留 `.msstyles` 的全部部件、`shell\shellstyle.dll`、配色方案和控件状态；不要只提取壁纸。
4. 用 Win11 现有 `aero.msstyles` / `shellstyle.dll` 对照资源 ID、边距、圆角和 DPI 表现，逐项改，不整文件替换不同 build 的系统文件。
5. 完成后先在测试机/虚拟机切换主题，确认资源管理器、开始菜单、设置、对话框、任务栏都没有崩。

## 落地顺序

1. **UXThemePatcher**：确认已装、已打补丁、重启后仍生效。
2. **主题文件**：`C:\Windows\Resources\Themes\<主题名>\`，至少含 `<主题名>.msstyles`、`shell\shellstyle.dll`、壁纸。
3. **注册当前主题**：`HKCU\Software\Microsoft\Windows\CurrentVersion\Themes\CurrentTheme` 指向 `.theme` 文件；`Personalize` 下同步深浅色与应用/系统模式。
4. **系统图标**：按下面的图标流程处理。
5. **鼠标指针**：整套 `.cur`/`.ani` + 注册表。
6. **系统声音**：整套 WAV + 声音方案注册。
7. **锁屏/登录/OOBE/欢迎页**：按 `qingchen-welcome-pet-widget` 执行。
8. **外壳样式**：开始菜单、通知中心、资源管理器、任务栏用 Windhawk 模组和 `shellstyle` 一起调。
9. **重启与验证**。

## UXThemePatcher

- 安装器：`C:\Windows\MaoyuNing\Tools\UltraUXThemePatcher_4.6.1.exe`。
- 原版 `uxtheme.dll` SHA256：`E33703C848C6AB8D7298F969B1EAD59C5C0F323CF77040B6D53DB074EEA6D86A`。
- 判断是否已打补丁：比较当前 `C:\Windows\System32\uxtheme.dll` 哈希是否不同，不依赖 Authenticode，也不靠安装器界面。
- `/S` 静默安装实测无效；需要用户在欢迎页点安装时，弹正常安装窗口，不要假装静默成功。
- 打完补丁必须重启或至少重启 Explorer + DWM 后再验证未签名主题。

## 系统图标

1. 先备份：`imageres.dll.mui`、`shell32.dll.mui`、`explorer.exe`、`zipfldr.dll` 等相关文件到 `work\_icon_backup\`。
2. 优先替换 `.mui` 里的图标资源，保留原文件版本和资源目录结构；不要把 Win10 的整份 `imageres.dll` 覆盖到 Win11。
3. 用资源编辑器逐项替换，记录每个资源 ID 对应的图标；替换后检查 16/32/48/256 像素和深浅色背景。
4. 文件管理器、回收站、此电脑、网络、控制面板、驱动器、常用文件类型都要覆盖；不能只换桌面几个图标。
5. 替换后跑 `sfc /scannow` 只作诊断，不当作修复手段；如果系统文件保护回滚，改用主题包自带图标方案或 Windhawk/第三方图标注入。
6. 验证：重启后图标仍在、Explorer 不崩、UAC 和设置页图标不空白。

## 鼠标指针

- 素材必须是一整套：正常选择、帮助、后台忙、忙、精确定位、文本、手写、不可用、垂直/水平/对角调整、移动、链接选择等。
- 安装到 `C:\Windows\Cursors\<方案名>\`，生成/复用 `install.inf`。
- 注册表：`HKCU\Control Panel\Cursors` 的 `Arrow`、`Help`、`AppStarting`、`Wait`、`Crosshair`、`IBeam`、`NWPen`、`No`、`SizeNS`、`SizeWE`、`SizeNWSE`、`SizeNESW`、`SizeAll`、`UpArrow`、`Hand`、`Pin`、`Person`、`Link` 指向实际文件；`(Default)` 写方案名。
- `HKCU\Control Panel\Cursors\Schemes` 写完整方案路径串，保证控制面板能选到。
- 验证：控制面板鼠标指针页能识别整套方案，桌面/窗口/文本/忙碌状态都换到，重启后保留。

## 系统声音

- 素材放 `C:\Windows\Media\<方案名>\`，保持短、清楚、不刺耳；不要把所有事件都用同一段。
- 至少覆盖：登录、注销、Windows 错误、通知、清空回收站、设备连接/断开、电池警告、默认提示。
- 注册到 `HKCU\AppEvents\Schemes\Apps\.Default\<事件>\.Current`，默认值写 WAV 完整路径；同时写 `HKCU\AppEvents\Schemes\Names\.Default`。
- 保留“Windows 默认”方案作为回滚入口，不删除原 WAV。
- 验证：事件触发能听到、没有延迟或爆音、重启后保留。

## 锁屏、登录、OOBE

- 锁屏/登录背景、账户头像、OOBE 背景和欢迎页背景使用同一套已审素材。
- 图片必须是全年龄、可爱向，低模糊可用但要保证文字可读。
- 不覆盖 `LogonUI.exe` 等系统二进制；优先用官方支持的主题/背景接口，必要时用 Windhawk 或受控资源替换。
- 欢迎页按 `qingchen-welcome-pet-widget` 的纯文字要求做。

## 外壳与 Windhawk

- 已确认模组：任务栏置顶/隐藏、通知顶部居中、文件大小优化、窗口移动优化、窗口动画、开始菜单样式、通知中心样式、文件管理器样式。
- 开始菜单/通知中心/文件管理器样式必须与主题同一套配色和圆角，不要只改背景不调文字和边框。
- BreezeShell 保持禁用；右键菜单优先用 Rectify 的右键菜单优化，在 26100 上不稳定时再用 Nilesoft Shell 兜底。
- 可评估 `https://github.com/luke-you/tacky-borders` 做边框/背景效果；前提是不影响欢迎页纯文字、不拖慢 Explorer、不与主题冲突，冲突时优先主题自身实现。
- 自定义任务栏模组源码与编译产物要留在 `work\_round2\mods\`，配置写注册表要可重复执行。

## 验证

- 主题切换后重启一次，再检查：
  - 桌面、窗口边框、标题栏、按钮、滚动条、菜单、对话框。
  - 开始菜单、通知中心、任务栏、资源管理器。
  - 图标、光标、声音、锁屏/登录。
- 查看事件日志中 `explorer.exe` 崩溃记录；有崩溃先禁用可疑外壳模组，再逐项加回。
- 截图留证到 `work\_theme_verify\`，记录日期、版本、结果。
- 未实机验证的项在交付说明里明确写“未验证”。

## 约束

- 不自行生成图片，不使用 AI 生图。
- 不照抄 NaOS；只参考其开源项目和结构。用户明确允许的 NaOS 图片可以入包，但记录来源。
- 界面文案不要刻意强调“猫羽雫风格/颜色”，风格靠视觉体现。
- 交付前把新增/修改的资源、注册表项、验证结果写进 `docs\猫羽雫主题-调研与设计.md`。
