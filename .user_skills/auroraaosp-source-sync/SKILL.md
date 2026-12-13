---
name: auroraaosp-source-sync
description: "同步、校验、修复 AuroraAOSP 的 uwuAOSP 源码检出与参考仓库：init/sync/verify、repo 与 Git LFS、代理、48 仓库校验状态、浅克隆与 revision 锁文件、基线漂移和缺仓库排查。用于首次检出、换机重放、sync 失败、verify 不通过、参考源码缺失时。"
---

# AuroraAOSP 源码检出与基线

## 先读

- `AGENTS.md`（仓库根，规则与红线优先）。
- `README.md`「当前源码入口」「参考源码」两节。
- `config/sources.json`（仓库与分支定义）、`docs/SOURCE-LAYOUT.md`（目录与用途）。
- `logs/source-download-state.json`（上次同步状态）、`config/reference-sources.lock.json`（参考仓库 revision）。

本机注意：`C:\AuroraAOSP` 可能是精简检出（只有 docs/patches/scripts）。真正带 `source/` 的构建树通常在 Linux 宿主机 `/data/AuroraAOSP`。动手前先确认当前机器上哪一份带 `source/`，不要在只有文档的副本里跑 sync。

## 基线

- 上游系统源码：uwuAOSP 官方固定发布清单 **17.0.184**（`config/sources.json`、`README.md` 与 `series.json` 保持一致；仅作为上游源码基线，产品/品牌/属性/输出统一为 **AuroraAOSP / aurora**）。
- 如实际 `source/` 检出 manifest 与文档存在差异，以实际检出为准并同步文档。
- 参考源码：LiquidTab、OpenAlive、WooBoxNX、PenguinOS、Axion、AviumUI、EvoX Dolby、KernelSU、Shinkai 的选定源码；HyperLight、Snapmod 的说明/文档。统一在 `reference/upstreams/`。

## 操作

```bash
bash scripts/init-source.sh                 # 一次性初始化
bash scripts/init-uwu-source.sh init        # 分步：初始化
JOBS=4 bash scripts/init-uwu-source.sh sync # 分步：同步
bash scripts/init-uwu-source.sh verify      # 分步：完整性检查
```

- 默认走 `scripts/proxy-env.sh`；不用代理时 `USE_PROXY=0`。
- 首次运行会按校验值准备本地 Repo / Git LFS 工具，**不改全局 Git 配置**（改了就违反 AGENTS.md）。
- 参考源码：

```bash
source scripts/proxy-env.sh
python3 scripts/fetch-reference-sources.py --jobs 3
```

浅克隆，实际 revision 写入 `config/reference-sources.lock.json`；再次运行只检查已有仓库，**不覆盖本地修改**。

## 验收

- `verify` 输出清单内参考仓库全部通过（最近一次记录为 48/48）。
- `logs/source-download-state.json` 更新时间与本次一致。
- 抽查若干仓库 `git rev-parse HEAD` 与 `config/*.json`、lock 文件一致。
- 源码同步未结束，不能对外说“检出完整”。

## 已知情况（别重复踩）

- OpenAlive 有一处上游换行属性不一致，已核对文件原始字节与权限和 HEAD 相同，结论记在锁文件里；**不要顺手去改上游文件**。
- 首轮构建暴露过两处空索引，已补齐；检查逻辑覆盖 1084 个工作树。
- 参考仓库在 `reference/upstreams/` 里是树外参考，未纳入 git；换机后必须重新同步，否则依赖它的脚本（如深度壁纸模型拷贝）会明确失败。

## 红线

- 不改全局 git 配置，不用整块覆盖上游源码的方式拼功能。
- 不覆盖参考仓库里已有的本地修改。
- 默认不 commit；push 需另行明确要求。
- 交付写清：同步范围、校验结果、未完成项。
