---
name: auroraaosp-device-port
description: "AuroraAOSP 的设备与产品适配：产品定义（aurora_cerro，兼容上游 uwu_cerro）、设备树与 cerro manifest、CERRO_* 开关族（QDCM/相机 blobs/bootstrap/GApps 预留/热控）、相机 CamX/CHI/NubiaCamera 与 sepolicy、KernelSU 系统授权、多机型能力回落。用于接新机型、改设备配置、相机或热控报错时。"
---

# 设备与产品适配

## 先读

- `AGENTS.md`：共用能力与设备适配分离，通过配置和能力检测支持不同机型，不写死厂商与硬件假设；配置默认值/依赖/互斥关系要清晰。
- `docs/features/README.md` 里 `CERRO_*` 相关条目（`20260820-cerro-device-opt`、`20260822-cerro-camera-a16`、`20260823-cerro-camera-bootstrap`、`20261129-cerro-qdcm-shadow`、`20260825-gapps-reserved`、`20261129-thermal-runaway-guard`）。
- `docs/features/20260829-multi-device-vs-cerro.md`：不含设备树时哪些努比亚能力会回落到 SystemUI/Settings。

## 产品定义

- 目标产品：`aurora_cerro-cp2a-userdebug`（cerro / nubia NX721J，Android 17 / SDK 37，基于 uwuAOSP 17.0 上游基线；`build/make/core/config.mk` 自动从 `aurora_%` 与 `uwu_%` 推导 `UWU_BUILD`）。
- 设备树未接入时：`bash scripts/prepare-uwu-cerro-manifest.sh` → 在 `source/` 里 `repo sync` → 使用 `aurora_<device>.mk` 产品定义（严禁修改设备真实品牌/型号/出厂指纹与 Spoof 属性）。
- 自有设备适配放 `devices/**`，与框架补丁分离；同一能力在不同机型上走同一个配置入口 + 能力检测，不做 if-机型 分支。

## 开关族

| 开关 | 作用 |
| --- | --- |
| `CERRO_QDCM_SHADOW` | Z60 Ultra PLUS 面板暗部校准 |
| `CERRO_CAMERA_A16_BLOBS` | Nebula 2.0.13 全量 CamX/CHI/ICP + NubiaCamera 260324，`patchelf` V1→V2 |
| `CERRO_CAMERA_BOOTSTRAP` | `init.cerro.camera` + `platform_app_36` sepolicy + `use_aux` |
| `CERRO_GAPPS_RESERVED` | recovery 刷 GApps：system/product 预留空闲 |
| `CERRO_OP12_*` / `CERRO_THERMAL_*` / `CERRO_CAMERA_*` | 对齐 OP12 掉帧差因、功耗/相机设备树优化 |
| `AURORA_THERMAL_GUARD_ENABLED`（默认开） | 过热快速升温主动保护：多源温度融合、充电专项防误报、活跃操作抑制、1 分钟通知 → 60 秒倒计时自动关机 |

开关写进 `docs/aurora-patch-toggles.md`，默认值与互斥在文档里说清；关闭要能恢复默认，不留残留。

## 相机

- blobs 走 `CERRO_CAMERA_A16_BLOBS`；`patchelf` 只做 V1→V2 转换，不手改二进制内容。
- init 与 sepolicy 由 `CERRO_CAMERA_BOOTSTRAP` 带，缺 `use_aux` 会表现为相机起不来而不是编译失败。
- 换版本时只换 blobs 与对应 sepolicy 项，不动框架消费端。

## KernelSU / root

- 现行路线 `AURORA_KSU_GRANT`：系统替代越狱“提权 + 放宽”后跑 `ksud` late-load，user 上由 init 写 selinuxfs；成功判定看 `module_live`，不看日志口号。
- `AURORA_SUKISU_ROOT` 已停用（默认拆掉，用户自刷 Magisk/KSU），不要重新打开当默认。
- `AURORA_PRIVEXEC` / `AURORA_ADB_ROOT` / `AURORA_SPOOF_DEV_SETTINGS` 是三个独立开关，ADB root 与授权器 root 分开，收起时同时剥掉 adbroot sepolicy。

## 验收

- 逐机型记录：启用、关闭、失败、恢复四种状态；一台机器的单次启动不能代表全机型通过。
- 刷写前核对目标设备与产物兼容性，查阅设备说明与 `docs/TROUBLESHOOTING.md`。
- 相机、热控、显示类改动必须有真机证据（温度曲线、掉帧差、样张），否则标“未验收”。
- 新机型接入要补一篇 `docs/features/` 或 `docs/` 下的适配记录，写清来源、接入方式、验收范围。
