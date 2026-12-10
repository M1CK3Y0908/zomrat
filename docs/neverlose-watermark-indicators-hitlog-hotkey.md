# Neverlose V4 · Watermark / Indicators / Hit Log / Hotkeys 四合一规范

> 取证对象：`F:\Download\neverlose (2).dll`
> 方法：本地化表 → 字符串池 → `.rdata` 描述表 → `.text` 交叉引用 → 渲染函数反汇编
> 标注：**【确证】**＝二进制直读；**【推断】**＝由模板/接口推得；**【建议】**＝复刻取值。
> 本文把水印、指示器、命中日志、按键列表四套窗口合并成一份，便于对照实现。

---

## 0. 取证索引

| 内容 | 位置 |
|---|---|
| Watermark 渲染函数 | `.text:0xC9C40–0xCB660`（6,688 B，23 条数值格式串） |
| `wm_*` / `wmi_*` 图标表 | `.rdata:0x5CE348`（25×24B）/ `0x6595C8`（22×24B） |
| 指示器图标注册表 | `.rdata:0x5D0650`（4×24B：`{字形, 名称, SVG}`），查找函数 `.text:0xCF290` |
| 指示器模板（13 条） | 本地化表 `indicator_*` |
| 命中日志模板（40+ 条） | 本地化表 `logevents_*` |
| 窗口通用设置 | `menu_windows_*`（line/background opacity、event logs、indicators） |
| 窗口位置键 | `event logs x/y/scale/theme`、`hotkey list x/y`、`spectator list side` |
| 按键列表配置 | `hotkey_list.*`、`window_hotkeylist*`、`window_allhotkeys*`、`widget_*` |
| 命中反馈配置 | `hitmarker.*`、`visuals_world_miscellaneous_hitmarker*` |
| 炸弹文字配置 | `bomb_text.*` |

---

## 1. 四个窗口共用的外观规范

### 1.1 窗口参数（确证）

- 全局外观：`menu_windows_lineopacity`（描边/线不透明度）、`menu_windows_backgroundopacity`（底板不透明度）。
- 独立定位：`event logs x` / `event logs y` / `event logs scale` / `event logs theme`；`hotkey list x` / `hotkey list y`；`spectator list side`（右）。
- 结论：这四个窗口都是**可拖动、可缩放、可换主题**的浮层，而不是固定 HUD。

### 1.2 视觉基线（与菜单一致，确证主题 + 建议尺寸）

| 项 | 值 |
|---|---|
| 字体 | 13px 正文，11px 次要（单位、原因） |
| 颜色 | `TEXT #F2F2F2` / `ITEM_TEXT #BDBDC2` / `MUTED #73737D` / `CAPTION #5C5E66` / `ACCENT #4F7DFF` / `ERROR #FC8D8D` |
| 底板 | `SHEET` @ 70–95%（由 `backgroundopacity` 调） |
| 描边 | 1px `#3C3C3C` @ 24%（由 `lineopacity` 调） |
| 圆角 | 4（窗口）/ 3（条目） |
| 行高 | 18–22px（density/scale 缩放） |
| 动画 | 淡入淡出 120–220ms；`Reduce Motion` 关闭位移 |
| 发光 | 仅 accent 元素（强度 = 源 alpha × 0.75） |

---

## 2. Watermark（水印）

### 2.1 组成（确证）

横条：`logo + 若干「图标 + 数值」`，23 个可开关项 + 3 个流量箭头 + 可选头像。

| 设置 | 取值 |
|---|---|
| `density` | `compact` / `default` / `spacious` |
| `position` | 6 锚点：左上 / 上中 / 右上 / 右下 / 下中 / 左下 |
| `displayavatar` | 开关 |
| `fpsstatistics` | `framerate` / `onepctlow` / `both`（+ `showfpsinstability`） |
| `ramdetails` | `percentage` / `fraction` / `both` |
| `showmaxcpuload` / `showmaxcpufrequency` | 开关 |
| `predictionunits` | `ms` / `ticks` / `both` |
| `additionalcolors` / `items_cpucores_colors` | 逐项配色 / 逐核心配色 |

### 2.2 项目与格式（确证）

| 项 | 图标 | 宽高比 | 格式 |
|---|---|---|---|
| Logo | `wm_logo`（640×512） | 1.25 | — |
| Username | `wm_username` 448 | 0.88 | 玩家名 |
| Preset | `wm_preset` 640 | 1.25 | 配置名 |
| Framerate | `wm_framerate` 448 | 0.88 | `%d FPS` / `%d FPS (1%%L)` / `%d FPS %d (1%%L)` |
| CPU Frequency | `wm_cpu_frequency` 512 | 1.00 | `%.2f GHz` / `%.2f / `（最大频率） |
| CPU Load | `wm_cpu_load` 512 | 1.00 | `%d%% CPU` / `%d%% / `（最大负载） |
| CPU Cores | `wm_cpu_cores` 512 | 1.00 | 每核心竖条 |
| GPU | `wm_gpu` 576 | 1.12 | `%d%% GPU` |
| Memory | `wm_memory` 576 | 1.12 | `%d%% MEM` / `%.1f / %.1f GB` / `… (%d%%)` |
| Time | `wm_time` 512 | 1.00 | `%02d:%02d`【推断】 |
| Delay | `wm_latency` 640 | 1.25 | `%d MS`；`VAR %d MS` |
| Server Address | `wm_server_address` 512 | 1.00 | `ip:port` |
| KD | `wm_kill_death` 512 | 1.00 | `%.2f` + ` KD` |
| Speed | `wm_speed` 512 | 1.00 | `%d SPEED` |
| Stability | `wm_stability` 512 | 1.00 | `VAR %d MS` |
| Delivery | `wm_delivery` 640 | 1.25 | `%.1f%% DLV ` |
| Connection | `wm_connection` 640 | 1.25 | `TIMED OUT` / `TIMING OUT %.1fS` |
| Packet Loss | `wm_packet_loss` 576 | 1.12 | `%.1f%% LOSS ` |
| Late Packets | `wm_late_packets` 512 | 1.00 | `%.1f%% LATE ` |
| Jitter | `wm_jitter` 640 | 1.25 | `%dMS JITTER ` |
| Input Timing | `wm_input_timing` 576 | 1.12 | `RCV %+.0f MS` |
| Prediction | `wm_prediction` 512 | 1.00 | `PRED %+.1f T` / `PRED %+.0f MS (%+.1fT)` / `PRED %+.0f MS` |
| Traffic | `wm_traffic` 576 | 1.12 | `%.2f / ` 或 `%d%% / ` + `%.0fB / %.1fM / %.0fK` + 箭头 |

**单位常量（确证）**：`1000 / 100 / 9.99`（B→K→M 与不进位保护）、`7.8125 = 1000/128`、`15.625 = 1000/64`（tick↔ms）、`0.35 / 0.65`（FPS 不稳定度平滑）。

### 2.3 建议布局【建议】

单行，左 logo；compact/default/spacious → 条高 18/22/26、内边距 6/8/10、图标 10/11/12、图标→文本 3/4/5、项间距 8/10/14；锚点距屏边 6–8px。

---

## 3. Indicators（指示器）

### 3.1 总览（确证）

- 总开关 `menu_windows_indicators`；受全局 `lineopacity` / `backgroundopacity` 控制【推断：是否复用同一参数未单独确证】。
- 图标注册表 4 项（`.rdata:0x5D0650`）：

| 名称 | 字形 | SVG |
|---|---|---|
| `gw_clock` | `U+E29E` | 时钟 512×512 |
| `gw_exclamation` | `U+F06A` | 圆形感叹号 512×512 |
| `gw_skull` | `U+F714` | 骷髅 448×512 |
| `gw_smoke` | `U+F760` | 烟团 640×512 |

### 3.2 模板（确证）

| 模板 | 场景 |
|---|---|
| `{site} - {time_left}` | C4 已安放（点位 + 倒计时） |
| `{site} - Planting` | 正在安放 |
| `{site} - Defused` | 已拆除 |
| `Defusing - {time}` | 拆弹中（无点位） |
| `{site} - Defusing - {time}` | 拆弹中（带点位） |
| `-{damage} HP` | C4 伤害飘字 |
| `Hostage - {time_left}s` | 人质救援倒计时 |
| `Slowdown` | 减速状态 |
| `Hit Chance Override` | 命中率覆盖生效 |
| `Min Damage Override` | 最小伤害覆盖生效 |

### 3.3 选项组（确证）

| 选项 | 含义 |
|---|---|
| `md_options` → `Display Value` | 最小伤害覆盖是否显示数值 |
| `dt_options` → `Hide If Restricted` | Double Tap 受限时隐藏 |
| `jb_options` → `Show Only On Fail` | JumpBug 仅在失败时显示 |
| `bomb_text.enabled` / `.text` / `.color` | 炸弹文字开关 / 自定义文本 / 颜色 |

### 3.4 建议样式【建议】

单行「图标 + `{状态} - {数值}`」；行高 20、图标 12、文本 13；已安放用 `accent`、已拆除用 `TEXT`、伤害用 `ERROR`、覆盖类用 `ITEM_TEXT`；倒计时每秒刷新，伤害飘字上漂 24px/1.2s 淡出（Reduce Motion 时原地淡出）。

---

## 4. Hit Log（命中日志 = Event Logs）

> 二进制中**没有** `hitlog` 独立键；命中日志就是 `logevents_*` + "Event Logs" 窗口（`menu_windows_eventlogs`）。另有 `hitmarker.*` 命中反馈与 `HUD Damage Indicator`（原版 HUD 的移除项）。

### 4.1 设置（确证）

| 键 | 含义 |
|---|---|
| `menu_windows_eventlogs` | 总开关 |
| `menu_windows_eventlogs_hideicons` | 隐藏条目图标 |
| `menu_windows_eventlogs_reducemotion` | 减少动效 |
| `event logs x / y / scale / theme` | 位置、缩放、主题 |

### 4.2 模板机制（确证）

`{name}` 占位符 + `^...^` 高亮区间：

```
Hit^{target}^in the^{hitgroup}^for^{damage}^damage ({health_left} health left)
```

- `^` 包裹的片段用强调色，其余用正文色 → 单行双色排版。
- 造成/受到伤害、未命中、购买、投票共用这套机制。

### 4.3 事件覆盖（确证）

| 类别 | 模板 |
|---|---|
| 造成伤害（枪） | `Hit^{target}^in the^{hitgroup}^for^{damage}^damage ({health_left} health left)` |
| 造成伤害（其他） | `Hurt^{target}^with^{weapon}^for^{damage}^damage (...)` |
| 受到伤害（枪） | `Got hit by^{attacker}^in the^{hitgroup}^for^{damage}^damage (...)` |
| 受到伤害（其他） | `Got hurt by^{attacker}^with^{weapon}^for^{damage}^damage (...)` |
| 受到伤害（通用） | `Took^{damage}^damage ({health_left} health left)` |
| 未命中 | `Missed shot due to^{reason}^` / `… ({additional})` |
| 判定不一致 | `Mismatched due to {reason} ({additional})` |
| 购买 | `{player} bought` / `{player} bought {weapon}` |
| 投票 | 踢人/换图/投降/暂停/恢复/回滚/准备/开始超时 + `Vote {result}` |

- 部位：`head / neck / chest / stomach / left arm / right arm / left leg / right leg / generic`
- 未命中原因（14）：`death / player death / event timeout / damage rejection / unregistered shot / prediction error / shootpos misprediction / hitchance misprediction / lagcomp misprediction / lagcomp failure / spread / occlusion / unknown / extrapolation`
- 附加：`hitgroup / damage / hit chance / prediction error / aim punch / force shot / manual shot`

### 4.4 命中反馈（`hitmarker.*`，确证键名）

`enabled / color / kill_color / lines / rotation / size / gap / thickness / converge / converge_time / drift / duration / fade_inner / fade_outer / glow / glow_size / glow_strength / outline / outline_color / outline_size`
另有 `2D Marker` / `3D Marker` / `Damage Marker` 三种形态。

### 4.5 建议样式【建议】

条目 18px、图标 12、正文 `ITEM_TEXT`、高亮 `accent`（负面事件 `ERROR`）、行距 2px、新条目 4px 上浮淡入 200ms、同屏最多 6–8 条。

---

## 5. Hotkeys（按键列表）

### 5.1 Hotkey List 窗口（确证）

| 配置键 | 含义 |
|---|---|
| `hotkey_list.enabled` | 窗口开关 |
| `hotkey_list.style` | `default` / `inverted`（反色） |
| `hotkey_list.right_aligned` | 右对齐 |
| `hotkey_list.dynamic_header` | 动态表头（随组名变化） |
| `hotkey_list.x` / `.y` | 位置 |

UI 设置项：`window_hotkeylist_settings_style(_default/_inverted)`、`_rightaligned`、`_dynamicheader`。

### 5.2 行内容与来源（确证）

- 行 = 功能名 + 键位（+ 绑定模式）【推断：来自 All Hotkeys 的列定义与列表文案】；`Display in Hotkey List` 控制单个功能是否进入列表。
- 绑定模式：`hold` / `toggle` / `always`（来自 "bad bind mode '%s' (hold, toggle or always)"）。
- 无按键显示 "no hotkey"；编辑提示 "hotkey edited"；「Paste Hotkeys」可整组粘贴。
- 武器组特殊规则：`[binds] weapon group: ragebot %s, legitbot %s (hotkeys of the other groups hidden)`【确证】—— 按键列表按武器组切换，非当前组隐藏。

### 5.3 All Hotkeys 窗口（确证）

`window_allhotkeys` 五列：`feature`（功能）/ `key`（按键）/ `mode`（模式）/ `visibility`（可见性）/ `newvalue`（新值）；配套 `New Hotkey` 弹窗、`##new_hotkey`、`##all_hotkeys`。

### 5.4 角落 Widget（确证）

`widget_hotkeys`（Hotkeys 小部件）、`widget_toggle_on` / `widget_toggle_off`（开关状态块）、`widget_spectators`（旁观者数）——是独立于窗口的 HUD 角落组件，图标风格与 4 个窗口一致。

### 5.5 建议样式【建议】

| 项 | 值 |
|---|---|
| 窗口宽 | 180–220px（内容自适应） |
| 标题行 | `caption` 11px，右侧显示当前组名 |
| 行高 | 18px；功能名 `ITEM_TEXT`，键位 chip `FIELD` 底 + `MUTED` 字 |
| 启用态 | 功能名 `TEXT`，左侧 2×12 `accent` 竖条 |
| 反色样式 | 底 `ACTION`、文字 `TEXT`（与 default 互换明暗） |
| 右对齐 | 键位列贴右、表头同步右对齐 |
| 动态表头 | 按当前武器组/页签替换标题 |

---

## 6. 复刻落地建议

1. **共用容器**：一个 `WindowPanel` 组件（底板 + 描边 + 标题 + 拖动 + x/y/scale + 不透明度参数），四套内容共用。
2. **Watermark**：数据驱动列表 + 格式化器（第 2 节的单位规则）。
3. **Indicators**：状态机驱动（C4/人质/覆盖类），模板替换 `{site}/{time}/{damage}`，单行渲染。
4. **Hit Log**：实现 `^` 切分器（高亮/正文两段），模板表来自 4.3；`hideicons`/`reducemotion` 两个开关。
5. **Hotkeys**：绑定数据源 = 模块键位表；行渲染复用设置行的 chip 样式；`style` 反色只交换底色/文字色。
6. **统一行动**：先做 `WindowPanel` 与字体/颜色常量，再依次落地四个窗口。

---

## 7. 边界

1. 四个窗口的**精确像素**（行高、内边距、标题高）在二进制中由 `scale` 与主题运行时计算，未以常量出现；本文尺寸为【建议】。
2. 指示器的屏幕坐标（屏幕中央/世界跟随）未确证，只确证了模板与开关。
3. `Hit Log` 没有独立键名，等价于 Event Logs；若后续版本新增独立 hitlog，需重新取证。
4. `^` 高亮使用的具体色槽未确证（建议 accent / error）。
