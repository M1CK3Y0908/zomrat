# Neverlose V4 · Watermark 及窗口类元素设计规范

> 取证对象：`F:\Download\neverlose (2).dll`（SHA-256 `1F6FC3AC…F117F99756`）
> 方法：字符串池定位 → `.text` 交叉引用 → 函数反汇编 → `.rdata` 数据表结构解析
> 标注约定：**【确证】**＝二进制里直接读到；**【推断】**＝由数据/调用约定推得，未逐个像素验证。

---

## 0. 取证结果索引

| 内容 | 位置 | 说明 |
|---|---|---|
| Watermark 渲染函数 | `.text:0xC9C40 – 0xCB660`（6,688 B） | 引用全部 23 条数值格式串，逐个组装每项文本 |
| `wm_*` 图标表 | `.rdata:0x5CE348`，25 条 × 24 B | `{ id, SVG 指针, 图标字形编号 }`；含 3 个流量箭头，第三字段语义未完全确证 |
| `wmi_*` 图标表 | `.rdata:0x6595C8`，22 条 × 24 B | `{ id, SVG 指针, viewBox 宽度 float }`（高度统一 512） |
| 水印设置本地化表 | `.rdata:0x77E9D0`（37 条）、`0x783C20`（24 条） | `{ 设置 id, 显示文案 }` |
| Logo 资源 | `.rdata` 字符串 `wm_logo` + 两个 SVG（640×512 / 448×512） | 云朵造型品牌 mark |
| 关键浮点常量 | 水印函数内 | `1000` `100` `9.99` `0.5` `2.0` `0.01` `0.35` `0.65` `7.8125` `15.625` |

**常量含义（确证）**

| 常量 | 含义 |
|---|---|
| `7.8125` | `1000 / 128` → 128 tick 服务器的 tick↔毫秒换算 |
| `15.625` | `1000 / 64` → 64 tick 服务器的换算 |
| `1000` / `100` / `9.99` | 字节→K/M、百分比、以及"9.99 不进位"的显示阈值 |
| `0.35` / `0.65` | FPS 不稳定度（1% low 平滑）插值权重 |
| `0.5` / `2.0` / `0.01` | 单位换算与最小可见阈值 |

> **局限**：水印的像素级内边距、行高、图标尺寸与具体颜色槽，在渲染时由 `menu_scale` / 密度档 / 主题共同计算，没有以常量形式出现在二进制里。本文第 3、4 节中凡涉及这些值的地方均标注【推断】或【复刻建议】。

---

## 1. Watermark 的组成（确证）

水印是一个**可逐项开关的横条**：`logo + 若干「图标 + 数值」项`，可选头像，可换 6 个屏幕锚点、3 档密度。

### 1.1 设置项（确证，全部来自 `window_watermark*`）

| 设置 | 取值 | 说明 |
|---|---|---|
| `window_watermark` | 开关 | 水印总开关 |
| `density` | `compact` / `default` / `spacious` | 密度三档，影响行高与项间距 |
| `position` | Top-Left / Top-Center / Top-Right / Bottom-Right / Bottom-Center / Bottom-Left | **6 个锚点**，无左侧中部/右侧中部 |
| `displayavatar` | 开关 | 显示玩家头像（头像与 logo 二选一或并存未确证） |
| `fpsstatistics` | `framerate` / `onepctlow` / `both` | FPS 显示：帧率 / 1% Low / 两者 |
| `showfpsinstability` | 开关 | FPS 波动指示（用 0.35/0.65 平滑） |
| `ramdetails` | `percentage` / `fraction` / `both` | 内存显示：百分比 / 已用-总量 / 两者 |
| `showmaxcpuload` | 开关 | 显示 CPU 最大核心负载（`%d%% / `） |
| `showmaxcpufrequency` | 开关 | 显示 CPU 最大频率（`%.2f / `） |
| `predictionunits` | `ms` / `ticks` / `both` | 预测提前量单位 |
| `additionalcolors` | 开关 | 每项独立配色 |
| `items_cpucores_colors` | 颜色组 | 每个 CPU 核心的条形颜色 |

### 1.2 项目清单、图标与数值格式（确证）

顺序为设置面板登记顺序；`图标宽高比` 来自 `wmi` 表的 viewBox 宽度（高度均为 512）。

| # | 项（设置文案） | 开关 id | 图标 | 宽高比 | 数值格式 | 特殊状态 |
|---|---|---|---|---|---|---|
| — | Logo | `items_logo` | `wm_logo`（640×512） | 1.25 | 无文本 | 云朵品牌 mark |
| 1 | Username | `items_username` | `wm_username` 448 | 0.88 | 直接显示玩家名 | — |
| 2 | Preset | `items_preset` | `wm_preset` 640 | 1.25 | 当前配置名 | — |
| 3 | Framerate | `items_framerate` | `wm_framerate` 448 | 0.88 | `%d FPS`<br>`%d FPS (1%%L)`<br>`%d FPS %d (1%%L)` | 1% Low 用括号；开启 instability 时附带波动 |
| 4 | CPU Frequency | `items_cpufrequency` | `wm_cpu_frequency` 512 | 1.00 | `%.2f GHz`（单值）<br>`%.2f / `（最大频率前缀） | `showmaxcpufrequency` |
| 5 | CPU Load | `items_cpuload` | `wm_cpu_load` 512 | 1.00 | `%d%% CPU`<br>`%d%% / `（最大负载前缀） | `showmaxcpuload` |
| 6 | CPU Cores | `items_cpucores` | `wm_cpu_cores` 512 | 1.00 | 每核心一条竖条 | 颜色可逐核心配置 |
| 7 | GPU Load | `items_gpuload` | `wm_gpu` 576 | 1.12 | `%d%% GPU` | — |
| 8 | Memory Load | `items_memoryload` | `wm_memory` 576 | 1.12 | `%d%% MEM`<br>`%.1f / %.1f GB`<br>`%.1f / %.1f GB (%d%%)` | RAM 三档 |
| 9 | Time | `items_time` | `wm_time` 512 | 1.00 | `%02d:%02d`【推断：该格式串存在且被独立时间函数引用】 | 本地时间 |
| 10 | Delay | `items_latency` | `wm_latency` 640 | 1.25 | `%d MS` | 另含 `VAR %d MS`（抖动） |
| 11 | Server Address | `items_serveraddress` | `wm_server_address` 512 | 1.00 | `ip:port` | 例：`155.133.248.39:27028` |
| 12 | KD Ratio | `items_kd` | `wm_kill_death` 512 | 1.00 | `%.2f` + ` KD` | 两位小数 |
| 13 | Speed | `items_speed` | `wm_speed` 512 | 1.00 | `%d SPEED` | 整型 |
| 14 | Server Stability | `items_var` | `wm_stability` 512 | 1.00 | `VAR %d MS` | 网络抖动均方 |
| 15 | Delivery Issues | `items_loss` | `wm_delivery` 640 | 1.25 | `%.1f%% DLV ` | 1 位小数 |
| 16 | Connection Status | `items_connectivityissues` | `wm_connection` 640 | 1.25 | `TIMED OUT`<br>`TIMING OUT %.1fS` | 超时/倒计时两种态 |
| 17 | Packet Loss | `items_packetloss` | `wm_packet_loss` 576 | 1.12 | `%.1f%% LOSS ` | 1 位小数 |
| 18 | Late Packets | `items_latepackets` | `wm_late_packets` 512 | 1.00 | `%.1f%% LATE ` | 1 位小数 |
| 19 | Network Jitter | `items_networkjitter` | `wm_jitter` 640 | 1.25 | `%dMS JITTER ` | 整型，单位紧贴数字 |
| 20 | Input Timing | `items_inputtiming` | `wm_input_timing` 576 | 1.12 | `RCV %+.0f MS` | 带正负号 |
| 21 | Prediction Lead | `items_predictionlead` | `wm_prediction` 512 | 1.00 | `PRED %+.1f T`<br>`PRED %+.0f MS (%+.1fT)`<br>`PRED %+.0f MS` | 单位三档，tick↔ms 用 7.8125 / 15.625 |
| 22 | Network Traffic | `items_networktraffic` | `wm_traffic` 576 | 1.12 | `%.2f / ` 或 `%d%% / ` + `%.0fB / %.1fM / %.0fK` + 箭头 | 3 个方向箭头：`wm_arrow_up` / `wm_arrow_down` / `wm_arrows_up_down` |

> 注意两个"带前导空格"的格式（` %d%% CPU`、` %.2f GHz`）与 ` KD` 的写法：说明这些值是**直接拼接到图标后面的同一串文本**里，而不是单独一列。

### 1.3 每个项的结构（确证 + 推断）

【确证】每项由「图标 + 一段格式化文本」组成，文本里已包含单位/前缀（FPS/MS/GHz/DLV/…）。
【推断】图标与文本之间是固定的小间距（由格式串的前导空格与 `' '` 常量辅助），项与项之间用等距间隔而非可见分隔符（字符串池中没有 `|`、`│`、`·` 这类分隔符）。

---

## 2. 数值与排版规则（确证）

| 类别 | 规则 |
|---|---|
| 字节 | `< 1000` → `%.0fB`；`< 1000×1000` → `%.0fK`；否则 `%.1fM`；阈值保护 `9.99`（避免 9.99→10.0 的进位跳动） |
| 百分比 | 负载类用整型 `%d%%`；问题率类（DLV/LOSS/LATE）用 1 位小数 `%.1f%%` |
| 内存 | 三种：`%d%% MEM`、`%.1f / %.1f GB`、`%.1f / %.1f GB (%d%%)` |
| 频率 | `%.2f GHz`；最大频率时前面拼 `%.2f / ` |
| 延迟 | `%d MS`；抖动 `VAR %d MS` |
| 预测 | ticks：`PRED %+.1f T`；ms：`PRED %+.0f MS`；同时：`PRED %+.0f MS (%+.1fT)`；接收侧 `RCV %+.0f MS` |
| 时间 | `%02d:%02d`（24h） |
| 流量 | 值 + 单位（B/K/M）+ 方向箭头，前缀可为 `%.2f / `（数值）或 `%d%% / `（占比） |
| 连接 | 断开：`TIMED OUT`；倒计时：`TIMING OUT %.1fS` |

---

## 3. 布局规范（【推断】+【复刻建议】）

二进制中没有可直接读取的像素常量，以下依据"单行横条 + 6 锚点 + 3 密度"的接口约定给出可落地规格。

```
┌──────────────────────────────────────────────────────────────┐
│ [logo]  [icon] 240 FPS (198)   [icon] 12 MS   [icon] 3.2% LOSS │
└──────────────────────────────────────────────────────────────┘
   左侧 logo / 头像，随后逐项：图标 + 值，项间等距
```

| 参数 | compact | default | spacious（复刻建议） |
|---|---|---|---|
| 条高 | 18px | 22px | 26px |
| 条内边距（左右） | 6px | 8px | 10px |
| 图标尺寸 | 10px | 11px | 12px |
| 图标→文本间距 | 3px | 4px | 5px |
| 项间距 | 8px | 10px | 14px |
| 分隔（可选） | 1px `#3C3C3C` 18% 竖线，上下留 4px | 同左 | 同左 |

- 锚点 = 屏幕 6 个位置（左上/上中/右上/右下/下中/左下），与屏幕边缘的边距建议 6–8px（随 `menu_scale` 缩放）。
- 头像（若开启）与 logo 同高，圆角 2–3px，右侧留 6px。
- 文本基线：整条垂直居中；所有项同一行。
- 字号：数值 13px（与菜单正文一致），单位/前缀可由格式串内联；如需区分，可把单位降到 11px。

---

## 4. 颜色规范

【确证】水印的配色来自菜单主题（21 槽位），并可被 `additionalcolors` / `items_cpucores_colors` 覆盖。
【推断】具体槽位映射如下（与菜单元素语义一致）：

| 元素 | 颜色 | 依据 |
|---|---|---|
| logo / 品牌 | `accent` `#4F7DFF` | 与菜单品牌字一致 |
| 用户名 / 主数值 | `text` `#F2F2F2` | 一级强调 |
| 图标 / 常规项 | `item_text` `#BDBDC2` | 与菜单标签一致 |
| 单位 / 前缀（MS、FPS、GHz） | `muted` `#73737D` | 次级文字 |
| 正常状态 | 保持上述灰阶 | — |
| 警告（LOSS / LATE / DLV / JITTER 超阈值） | `error` `#FC8D8D` | 主题错误色 |
| 连接超时 `TIMED OUT` | `error` `#FC8D8D`；倒计时可用 `accent` | — |
| CPU 每核心条 | 逐核心自定义（默认渐变到 accent） | `items_cpucores_colors` |
| 背景 | 【未确证】可能无底板（纯文字），如需复刻建议 `sheet` @40–60% + 1px `#3C3C3C` @24% + 圆角 3 | — |

---

## 5. 其他窗口类元素（确证字段）

| 元素 | 键 / 子项 | 说明 |
|---|---|---|
| Tooltip | `window_tooltip` | 悬停提示窗口；沿用菜单的 `sheet@95%` + 1px 边 + accent 左条 |
| Chat | `window_chat`、`window_chat_message`、`window_chat_sendmessage`、`window_chat_sendfriendcode`、`window_chat_friendscodecopied` | 游戏内聊天窗口，含发送消息/好友码 |
| Hotkey List | `window_hotkeylist` | 按键列表窗口 |
| ↳ 样式 | `window_hotkeylist_settings_style` = `default` / `inverted` | 两种配色（反色） |
| ↳ 表头 | `..._dynamicheader`（动态表头）、`..._rightaligned`（右对齐） | 布局选项 |
| All Hotkeys | `window_allhotkeys`，列：`_feature` / `_key` / `_mode` / `_visibility` / `_newvalue` | 全量按键表，5 列 |
| Spectator List | `window_spectatorlist` | 旁观者列表 |
| About | `window_about`，子项：`_branch`（分支）/`_legal`/`_license`/`_reportissue`/`_updated`/`_username` | 关于窗口，展示构建分支、许可、反馈入口、更新时间、用户名 |

> 这些窗口共用菜单的字体（13px）、主题色与圆角/描边体系；具体像素布局同样属于运行时布局，未在二进制中以常量出现。

---

## 6. 复刻落地建议（Zomrat）

1. **数据驱动**：按 1.2 的表建 `enum WatermarkItem`，每项带 `{ iconGlyph, formatId, defaultEnabled, colorSlot }`。
2. **格式化器**：实现第 2 节的单位阶梯与 tick 换算；`7.8125` / `15.625` 做成常量。
3. **布局**：单行 `HStack`，按密度档取值（第 3 节表），6 锚点 + 8px 边距。
4. **颜色**：复用 `NeverloseTheme` 的 `TEXT / ITEM_TEXT / MUTED / ACCENT / ERROR`；警告项做阈值变色（如 LOSS > 1%、JITTER > 20ms 用 `ERROR`）。
5. **图标**：`wm_*` 的 SVG 已随分析导出到 `D:\Minecraft\_nl_analysis\svg_assets\`；复刻可改用同一批 FontAwesome 同义字形（更省包体）。
6. **默认开启建议**：`logo`、`username`、`fps`、`cpu_load`、`gpu_load`、`memory_load`、`time`、`latency`（NL 的常用组合）。

---

## 7. 已知边界

1. 水印的**像素级**内边距/字号/图标尺寸、以及**是否带底板**，二进制里没有独立常量（随 `menu_scale`、密度档、主题运行时计算），需在游戏内实测或继续逆向渲染入口（`0xCD2F0` 一带的 item 绘制函数）。
2. 水印颜色槽的具体分配未逐项确证，第 4 节为按菜单语义推断；`additionalcolors` 的存在说明每项颜色可被用户覆盖。
3. `wm_logo` 后面还有第二个 448×512 的 SVG（造型不同），用途未确证（可能是 logo 的另一形态或"连接异常"标记）。
