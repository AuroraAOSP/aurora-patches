---
name: auroraaosp-flash-verify
description: "AuroraAOSP 刷机、热推与真机验收的安全流程：备份与回退方案、system_ext remount、fastbootd/OTA 恢复、SystemUI 崩溃循环与过热处置、验收矩阵与证据口径。用于推包、刷 OTA、设备崩溃/发烫/进不了系统、真机验证功能时。"
---

# 刷机、热推与真机验收

## 先读（顺序不能换）

1. 最新 `docs/HANDOVER-*.md` 的「安全与设备状态」——上一次事故怎么炸的。
2. `docs/TROUBLESHOOTING.md`（重要事故与可复用结论，区分证据/推测/遗留）。
3. 待验证功能的 `docs/features/*.md` 验收口径。
4. `AGENTS.md`：刷写与热推前核对目标设备、产物兼容性；**禁止热推 Settings.apk**；崩溃循环时及时留存日志并停循环降温，不用跨版本旧包试错。

## 测试机

- cerro / nubia NX721J（Z60 Ultra 系列），1116×2480，Android 17 / SDK 37，`aurora_cerro-cp2a-userdebug`（属性 `ro.aurora.*` / `ro.modversion`），Scene Container 生效，KSU root。
- 序列号这类标识不写进交付文档，用机型名代替。

## 推送前必须有的三样

1. **备份**：已知可用的 SystemUI 备份在 `/data/AuroraAOSP/.handoff/cerro-systemui-backup-20261202/`（`SystemUI.apk` + `.odex` + `.vdex`）。
2. **回退路径**：可用 `system_ext` 镜像、完整 OTA，或 fastbootd / recovery 能进。
3. **变更面**：这次只改了什么、影响哪个分区；涉及 Settings 的改动一律走整包，不热推。

## remount（system_ext）

```bash
adb root
adb shell mount -o rw,remount /dev/block/dm-4 /system_ext
```

重启后回到 ro，每次推包都要重新 remount。清 oat 后再重启（`/system_ext/priv-app/<pkg>/oat`）会让系统重新编译，耗时但可接受。

## 崩溃/过热处置

- SystemUI 崩溃循环：`am force-stop`、`pkill` 往往无效；可以 `su -c kill <pid>`，但它会立刻重启。
- 正解：进 fastbootd / recovery → 用已知可用 `system_ext` 或完整 OTA 恢复 → 回推备份的 SystemUI。
- 系统稳定后先归零 Secure 设置，避免再进坏表盘：

```bash
adb shell settings put secure lock_screen_custom_clock_style 0
```

- 温度到 90℃ 以上（曾因 `system_server` 反复重启冲到 96℃）立即停手、断充电、冷却；不在设备热的时候跑长时间亮屏测试。
- 不许在崩溃循环里反复按电源键或连着重启；先把日志（logcat/dropbox）留存再处置。

## 验收矩阵（逐项记录，不用单次启动代表通过）

| 项 | 要求 |
| --- | --- |
| 冷启动 | 改动后至少一次 cold boot 稳定到解锁 |
| 单项变更 | 一次只验一项；进系统后只改一个 setting，观察 30 分钟 |
| 关闭恢复 | 开关关闭后回到默认外观/行为，无残留层或残留进程 |
| 性能 | `dumpsys gfxinfo` 的 AE 不高于基线 +2%（玻璃类改动硬指标） |
| 失败路径 | 缺包/断网/权限不足时不崩，日志能看出原因 |

## 记录

- 结论写进对应 `docs/features/*.md`（含 §9.1 回填区），状态只用这些词：源码接入 / 编译通过 / 真机待验收 / 已验收 / 部分验收。
- 证据留截图、录屏、`uiautomator dump`、`dumpsys` 输出；未做的项写“未验收”，不写“已验证”。
- 出事故时按 `docs/TROUBLESHOOTING.md` 记：现象、证据、根因、修复、遗留。
