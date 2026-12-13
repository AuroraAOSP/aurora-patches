---
name: qingchen-asset-qa
description: "为 QingChenWindows 筛选、审查、抠图和验收壁纸、插画、文件管理器照片、图标、光标、桌宠帧和欢迎页背景。用于判断某张图能不能入包、检查抠图白边和残块、批量生成对照图、把带框照片改成透明无框小图、整理资源清单，或处理 NaOS 等外部素材时。"
---

# QingChenWindows 素材质检

## 铁律

- 不自行生成图片，不使用 AI 生图。
- 只用现成图片、官方图、开源素材或用户明确提供的素材。
- 所有素材必须全年龄、可爱向；逐张人工复核后才能入包。
- 不照抄 NaOS；用户明确允许的 NaOS 图片可以入包，但记录来源和使用范围。
- 不确定授权的外部素材不进成品；需要时先找开源/可商用替代。

## 审查流程

1. 建立候选目录 `work\_asset_review\<批次>\`，不改原图。
2. 为每张图生成缩略图对照表：棋盘格背景 + 深色背景 + 浅色背景三列，文件名标在图上。
3. 逐张看：
   - 有没有裸露、性暗示、猎奇、血腥或不适构图。
   - 有没有相框、硬矩形底、半透明卡片底、文字水印、二维码、作者署名。
   - 主体边缘有没有白边、白雾、锯齿、缺口、整块白色残留。
4. 记录尺寸、文件大小、SHA256、来源 URL/路径、是否采用。
5. 生成 `素材清单.md`，采用/不采用分开列。

## 抠图检查

- 透明图必须看 alpha 通道，不只看白底预览。
- 半透明边缘里近白色像素占比过高就会在白底/深色桌面出白边；超过约 5% 要重做。
- 主体内部不能有整块 alpha=0 的洞；耳朵、发梢、手指、尾巴边缘要连续。
- 输出图不能带相框、阴影框、圆角卡片底。
- 文件管理器照片要求：透明背景、无相框、约为原始版本的 1/3 尺寸，缩完仍不能有白边。
- 抠图工具优先用已装的 `byted-mediakit-image`；调用前必须重新读 `SKILL.md`，不要凭记忆构造参数。

## 已知不合格素材

以下不要再用，除非重做并通过检查：

- `C:\QingChenWindows\sg11\MaoyuNing\Apps\NekoPet\shizuku_chibi.png`
- `C:\QingChenWindows\work\_refs\chibi.png` 的白边版本
- `C:\QingChenWindows\work\_cutout_review\ears_clean.png`
- `/home/user/Doubao/chats/38458284750889986/VPet-package/mod/0000_core/pet/vup` 的 6,182 帧批量改造版
- `01_scene.png`、`02_face.png`、`03_upper.png` 有明显整块白色残留的版本

## 文件管理器照片

- 原始带框图备份到 `work\_round2\photos_orig\`。
- 成品放 `sg11\MaoyuNing\ExplorerPhotos\`，用短英文名，避免中文路径。
- 尺寸约为原始 1/3；保持清晰，不要为了小图把主体糊掉。
- 每张都过棋盘格 + 深色桌面检查；有白边就重抠，不要用羽化掩盖。
- 当前可用方向：NaOS `Theme\BackPic\F01`–`F05` 是 60% 半透明底卡，适合做背景层，不是纯抠图；直接做无背景挂件要再去底。

## NaOS 素材

- 可用：`work\_naos_extract\BackPic\F01.png`–`F05.png`；`Pictures\` 中已筛出的 18 张。
- 首选 4K：`229.png`、`79748408_p0.png`、`81411156_p0.png`、`83760346_p0.png`。
- 不建议：`BackPic\F06/F07`；`Theme\Icon` 是 LINE 贴纸；`Theme\Mouse` 不是猫羽雫光标；`Joyful Desktop\zhutix\01–04.png` 是 152×152 UI 小图。
- `DeskTools\1609410001280_0.mp4` 是 25 秒睡眠动画，不是可交互桌宠，不要当桌宠素材交付。
- 使用前再逐张复核，用户删减过的版本以最新目录为准。

## 输出

- 对照图：`work\_asset_review\<批次>\contact_sheet.png`。
- 清单：`work\_asset_review\<批次>\素材清单.md`。
- 入包清单：文件、用途、尺寸、字节、SHA256、来源。
- 未采用素材单独列，写清原因，不混进成品目录。
