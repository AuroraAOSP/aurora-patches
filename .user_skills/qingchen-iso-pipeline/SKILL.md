---
name: qingchen-iso-pipeline
description: "维护和构建 QingChenWindows 的 WIM/ISO：注入主题、素材、预装应用和欢迎页脚本，修复预装应用没装上、UXThemePatcher 未安装、Lively 缺 .NET 9、WIM 覆盖失败、ISO 构建和校验等问题。用于修改 install.wim、SetupComplete、welcome-apply/theme-apply、打包 r8 成品镜像，或排查 wimlib/oscdimg 报错和首启脚本不执行。"
---

# QingChenWindows 镜像流水线

## 先读

- `C:\QingChenWindows\AGENTS.md`。
- `C:\QingChenWindows\docs\猫羽雫主题-调研与设计.md`。
- `work\image\install.wim`、`work\iso\sources\install.wim` 的 `wimlib info` 和 SHA256。
- 现有脚本：`work\setup\install-apps.ps1`、`work\setup\SetupComplete.cmd`、`assets\welcome\*.ps1`。

## 基线

- 母盘：Windows 11 Enterprise LTSC 2024 26100.1742。
- 源 WIM：`C:\QingChenWindows\work\image\install.wim`，构建前记录大小和 SHA256。
- 工具：
  - `C:\QingChenWindows\tools\wimlib-1.14.5\wimlib-imagex.exe`
  - `oscdimg.exe` 在 Windows ADK 的 `Deployment Tools\amd64\Oscdimg\`。
- ISO 构建脚本：`work\final-build-iso-neko.ps1`；日志 `work\final-iso-neko.txt`。

## 修改 WIM

1. 修改前清 ReadOnly 属性：`attrib -R work\image\install.wim`。
2. 先 `wimlib-imagex info`、`verify`，确认索引和完整性。
3. 覆盖已有文件必须两步：
   - `update <wim> 1 --command="delete \目标\文件"`
   - `update <wim> 1 --command="add 'C:\源\文件' \目标\文件"`
   - wimlib 1.14.5 的 `add --replace` 不支持，不要假设可用。
4. 中文路径在 wimlib 中容易变成 `???`；暂存目录和源文件尽量用 ASCII 路径，目标路径按 WIM 内实际结构写。
5. 大批量文件前把项目目录加入 Defender 排除项，避免元数据阶段耗时过长。
6. 每次注入后复查 `wimlib dir` 或 `wimlib extract` 抽验目标文件大小/哈希。

## 预装应用

- 两个时间点都必须检查：
  1. `C:\Windows\Setup\Scripts\SetupComplete.cmd` 调用安装/修复脚本。
  2. 欢迎页 `welcome-ui.ps1` / `welcome-apply.ps1` / `repair-apps.ps1` 再检测一次，缺失就补装。
- 安装脚本必须幂等：已装同版本跳过，失败写日志和退出码。
- 预装完成判定不能只看安装器返回 0；要检查目标 exe、开始菜单快捷方式、Run 项或 AppX 包是否存在。
- Lively 必须确认 `.NET Desktop Runtime 9` 已安装；安装包放 `OEM\Software\Installers\`，欢迎页兜底。
- UXThemePatcher 在欢迎页检测哈希；未打补丁就弹出正常安装窗口，用户安装后再继续。
- 应用清单和哈希写进 `assets\*\packages.csv` 或 README 表格，不写死在脚本主体。

## 欢迎页脚本

- 目录：`C:\QingChenWindows\assets\welcome\`。
- 入口：`welcome-register.ps1`、`welcome-runonce.ps1`、`welcome-ui.ps1`、`welcome-apply.ps1`、`theme-apply.ps1`、`theme-machine.ps1`、`repair-apps.ps1`。
- 脚本必须能重复执行；重复运行不产生重复快捷方式、Run 项、Windhawk 模组或主题副本。
- 所有写注册表、复制文件、启动进程的步骤都要失败可诊断；不要静默 `try {} catch {}` 吞掉。
- 欢迎页只做展示和兜底，不把长时间安装阻塞在 UI 线程；需要时装窗口让用户操作。

## 构建 ISO

1. 更新 `work\iso\sources\install.wim`，确保与 `work\image\install.wim` 哈希一致。
2. 运行 `work\final-build-iso-neko.ps1`，输出到项目根，按 `<版本>-<特征>.iso` 命名。
3. 检查 `oscdimg` 退出码为 0，日志里没有警告级错误。
4. 构建后：
   - `wimlib verify` 成品 WIM。
   - 挂载/枚举 ISO，确认 `sources\install.wim`、`boot`、`efi` 结构完整。
   - 计算 ISO SHA256，写入同名 `.sha256.txt`。
5. 能上虚拟机就做首启；Hyper-V 当前账户无 `Get-VM` 权限时，明确记录“未做整机首启验证”，不要写“已验证”。

## 验证清单

- WIM：`wimlib info` 索引正确、`verify` 通过、目标文件存在且哈希对。
- ISO：`oscdimg rc=0`、大小合理、SHA256 已记录。
- 首启：OOBE、欢迎页、主题、图标、光标、声音、MiniDock、Windhawk、预装应用、VPet、Lively。
- 失败路径：缺包、断网、依赖缺失不阻断安装，日志能看出原因。
- 结果写 `work\*-status.txt` 或 `work\*.log`，保留原始输出，不手工润色。

## 约束

- 不整包覆盖上游系统文件；不把 `work\` 临时副本当交付。
- 不删除用户素材、日志或正在挂载的映像。
- 交付给出：版本号、改动、验证范围、已知限制、未完成项。
