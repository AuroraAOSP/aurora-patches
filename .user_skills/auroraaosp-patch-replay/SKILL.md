---
name: auroraaosp-patch-replay
description: "维护 AuroraAOSP 的补丁集与重放链：patches/uwu/* 的 README/series.json 约定、git apply --check 反向校验、apply-uwu-* 接线脚本、二进制资产（.tflite）单独拷贝、开关与互斥、新增/退役补丁流程。用于生成补丁、重放补丁、补丁冲突、开关不生效、换机重装补丁时。"
---

# 补丁集与重放

## 先读

- `AGENTS.md`：改动必须落在版本管理的源码/补丁/产品配置，可从上游基线重放；默认不 commit。
- 目标补丁集的 `patches/uwu/<name>/README.md` 与 `series.json`。
- 开关口径：`docs/aurora-patch-toggles.md`；功能文档 `docs/features/`。

## 三层结构（别搞混）

| 层 | 位置 | 作用 |
| --- | --- | --- |
| 源码 truth | `vendor/auroraos/**`、`devices/**` | 真正维护的实现 |
| 补丁集 | `patches/uwu/<name>/*.patch` + `README.md` + `series.json` | 把 truth 打进上游树的差异 |
| 接线脚本 | `scripts/apply-uwu-*.py` / `*.sh` | 编译树挂钩、资源拷贝、Soong 生成 |

构建树里的 `source/external/aurora-prism-engine` 由 `scripts/prepare-uwu-prism-engine.py` 生成，**不要直接改构建树里的副本**。

## series.json 约定

```json
{
  "baseline": "uwuAOSP 17.0.182",
  "projects": [
    { "path": "vendor/uwu", "revision": "<上游 HEAD>", "patch": "vendor-uwu.patch", "baseline": false }
  ]
}
```

- `path`：补丁应用根（相对仓库或 source 树；`vendor/uwu*` 为上游物理目录，品牌/属性统一补丁维护在 `patches/uwu/aurora-branding/`）。
- `revision`：该 path 在上游的基线提交。非独立 git 仓库的目录（如 engine）记外层仓库 HEAD。
- `baseline: true` 表示属于上游基线本身，不是 Aurora 改动。

## 校验优先于应用

```bash
# 反向 apply 检查：能干净反打说明当前树就是补丁后的状态
git -C /data/AuroraAOSP apply --check -R --directory=vendor/auroraos/prism-engine <patch>
```

应用示例（补丁内路径已裁掉第一段前缀）：

```bash
cd source/frameworks/base
git apply ../../patches/uwu/prism-consumers/frameworks-base-prism-consumers.patch

cd source/packages/apps/uwuSettingsExt
git apply ../../../../patches/uwu/prism-lockscreen-settings/settings-ext-lockscreen-depth.patch
../../../../scripts/apply-uwu-depth-wallpaper-assets.sh
```

生成方式：`git diff <revision> -- <路径清单>`；新增文件先 `git add -N`，否则 diff 不带 `new file mode`。

## 二进制与资产

补丁只放文本。四个深度壁纸模型合计约 86 MB（`depth_model.tflite`、`foreground_estimator_5680_512_512.tflite`、`deep_matting.tflite`、`mobile_bg_removal_mosaic_dm1_w_metadata.f16.tflite`）来自 `reference/upstreams/penguin/settings/assets/`，用 `scripts/apply-uwu-depth-wallpaper-assets.sh` 拷贝到 `source/packages/apps/uwuSettingsExt/assets/`。脚本可重复执行，缺文件明确失败。

## 新增补丁流程

1. 先改 truth（vendor/auroraos、devices、自有模块），能编译的最小粒度。
2. `git diff` 生成补丁，写进 `patches/uwu/<name>/`，同步 `series.json`（path / revision / patch）。
3. 接线脚本加上应用与资源步骤，保持幂等；失败要报错而不是静默跳过。
4. 反向 `--check` 通过；正向在干净基线上 `apply` 通过。
5. 补 `docs/features/<id>-<slug>.md` 并在 `docs/features/README.md` 表格加行（状态/开关/说明），开关写进 `aurora-patch-toggles.md`。

## 踩过的坑

- **新增资源不进 APK**：SystemUI 开 `shrink_resources`，新 layout/字体必须登记 `res-keyguard-clock/raw/keep.xml`。
- **privapp 白名单缺失**：`uwuSettingsExt` 加 `READ_WALLPAPER_INTERNAL` 后必须同步 `privapp_whitelist_org.uwuaosp.settingsext.xml`，否则 `system_server` 因 allowlist 校验反复重启，实测热区冲到 96℃。
- **只搬 layout 不够**：Penguin 时钟 layout 大量引用 `com.android.systemui.weather.*`，缺类会在 `ClockStyle.onFinishInflate` 崩 SystemUI。
- **apply 顺序**：搭同一文件的多个补丁集按 README 顺序打，`--check` 不过先看是不是顺序反了。
- **退役补丁**：`patches/uwu/custom-rom-hide` 已由 HideDeveloper 路线取代，**禁止 apply**。
- 旧版全量 apply 链设有基线检查，**不能**直接拿它构建新版 ROM；新版按项接入。

## 红线

- 不整块覆盖上游文件拼装功能；不改上游源码去适配自己的补丁。
- 关闭开关不等于撤销改动，清理要真删引用与残留。
- 默认不 commit；本次改了哪些 patch/脚本/开关，交付时逐项列出并说明重放验证到哪一步。
