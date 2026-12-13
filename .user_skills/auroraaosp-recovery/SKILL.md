---
name: auroraaosp-recovery
description: "AuroraLynx / Skyward recovery：从设备树构建（--skyward）、MD3E+Miuix 界面、root 模块与凭据、分区提取/备份/刷入、VNC、移动网络 toml 生成、OpenAI 兼容 agent、ZeroTier 互联，以及 AuroraLynx 对外发布的流程与署名规则。用于改 recovery、做刷入/备份、发版时。"
---

# AuroraLynx / Skyward recovery

## 先读

- `docs/features/` 里 `--skyward` 相关条目：`20261122-skyward-recovery`、`20261123-skyward-maintenance`、`20261123-auroralynx-md3e`、`20261124-auroralynx-vnc`、`20261124-auroralynx-mobile`、`20261124-auroralynx-openai-agent`、`20261124-auroralynx-zerotier`、`20261124-zerotier-share`、`20261124-auroralynx-sukisu-theme`。
- `AGENTS.md`「AuroraLynx GitHub 发布」整节。
- `docs/TROUBLESHOOTING.md`：刷写与设备相关事故。

## 构建

- 入口开关 `--skyward`；从 Android 设备树构建 Skyward recovery，不另建一套 device 配置。
- 改动分两处：recovery 端（Rust/UI）与构建接线（设备树、脚本），两边都要能重放。
- 主机测试是主要回归手段（MD3E 一项曾 395 项通过）；真机未验证的能力必须标注。

## 能力

| 能力 | 实现要点 |
| --- | --- |
| 界面 | MD3E + Miuix：状态层按压、开关/滑块、Android 17 预测式返回、壁纸取色与预览 |
| Root / 凭据 | root 模块、recovery 凭据、分区提取、备份与刷入一体 |
| VNC | 内嵌 `vnc-rs` 客户端，显示另一台电脑画面 |
| 移动网络 | 从 AOSP `modules.load` 与已安装调制解调器助手生成，**不按机型手写 toml** |
| AI agent | 用户自填 OpenAI 兼容接口；可查状态、列目录、执行命令（写权限要显式确认） |
| 互联 | ZeroTier：分享串 + 二维码，重置与 recovery 复用已授权节点；与 Aurora 互联共用一张网 |
| 主题 | SukiSU 主题包移植；注意该项“实现已移出构建”，只是方案 |

## 刷入与备份

- 刷写/热推前核对目标设备、产物兼容性，查阅设备说明与 `docs/TROUBLESHOOTING.md`；不确定先恢复路径再动手。
- 分区提取与备份要留校验（哈希）与原始输出，不手工润色日志。
- recovery 内的 root 与系统内 KernelSU 授权是两条路线，别互相假设。

## 发布（AuroraLynx-Recovery/AuroraLynx-Recovery）

- 使用独立源码检出。
- 每次发布记录具体 changelog 与验证范围。
- 贡献者只署 `ycrrongos`；提交的 author 与 committer 都用用户身份，**不加 AI/机器人/助手贡献者，不写 Co-authored-by**。
- 项目介绍用 AuroraLynx 自己的功能说明与预览图，明确标注未验收能力。
- 默认不 commit；push 与发版需用户明确要求。

## 交付

写清：改了哪个仓库/分支、构建入口、主机测试结果、真机验收到哪一步、未完成项。
