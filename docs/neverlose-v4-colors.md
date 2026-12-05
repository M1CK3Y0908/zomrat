# Neverlose V4 配色总表（元素级）

> 数据来源：`neverlose (2).dll` 默认主题表（`.text:0x33C4D0`，21 条 `{slot, ImU32}`），
> 加上 Zomrat 复刻代码中的 alpha 变体与混合色。
> 合成色基准：`frame over #000 → sheet → card`（即窗口画在游戏画面之上时的真实观感）。
> 调色板图：[img/nl-color-palette.png](img/nl-color-palette.png)

---

## 0. 一页结论

| 类别 | 数量 | 内容 |
|---|---|---|
| 底色层级 | 5 | frame → panel → sheet → card → field（半透明叠加） |
| 文字层级 | 6 | text / item_text / caption / muted / error / accent |
| 强调色 | 1 个（可主题化） | accent `#4F7DFF` + 9 档 alpha |
| 极端中性 | 2 | 纯白（旋钮/光标）、纯黑（阴影/按钮底） |
| 描边 | 1 种 + 变体 | `#3C3C3C` @24%，按场景降到 10%/15%/18%/27%/40%/53% |
| 阴影 | 2 种 | 窗口黑 60%、浮层黑 80% |
| 混合色 | 5 组 | 启用卡片、开关、悬停描边、悬停文字、按钮悬停 |

一句话记忆：**"一层比一层亮的半透明深蓝黑 + 三级灰文字 + 一个蓝紫强调色 + 白色高光/黑色阴影"**，没有第二种彩色。

---

## 1. 基础主题槽（21 槽）

`ImU32` 原始值是 `0xAABBGGRR`；`合成后`是叠到上一层背景后的实际显示色。

| 槽位 | 原始 ImU32 | RGB | Alpha | 合成后 | 用途 | 代码常量 |
|---|---|---|---|---|---|---|
| `frame` | `DB0F0805` | `#05080F` | 86% | `#04070D` | 窗口外框 | `FRAME` |
| `panel` | `70140F0F` | `#0F0F14` | 44% | `#090B10` | 侧栏底板 | `PANEL` |
| `sheet` | `D11A1212` | `#12121A` | 82% | `#0F1018` | 内容板/浮层 | `SHEET` |
| `card` | `B41D1515` | `#15151D` | 71% | `#13141C` | 卡片/分组框 | `CARD` |
| `field` | `78322121` | `#212132` | 47% | `#1A1A26` | 输入框/下拉 | `FIELD` |
| `field_hovered` | `78463737` | `#373746` | 47% | `#242430` | 输入框悬停 | `FIELD_HOVERED` |
| `hover` | `2E574D4D` | `#4D4D57` | 18% | `#1D1E27` | 行/项悬停覆盖 | `HOVER` |
| `action` | `FF000000` | `#000000` | 100% | `#000000` | 按钮底 | `ACTION` |
| `action_hovered` | `FF181818` | `#181818` | 100% | `#181818` | 按钮悬停 | `ACTION_HOVERED` |
| `toggle_off` | `FF0F0805` | `#05080F` | 100% | `#05080F` | 开关关态轨道 | `TOGGLE_OFF` |
| `slider_track` | `4A453833` | `#333845` | 29% | `#1C1E28` | 滑块未填充段 | `SLIDER_TRACK` |
| `sheet_border` | `3C3C3C3C` | `#3C3C3C` | 24% | `#1D1D24` | 所有 1px 发丝线 | `SHEET_BORDER` |
| `card_border` | `3C3C3C3C` | `#3C3C3C` | 24% | `#1D1D24` | 卡片描边（同值） | `CARD_BORDER` |
| `card_line` | `782E2624` | `#24262E` | 47% | `#1B1C24` | 卡片内分隔线 | `CARD_LINE` |
| `text` | `FFF2F2F2` | `#F2F2F2` | 100% | `#F2F2F2` | 一级文字 | `TEXT` |
| `item_text` | `FFC2BDBD` | `#BDBDC2` | 100% | `#BDBDC2` | 二级文字 | `ITEM_TEXT` |
| `caption` | `FF665E5C` | `#5C5E66` | 100% | `#5C5E66` | 小标题 | `CAPTION` |
| `muted` | `C87D7373` | `#73737D` | 78% | `#5D5E67` | 辅助文字 | `MUTED` |
| `accent` | `FFFF7D4F` | `#4F7DFF` | 100% | `#4F7DFF` | 强调色 | `ACCENT` |
| `accent_hovered` | `FFFF7D4F` | `#4F7DFF` | 100% | — | 强调色悬停（默认同值） | 运行时由主题给 |
| `error` | `FF8D8DFC` | `#FC8D8D` | 100% | `#FC8D8D` | 错误/校验 | `ERROR` |

> 半透明度是设计的一部分：`frame 86% → sheet 82% → card 71% → field 47%`，越靠内越"实"。
> 不要把它们改成不透明色，否则层次会消失。

---

## 2. 强调色 alpha 阶梯

同一个 accent 通过 alpha 派生所有"轻量"状态，合成色按叠在卡片上计算：

| Alpha | ARGB | 合成后 | 用途 | 出现位置 |
|---|---|---|---|---|
| `FF` 100% | `FF4F7DFF` | `#4F7DFF` | 激活标记、滑块填充、开关开态 | 侧栏选中条、滑块、开关 |
| `B4` 71% | `B44F7DFF` | `#3D5EBC` | 滚动条滑块 | `CategoryComponent` |
| `8A` 54% | `8A4F7DFF` | `#334D97` | 内容板顶部发丝线 | `ClickGui.drawNeverloseContent` |
| `77` 47% | `774F7DFF` | `#2F4586` | 悬停描边 | 下拉、输入框、按钮、Save 按钮 |
| `66` 40% | `664F7DFF` | `#2B3E77` | 按钮悬停描边 | `ConfigCategoryComponent` |
| `55` 33% | `554F7DFF` | `#273768` | 启用卡片描边、绑定中底色 | `ModuleComponent` / `BindComponent` |
| `4A` 29% | `4A4F7DFF` | `#24325E` | Hold 开关底色 | `BindComponent` |
| `33` 20% | `334F7DFF` | `#1F2949` | 滑块填充外扩柔光 | 滑块 / 双端滑块 |
| `1F` 12% | `1F4F7DFF` | `#1A2138` | 极轻高亮（备用） | — |

另有动态值：滑块圆点在悬停时用 `alpha = 70 + 90 × hover`（0x46–0xA0）做呼吸光晕。

---

## 3. 中性色

| 名称 | ARGB | 合成后 | 用途 |
|---|---|---|---|
| 纯白 | `FFFFFFFF` | `#FFFFFF` | 开关旋钮、滑块圆点、色板光标、Logo 图标 |
| 纯黑 | `FF000000` | `#000000` | 色板光标外圈、按钮底 |
| 窗口阴影 | `99000000` | `#08080B` | 窗口外投影（spread 16px、6 层） |
| 浮层阴影 | `CC000000` | `#040406` | 工具提示投影（spread 8px） |
| 分隔线 18% | `2E3C3C3C` | `#1A1B22` | 顶部/底部栏分隔 |
| 发丝 15% | `263C3C3C` | `#191A21` | 侧栏内框、面板轻描边 |
| 发丝 10% | `1A3C3C3C` | `#17181F` | 最轻的框线 |
| 轨道 20% | `333C3C3C` | `#1B1C22` | 滚动条轨道 |

> 描边永远是"灰色 + 低 alpha"，不是白色；白色只用于实体（旋钮/光标/图标）。

---

## 4. 元素 → 颜色映射

### 4.1 窗口外壳

| 元素 | 颜色 | 说明 |
|---|---|---|
| 外框底板 | `frame` + 圆角 6 | 86% 深蓝黑 |
| 外框描边 | `sheet_border`（24%） | 1px |
| 窗口阴影 | `0x99000000` | spread 16、6 层 |
| 遮罩背景 | 黑 `0x6E`（110/255） | 打开时压暗游戏画面 |

### 4.2 侧栏（导航）

| 元素 | 默认 | 悬停 | 选中 |
|---|---|---|---|
| 面板底（整列） | `panel`（44%） | — | — |
| 面板右分隔线 | `sheet_border`（24%，1px 竖线） | — | — |
| 品牌字 | `text`（"NEVER"）+ `accent`（"LOSE"） | — | — |
| 行背景 | 透明 | `hover` × hover 动画 | `card` |
| 行描边 | 无 | 无 | `card_border` @0x44 |
| 左侧标记 | — | — | `accentBar`（2.5×高-10，六段渐变 + 0x3C 光晕） |
| 图标 | `muted` | `mix(muted, item_text, hover)` | `accent` |
| 文字 | `item_text` | `mix(item_text, text, hover)` | `text` |
| 分组标题 | `caption` | — | — |
| 公告卡 | 底 `card@0xD2`、描边 `card_border@0x88`、标题 `caption`、正文 `muted`、左侧 `accent` 小方块 | — | — |

### 4.3 顶部栏（右半区）

| 元素 | 颜色 |
|---|---|
| 当前页标题竖条 | `accent`（2.5×12，圆角 1） |
| 当前页标题 | `text`（15px） |
| 分隔线（底边） | `sheet_border`（24%） |
| Save 按钮底 | `action` → `action_hovered`（悬停插值） |
| Save 按钮描边 | `mix(sheet_border, accent@0x77, hover)`；保存成功后整条变 accent 47% |
| Save 图标 | `mix(muted, text, hover)`；成功后 `accent` |
| Save 文字 | `mix(item_text, text, hover)`；成功后 `text` |
| 关闭 Chip 底 | `mix(field, field_hovered, hover)` |
| 关闭 Chip 描边 | `sheet_border` |
| 关闭图标 | `mix(muted, text, hover)` |

### 4.4 分组卡片（模块/组）

| 元素 | 颜色 |
|---|---|
| 卡片底板 | `card`（覆盖整个分组，含展开的设置区） |
| 启用态头部覆盖 | `mix(card, accent, 14%)` × toggle 动画 |
| 悬停覆盖 | `hover` × 0.8 × hover 动画 |
| 卡片描边 | `mix(card_border, accent@0x55, toggle)` |
| 启用标记 | `accent`（2.5×高-14，圆角 1.2） |
| 标题 | `mix(item_text, text, max(toggle×0.75, hover))` |
| 展开箭头 | `mix(muted, text, hover)`（8px） |
| 头部/内容分隔线 | `card_line`（47%） |

### 4.5 开关（Toggle）

| 部件 | 关 | 开 |
|---|---|---|
| 轨道 | `toggle_off` | `mix(toggle_off, accent, t)` |
| 描边 | `mix(sheet_border, accent@0xAA, t)`，alpha = `1 − 0.35t` | 同左（t=1 时为 accent 65%） |
| 旋钮 | 纯白 r=4 | 纯白 r=4 |

### 4.6 滑块 / 双端滑块

| 部件 | 颜色 |
|---|---|
| 轨道 | `slider_track`（4px 高、圆角 2） |
| 已填充 | `accent` |
| 填充光晕 | `accent` @0x33，两侧各外扩 1.5px |
| 圆点 | 纯白 r=3（悬停 4） |
| 圆点外圈光晕 | `accent`，alpha 70→160 随悬停 |
| 标签 / 数值 | `item_text` / `muted`（悬停升 `item_text`） |

### 4.7 下拉 / 步进框

| 部件 | 颜色 |
|---|---|
| 框底 | `field` → `field_hovered`（悬停插值） |
| 框描边 | `mix(sheet_border, accent@0x77, hover)` |
| 文本 | `mix(item_text, text, hover)` |
| 左右箭头 | `mix(muted, text, hover)`（8px） |

### 4.8 颜色选择器

| 部件 | 颜色 |
|---|---|
| 色块底槽 | `#282828`（40,40,40） |
| 色块内容 | 属性当前颜色 |
| 色块描边 | `sheet_border` |
| hex 文本 | `muted` |
| SV 面板 / 色相条描边 | `sheet_border` |
| 光标外圈 / 内圈 | 纯黑 / 纯白（r=4 / 3） |

### 4.9 键位绑定 / Chip

| 部件 | 颜色 |
|---|---|
| 键位 chip 底 | `field`（绑定中：`accent@0x55`） |
| 键位 chip 描边 | `sheet_border`（绑定中：`accent`） |
| 键位文字 | `item_text`（绑定中：`#FFFFFF`） |
| Hold chip 底 | `field@0xCC`（开：`accent@0x4A`） |
| Hold chip 描边 | `sheet_border`（开：`accent@0xAA`） |
| Hold 文字 | `muted`（开：`accent`） |
| "Hold" 标签 | `caption` |

### 4.10 按钮 / 列表 / 滚动条

| 元素 | 颜色 |
|---|---|
| 按钮底 | `action` → `action_hovered` |
| 按钮描边 | `mix(sheet_border, accent@0x66, hover×0.8)` |
| 按钮图标 | `mix(muted, accent, hover)` |
| 按钮文字 | `mix(item_text, text, hover)` |
| 列表项选中 | `card` + `accent` 2.5px 竖条 + 文字 `accent` |
| 列表项悬停 | `hover` |
| 列表项禁用 | 文字 `muted` |
| 滚动条轨道 | `sheet_border@0x33` |
| 滚动条滑块 | `accent@0xB4` |

### 4.11 工具提示

| 部件 | 颜色 |
|---|---|
| 底 | `sheet@0xF2`（95%） |
| 描边 | `sheet_border` |
| 阴影 | `0xCC000000`（spread 8） |
| 左侧竖条 | `accent`（2×高-10，圆角 1） |
| 文字 | `item_text`（13px） |

### 4.12 页脚 / 用户卡

| 部件 | 颜色 |
|---|---|
| 分隔线 | `sheet_border@0x2E` |
| 头像底 | `field` + `sheet_border` 描边 |
| 用户名 | `text`（15px） |
| UID / 积分 | `muted`（11px） |
| 角色 | `accent`（13px） |

### 4.13 图标

| 状态 | 颜色 |
|---|---|
| 未激活 | `muted` |
| 悬停 | `mix(muted, text, hover)` |
| 激活 | `accent` |
| 品牌字 | "NEVER" 用 `text`、"LOSE" 用 `accent` |

### 4.14 文字

| 层级 | 颜色 | 用在哪 |
|---|---|---|
| 一级 | `text` `#F2F2F2` | 标题、页名、启用项、按钮 hover |
| 二级 | `item_text` `#BDBDC2` | 标签、列表、正文 |
| 小标题 | `caption` `#5C5E66` | 分组标题、Hold 标签 |
| 辅助 | `muted` `#73737D` | 数值、hex、UID、积分、箭头 |
| 错误 | `error` `#FC8D8D` | 校验失败 |
| 强调 | `accent` | 选中项、状态值 |

---

## 5. 状态矩阵

| 状态 | 背景 | 描边 | 文字 | 图标 |
|---|---|---|---|---|
| 默认 | `card` / `field` | `sheet_border` 24% | `item_text` | `muted` |
| 悬停 | 叠 `hover` 18% | `accent` 47% | `text`（插值） | `text`（插值） |
| 激活/开启 | 叠 `accent` 14% | `accent` 33% | `text` | `accent` |
| 选中（列表） | `card` + accent 条 | `accent` 33% | `accent` | `accent` |
| 禁用 | 不变 / 降透明 | `sheet_border` 10% | `muted` | `muted` |
| 错误 | 不变 | `error` | `error` | `error` |
| 按下 | 同悬停（略深） | `accent` 55% | `text` | `accent` |

> 所有状态切换都用同一套"颜色插值 + alpha 插值"，不做描边加粗、不做尺寸跳变。

---

## 6. 叠色与合成

### 叠加顺序

```
游戏画面（压暗 43%）
  └ frame  86%  #05080F   → 实际 #04070D
      └ sheet  82%  #12121A   → 实际 #0F1018
          └ card  71%  #15151D   → 实际 #13141C
              └ field 47%  #212132  → 实际 #1A1A26
```

### 合成对照

| 目标 | 公式 | 实际色 |
|---|---|---|
| 窗口外框 | frame over #000 | `#04070D` |
| 侧栏面板 | panel over frame | `#090B10` |
| 内容板 | sheet over frame | `#0F1018` |
| 卡片 | card over sheet | `#13141C` |
| 启用卡片头部 | mix(card, accent, 14%) over sheet | `#191F34` |
| 输入框 | field over card | `#1A1A26` |
| 输入框悬停 | field_hovered over card | `#242430` |
| 悬停覆盖 | hover over card | `#1D1E27` |
| 开关关态 | toggle_off over card | `#05080F` |
| 滑块轨道 | slider_track over card | `#1C1E28` |
| 描边 | sheet_border over card | `#1D1D24` |
| 辅助文字 | muted over sheet | `#5D5E67` |

> 因为背景会随游戏画面变化，半透明色的"绝对观感"会轻微浮动；上表是叠在纯黑窗口底上的基准值。

---

## 7. 禁止使用（会破坏风格）

| ✗ 禁止 | 原因 |
|---|---|
| 纯黑 `#000` 大面积铺底 | 层次消失，显得廉价 |
| 纯白 `#FFFFFF` 正文 | 对比过强，刺眼 |
| 第二种彩色（绿/黄/红装饰） | NL 只有 accent + error |
| 彩色阴影 / 发光描边 | 偏离工程感 |
| 高 alpha（>60%）的描边 | 变成"卡片套框" |
| 纯色不透明卡片 | 丢失玻璃质感 |
| 文字外发光、霓虹字 | 典型"廉价外挂"视觉 |

---

## 8. 改色指南

| 想改 | 改哪里 |
|---|---|
| 强调色 | `NeverloseTheme.accent()`（接 `ClientTheme.getColor()`，默认 `#4F7DFF`） |
| 整体明暗 | `FRAME / PANEL / SHEET / CARD / FIELD` 五级底色 |
| 文字对比 | `TEXT / ITEM_TEXT / CAPTION / MUTED` |
| 描边轻重 | `SHEET_BORDER`（alpha 24%）及其 `withAlpha` 变体 |
| 阴影浓度 | `ClickGui` 中 `0x99000000`（窗口）/ `0xCC000000`（浮层） |
| 悬停强度 | `HOVER`（18%）与各处的 `mix(..., hover)` 系数 |
| 状态色 | `ERROR`（错误）、`TOGGLE_OFF`（关态） |

---

## 9. 速查（全部 hex）

```
底色   #05080F  #0F0F14  #12121A  #15151D  #212132  #373746  #4D4D57
按钮   #000000  #181818
开关   #05080F
滑轨   #333845
描边   #3C3C3C (24%)
分隔   #24262E (47%)
文字   #F2F2F2  #BDBDC2  #5C5E66  #73737D (78%)
状态   #FC8D8D (error)
强调   #4F7DFF  (alpha: B4 8A 77 66 55 4A 33 1F)
中性   #FFFFFF  #000000  #00000099  #000000CC
合成   #04070D  #090B10  #0F1018  #13141C  #1A1A26  #242430  #1D1E27  #1C1E28  #1D1D24  #5D5E67
```

![Neverlose V4 配色总表](img/nl-color-palette.png)
