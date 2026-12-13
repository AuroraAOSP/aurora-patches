# 第三方 skill 来源登记（2026-12-04）

全部为**原样拷贝**，未改动上游文件；每个 skill 目录内附上游 LICENSE。如需更新，按表中提交重新拉取对应目录即可覆盖。

## Google 官方 Android Skills

- 仓库：https://github.com/android/skills
- 提交：`34c494c`（2026-12-04T13:03:20Z），10.8k stars
- 许可：Apache-2.0（`LICENSE.txt`）

| skill | 上游路径 | 用途 |
| --- | --- | --- |
| `anr-audit-and-fix` | `performance/anr-audit-and-fix` | ANR 风险审计与 trace 判读 |
| `r8-analyzer` | `performance/r8-analyzer` | R8 keep 规则冗余/过宽分析 |
| `android-profiler` | `profilers/android-profiler` | Perfetto 录制与 trace 分析（含系统服务） |
| `jetpack-compose-performance` | `jetpack-compose/jetpack-compose-performance` | Compose 重组/掉帧优化 |
| `android-permissions-security` | `security/android-permissions-security` | 权限与 IPC 组件审计（privapp allowlist 类问题） |
| `glance-appwidget-updates-and-memory` | `system/glance-appwidget-updates-and-memory` | AppWidget/RemoteViews 位图内存与刷新 |
| `edge-to-edge` | `system/edge-to-edge` | insets / 系统栏遮挡排查 |
| `testing-setup` | `testing/testing-setup` | 测试策略与 harness（含 Robolectric/截图测试） |

## obra/superpowers

- 仓库：https://github.com/obra/superpowers
- 提交：`22f0b46`（2026-11-03T14:17:07-08:00）
- 许可：MIT（`LICENSE`）

| skill | 用途 |
| --- | --- |
| `systematic-debugging` | 四步定位根因，不猜着改 |
| `verification-before-completion` | 声称完成前必须跑验证并贴输出 |
| `test-driven-development` | 先测后写 |
| `requesting-code-review` | 交付前自审清单 |
| `receiving-code-review` | 收到评审意见先核实再改 |
| `writing-plans` | 多步任务先写计划 |
| `executing-plans` | 按计划执行、逐步验收 |
| `using-git-worktrees` | 隔离工作区 |
| `writing-skills` | 写/改 skill 并校验触发 |

未装 `using-superpowers`、`brainstorming`、`subagent-driven-development`、`dispatching-parallel-agents`、`finishing-a-development-branch`、`diagnosing-superpowers`：前两个会强制在每轮对话/每次创作介入，后三个依赖本环境没有的子代理与分支流程。

## maxrave-dev/kotlin-footguns

- 仓库：https://github.com/maxrave-dev/kotlin-footguns
- 提交：`2c391bc`（2026-10-29T11:27:53+07:00）
- 许可：GPL-3.0（`LICENSE`，全文随目录）

| skill | 用途 |
| --- | --- |
| `engineering-method-footguns` | 排查方法：先做判别性实验、自下而上读构建日志 |
| `state-and-background-footguns` | StateFlow 合流、Job 生命周期、WorkManager 陷阱 |
| `compose-visuals-footguns` | 主题/渐变/玻璃/粒子/动画视觉陷阱（对液态玻璃直接有用） |
| `footgun-scan` | 扫描 Kotlin diff 的已知脚枪形态（自带 `scripts/scan.py`） |

该仓库其余 skill（Room/DataStore、KMP、Media3、Ktor、WebView、桌面打包、Compose 导航等）是 App 侧问题，与本项目无关，未装。

## 未采用的来源

- `new-silvermoon/awesome-android-agent-skills`：只是 awesome-list，无可安装的 skill 目录。
- `JetBrains/junie-extensions` 里的 `android` skill：23 stars，需配合 Junie 插件工具（设备编排/logcat）才有完整价值，独立拷过来会缺工具链。
