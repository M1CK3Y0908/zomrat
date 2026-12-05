# Neverlose V4 · 指示器 / 事件日志 / 视觉窗口功能规范

> 取证对象：`F:\Download\neverlose (2).dll`
> 方法：本地化表 → 字符串池 → `.rdata` 描述表 → `.text` 交叉引用 → 渲染函数反汇编
> 标注：**【确证】**＝二进制直接读到；**【推断】**＝由模板/接口推得；**【建议】**＝复刻取值。

---

## 0. 取证索引

| 内容 | 位置 |
|---|---|
| 指示器文案模板（13 条） | 本地化表 `indicator_*` |
| 指示器/窗口图标（4 个） | `.rdata:0x5D0650` 起，4 条 × 24B：`{ 字形, 名称, SVG }` |
| 图标查找函数 | `.text:0xCF290–0xCF31A`（按名称在表内线性查找） |
| 事件日志模板（40+ 条） | 本地化表 `logevents_*` |
| 窗口通用设置 | 本地化表 `menu_windows_*` |
| ESP 预览设置 | 本地化表 `visuals_preview_*` |
| HUD 功能 | `group_visuals_world_hud`（准星/击杀提示/散布覆盖/雷达/开镜/计分板） |

**图标表内容（确证）**

| 名称 | 字形 | SVG |
|---|---|---|
| `gw_clock` | `U+E29E`（自定义 PUA 字形） | 时钟图标（512×512） |
| `gw_exclamation` | `U+F06A` | 圆形感叹号（512×512） |
| `gw_skull` | `U+F714` | 骷髅（448×512） |
| `gw_smoke` | `U+F760` | 烟团（640×512） |

---

## 1. 指示器（Indicators）

### 1.1 总览

- 总开关：`menu_windows_indicators`（**Indicators**）。
- 与所有窗口共用两个外观参数：`menu_windows_lineopacity`（线不透明度）、`menu_windows_backgroundopacity`（背景不透明度）——说明这批窗口有统一的底板/描边不透明度控制【推断：指示器是否复用同一参数未单独确证】。
- 13 条指示器相关键，分为四类：**C4 状态、C4 伤害、人质救援、功能状态**。

### 1.2 模板与语义（确证）

| 键 | 模板 | 场景 | 示例渲染 |
|---|---|---|---|
| `indicator_bomb_planted` | `{site} - {time_left}` | 炸弹已安放，显示点位与倒计时 | `B - 0:37` |
| `indicator_bomb_planting` | `{site} - Planting` | 正在安放 | `A - Planting` |
| `indicator_bomb_defused` | `{site} - Defused` | 已拆除 | `A - Defused` |
| `indicator_bombdefusing_text` | `Defusing - {time}` | 拆弹中（不显示点位） | `Defusing - 3.2` |
| `indicator_bombdefusing_text_site` | `{site} - Defusing - {time}` | 拆弹中（显示点位） | `B - Defusing - 3.2` |
| `indicator_bomb_damage` | `-{damage} HP` | 炸弹伤害飘字 | `-37 HP` |
| `indicator_hostagerescue_text` | `Hostage - {time_left}s` | 人质救援倒计时 | `Hostage - 12s` |
| `indicator_slowdown` | `Slowdown` | 减速状态提示 | `Slowdown` |
| `indicator_hitchanceoverride` | `Hit Chance Override` | 命中率覆盖生效 | `HC 68%`【推断数值后缀】 |
| `indicator_minimumdamageoverride` | `Min Damage Override` | 最小伤害覆盖生效 | `MD 45`【推断数值后缀】 |
| `indicator_minimumdamageoverride_displayvalue` | `Display Value` | 是否显示覆盖数值 | 开关 |
| `indicator_jumpbug_showonlyonfail` | `Show Only On Fail` | JumpBug 成功时隐藏、仅失败显示 | 开关 |
| `indicator_doubletap_hideifrestricted` | `Hide If Restricted` | Double Tap 受限时隐藏指示 | 开关 |

**版式含义**：`{site} - {time_left}` 这类模板说明指示器是**单行文本**，第一段是状态（点位/动作），第二段是数值/倒计时；分隔符固定为 `" - "`。`{site}` 取 `A`/`B`（炸弹点位）。

### 1.3 图标与配色（推断 + 建议）

- 图标取自 1.0 的 4 个 `gw_*`，按语义推断：
  - `gw_clock` → C4 倒计时/拆弹倒计时
  - `gw_skull` → C4 伤害（`-{damage} HP`）
  - `gw_exclamation` → 状态警告（Slowdown / JumpBug 失败 / DT 受限）
  - `gw_smoke` → 烟雾相关提示（`SMOKE` 字样在二进制中与 `-%d HP` 相邻，属于同一段落）
- 配色【建议】沿用主题：
  - 已安放/拆弹中：`accent`（紧张感）
  - 已拆除/安全：`TEXT`
  - 伤害：`ERROR #FC8D8D`
  - 功能覆盖（HC/MD/DT）：`ITEM_TEXT`
- 底板【建议】：`SHEET @ 85%` + 1px `SHEET_BORDER` + 圆角 4；`lineopacity`/`backgroundopacity` 两个全局滑杆对应描边与底板的 alpha。

### 1.4 建议尺寸（【建议】）

| 元素 | 值 |
|---|---|
| 行高 | 20px（density 跟随窗口） |
| 图标 | 12px，与文本间距 5px |
| 文本 | 13px（数值 13px、`- HP` 单位 11px） |
| 内边距 | 左右 7、上下 4 |
| 倒计时刷新 | 每 100ms 重排；`{time_left}` 用整秒 |
| 伤害飘字 | 从命中点向上漂移 24px、1.2s 淡出（Reduce Motion 时改为原地淡出） |

---

## 2. 事件日志（Event Logs）

### 2.1 设置（确证）

| 键 | 含义 |
|---|---|
| `menu_windows_eventlogs` | 事件日志总开关 |
| `menu_windows_eventlogs_hideicons` | 隐藏每条事件的图标 |
| `menu_windows_eventlogs_reducemotion` | 减少动效（淡入不位移） |

### 2.2 模板机制（确证）

模板中同时存在两种记号：

```
Hit^{target}^in the^{hitgroup}^for^{damage}^damage ({health_left} health left)
     ↑ 高亮区间 ↑      ↑ 高亮 ↑        ↑ 高亮 ↑
```

- `{name}`：占位符，运行时替换（目标、部位、伤害、剩余血量、武器、原因……）。
- `^...^`：**高亮区间标记**——被 `^` 包裹的片段用强调色绘制，其余用正文色。这就是 NL 事件日志"关键词变色"的实现方式。
- 由此可推出排版规范：同一行内至少两级颜色（正文 `ITEM_TEXT` + 高亮 `accent`/`TEXT`），靠模板内嵌标记实现，而不是固定分栏。

### 2.3 事件分类与模板（确证）

| 类别 | 模板（原文） |
|---|---|
| 造成伤害（枪械） | `Hit^{target}^in the^{hitgroup}^for^{damage}^damage ({health_left} health left)` |
| 造成伤害（其他） | `Hurt^{target}^with^{weapon}^for^{damage}^damage ({health_left} health left)` |
| 受到伤害（枪械） | `Got hit by^{attacker}^in the^{hitgroup}^for^{damage}^damage ({health_left} health left)` |
| 受到伤害（其他） | `Got hurt by^{attacker}^with^{weapon}^for^{damage}^damage ({health_left} health left)` |
| 受到伤害（通用） | `Took^{damage}^damage ({health_left} health left)` |
| 未命中 | `Missed shot due to^{reason}^` / `...^({additional})` |
| 命中判定不一致 | `Mismatched due to {reason} ({additional})` |
| 购买 | `{player} bought`（控制台：`{player} bought {weapon}`） |
| 投票 | `{player} voted {option}`、`{player} called a vote to kick {victim}`、`... change the map to^{map}^`、`... to^surrender^`、`... to^pause match^` … |
| 投票结果 | `Vote {result}`（`passed` / `failed`） |

**命中部位**（确证）：`head` / `neck` / `chest` / `stomach` / `left arm` / `right arm` / `left leg` / `right leg` / `generic`。

**未命中原因**（确证，共 14 种）：`death`、`player death`、`event timeout`、`damage rejection`、`unregistered shot`、`prediction error`、`shootpos misprediction`、`hitchance misprediction`、`lagcomp misprediction`、`lagcomp failure`、`spread`、`occlusion`、`unknown`、`extrapolation`。

**附加信息**（确证）：`hitgroup: {hitgroup}`、`damage: {damage}`、`hit chance: {hitchance}%`、`prediction error`、`aim punch`、`force shot`、`manual shot`。

### 2.4 视觉规范（推断 + 建议）

| 项 | 建议 |
|---|---|
| 条目高度 | 18px（Reduce Motion 不变） |
| 图标 | 12px（`hideicons` 可关） |
| 文本 | 13px；正文 `ITEM_TEXT`，高亮 `accent`；负面事件高亮 `ERROR` |
| 行距 | 2px |
| 底板 | 每条可选 `SHEET @ 70%` 或整列一块底板；`backgroundopacity` 控制 |
| 入场 | 新条目从下方 4px 淡入 + 200ms；超过 6 条旧条目淡出 |
| 颜色语义 | 造成伤害 → accent；受到伤害 → error；未命中 → muted（原因高亮 caption）；投票/购买 → item_text |

---

## 3. 其他视觉窗口功能

### 3.1 ESP 预览面板（`visuals_preview_*`，确证）

菜单内嵌的实时预览，用于编辑 ESP 外观：

- 分类：`Main` / `Flags` / `Weapon` / `Aimbot` / `Extensions`。
- 文本：`Font` 4 种（`Regular` / `Small` / `Monospace` / `Bold`）、`Case` 3 种（默认/大写/小写）。
- 元素：`Bounding Box`、`Name`（含 `Draw Avatar`）、`Health Bar`、`Ammo Bar`、`Readiness Bar`、`Skeleton`、`Unarmored`（可独立配色：无甲/无头盔）。
- 生命条：`Expected Damage`（HE/Bomb/Molotov/Inferno 四种来源的预测掉血）、`Pulse Color` + `Pulse Start/Peak`（受伤脉冲动画）、`Inherit`/`Custom` 颜色。
- 缩放：`Universal DPI Scaling`（关闭时各 ESP 项独立缩放）。

> 这一块是"菜单里的视觉功能窗口"，布局与菜单其他分组一致（卡片 + 设置行），不需要额外风格。

### 3.2 屏外箭头（`visuals_enemies_options_offscreenarrow`，确证）

| 设置 | 含义 |
|---|---|
| `size` | 箭头尺寸 |
| `radius` | 距屏幕中心的半径 |
| `color_background` | 箭头底色 |
| `color_shadow` | 阴影色 |
| 提示 | "Show arrows pointing to enemies outside screen bounds" |

【建议】箭头本体用 `accent`，底色 `SHEET @ 80%`，阴影 `0xCC000000`；尺寸 18–24px、半径 120px（跟随分辨率缩放）。

### 3.3 弹着点效果（`visuals_world_miscellaneous_bulletimpacts_*`，确证）

- 形状：`rounding`（圆角）、`shadow`（发光）、`scale`。
- 透明度：`fillopacity` / `outlineopacity` / `glowopacity`。
- 颜色：`clientcolor` / `servercolor`（客户端侧与服务端侧两套）。
- 火花：`sparks`（开关）、`sparks_color`、`sparks_glow`、`sparks_radius`、`sparks_count`、`sparks_spread`、`sparks_height`、`sparks_lifetime`。

### 3.4 HUD 组（`group_visuals_world_hud`，确证存在）

- 准星（`crosshairs`）：强制狙击准星、持 C4/开镜/持雷/持刀时的显隐、穿透指示（`penetration`：base/on target/penetrable 三色）。
- 击杀提示（`deathnotices`）：隐藏队友助攻、保留提示（击杀 / 击杀+助攻 / 关）。
- 散布覆盖（`inaccuracyoverlay`）：fade offset、跟随后坐、反向淡出、仅开镜。
- 雷达（`radar`）：揭示敌人/炸弹/人质、覆盖玩家角度。
- 开镜覆盖（`scopeoptions`）：样式（default/glow/lines/none）、宽高比、偏移、旋转（none/tilted）、选择边（上/下/左/右）、尺寸、散布缩放。
- 计分板（`scoreboard`）：透明度、宽度、装备显示（护甲/炸弹/拆弹器/手雷/刀/主武器/副武器/电击枪…）、揭示金钱、揭示段位。

### 3.5 窗口类元素（与上一份文档互补）

| 窗口 | 关键设置 |
|---|---|
| Tooltip | `window_tooltip` |
| About | `window_about` + branch/updated/license/legal/report issue/username |
| Chat | `window_chat` + message/send/friend code |
| Hotkey List | `window_hotkeylist` + 样式（default/inverted）+ 动态表头 + 右对齐 |
| All Hotkeys | `window_allhotkeys` 五列：feature/key/mode/visibility/new value |
| Spectator List | `window_spectatorlist` |
| Watermark | 见 `docs/neverlose-watermark-window-spec.md` |

---

## 4. 通用视觉规范（窗口类共用）

| 项 | 值 |
|---|---|
| 字体 | 13px 基准（数值/正文），11px 次要（单位、原因） |
| 颜色 | 沿用 21 槽主题：`TEXT`/`ITEM_TEXT`/`MUTED`/`CAPTION`/`ACCENT`/`ERROR` |
| 底板 | `SHEET` @ 82–95%，透明度由 `backgroundopacity` 控制 |
| 描边 | 1px `#3C3C3C` @ 24%，`lineopacity` 控制 |
| 圆角 | 4（窗口类）/ 5（卡片类） |
| 发光 | 仅 accent 元素；强度 = 源 alpha × 0.75 |
| 动画 | 全部淡入淡出，120–220ms，cubic ease-out；`Reduce Motion` 关闭位移 |
| 图标 | 12–14px，颜色随文字层级（muted → item_text → accent） |

---

## 5. 复刻建议（Zomrat）

1. **指示器**：做一个 `IndicatorOverlay`，数据源是 C4/人质状态机；渲染单行「图标 + `{site} - {time}`」；颜色按状态；伤害飘字单独走 particle。
2. **事件日志**：实现 `^...^` 解析（切分成高亮/普通 span），模板用 2.3 的表；伤害/未命中/投票三类默认开启。
3. **窗口通用项**：`lineopacity` / `backgroundopacity` 做成两个滑杆，作用于所有窗口底板与描边。
4. **ESP 预览**：若要做，按 3.1 的条目建预览卡片，字体/大小写/条形/骨架与真实 ESP 共用同一套渲染参数。
5. **屏外箭头 / 弹着点**：可直接复用现有 2D 图元层（圆角、发光、两套颜色）。

---

## 6. 边界

1. 指示器的**具体坐标**（屏幕中心下方/上方、世界坐标跟随）未在二进制中以常量出现，本文只确证了模板与开关；布局部分为【推断】。
2. `hc`/`md` 覆盖生效时是否追加数值后缀（如 `HC 68%`）属于推断——模板只有文案，没有格式串证据。
3. 事件日志的 `^` 高亮具体取哪个色槽（accent 还是 text）未确证；本文建议 accent，负面事件用 error。
