# Neverlose V4 界面规格书（逆向整理 + Zomrat 复刻对照）

> 参考样本：`F:\Download\neverlose (2).dll`
> SHA-256：`1F6FC3AC50BBFB86D8F059C343B00AAC0B81ED993C46461243EE68F117F99756`
> UI 技术栈：Dear ImGui 1.93.0 WIP (19297) + `imgui_impl_dx11` + `imgui_impl_win32`，静态链接，自绘 SDF 图元层。
> 本文所有"确证"数据都来自二进制本体（主题表、着色器源码字符串、字符串池、RTTI）；标注"复刻值"的是本客户端（Zomrat）为落地而选定的数值，不是从 DLL 中直接读出的常量。

---

## 0. 一页速览

| 项目 | 结论 |
|---|---|
| 字体 | ImGui 内置 **13px 像素字体图集**（同时内嵌 `ProggyClean.ttf`、`ProggyForever.ttf`）；菜单**没有**调用 `AddFontFromFileTTF` 加载外部字体 |
| 字号 | 基准 13px；整体受 `menu_scale`、`widgets_scale` 缩放键控制；图标走 SVG/FA 字形 |
| 圆角 | 不是普通圆角，是 **超椭圆（squircle）SDF**：`n = 2 + 3.6 × smoothing`，半径再除以 `max(1 − 0.6 × smoothing, 0.01)` |
| 阴影 | SDF 阴影：`falloff = 1 − smoothstep(saturate((d + size/2) / size))`，绘制范围 `reach = size/2 + 偏移 + 2px` |
| 发光 | 同一图元系统里的"发光"分支：accent bar 六段渐变 + `0.75 × alpha` 外发光；另有偏移发光、内发光两种模式 |
| 颜色 | 21 个语义槽位的默认主题表（`.text:0x33C4D0`），accent 默认 `#4F7DFF` |
| 动画 | 全部是"fade"语义：`menu_fade`、`header_tab_fade`、`tab_hover`、`row_hover`、`glyph_hover`… |
| 图标 | 54 个自带 `nl_glyph_*` SVG + FontAwesome `fa_*` 回退 |
| 结构 | 数据驱动：6 个 Tab / 约 45 个 Group / 888 个控件 / 207 条 tooltip / 1582 条本地化 |
| 窗口尺寸 | 由设置项控制（`menu_scale`、`widgets_scale`、`menu_height`），**基准像素值未以常量形式出现在二进制中**（很可能在加密配置 `.nlprof` 里） |

---

## 1. 字体与文字

### 1.1 字体来源（确证）

- 二进制内嵌两套 ImGui 默认字体：`ProggyClean.ttf`、`ProggyForever.ttf`（ImGui 1.93 自带图集，压缩后静态链接）。
- 菜单本体**没有**任何 `.ttf/.otf` 路径字符串被 `AddFontFromFileTTF` 使用 → 菜单文字就是这套 **13px 像素字体**。
- 唯一的外部字体加载器属于 Lua 脚本 / 水印自定义字体：
  - 键名 `wl.font`；
  - 搜索路径 `C:\starlose\scripts\fonts\` → `C:\Windows\Fonts\`；
  - 失败提示：`font '%s' not found in scripts\fonts or Windows\Fonts`。
- 图标不是字体渲染的，而是 **SVG 路径**（`nl_glyph_*`）与 FontAwesome 字形（`fa_*`）双通道，由 `icon_button(id, svg, "fa_*")` 这类接口统一处理。

### 1.2 字号与缩放

| 项 | 值 | 说明 |
|---|---|---|
| 基准字号 | **13px** | ImGui `AddFontDefault` 的 `FontSize` |
| 全局缩放 | `menu_scale` | 菜单整体缩放（用户设置） |
| 控件缩放 | `widgets_scale` | 菜单内控件尺寸缩放（用户设置） |
| 菜单高度 | `menu_height` | 高度方向单独可调 |
| 图标尺寸 | 未确证 | 随控件缩放；SVG 原始 viewBox 多为 512×512 |

**Zomrat 复刻映射**（`UFontRenderer` 的 size 参数 ≈ 渲染像素 ×2）：

| 复刻常量 | 渲染像素 | 对应 NL 用法 |
|---|---|---|
| `FONT_TINY = 22` | 11px | chip 内小字、hex 值、UID |
| `FONT_SMALL = 26` | **13px** | 基准正文（与 NL 默认字号一致） |
| `FONT_BODY = 30` | 15px | 模块名、列表项 |
| `FONT_TITLE = 34` | 17px | 标题、Logo 区 |

> 复刻选择：字型沿用「Theme → Font」里用户选的字体（默认 MiSans），只把**字号指标**对齐 NL 的 13px 体系。原因：ProggyForever 无法随包分发，且中文会缺字。想要原版像素观感，把字体切成 `Minecraft` 即可。

### 1.3 文字颜色层级（确证色值）

| 层级 | 值 | 用途 |
|---|---|---|
| `text` | `#F2F2F2`（FF） | 最强文字：标题、选中项、启用模块名 |
| `item_text` | `#BDBDC2`（FF） | 常规正文/控件标签 |
| `caption` | `#5C5E66`（FF） | 分组小标题、注释 |
| `muted` | `#73737D`（C8，78%） | 次要信息、数值、UID、占位 |
| `error` | `#FC8D8D`（FF） | 校验错误 |
| `accent` | `#4F7DFF`（默认） | 高亮、开关打开、激活标记 |

另有旁证文本灰（出现在 `ACCENT/DEFAULT` 附近）：`C5CAD0FF`（主文本灰）、`888888FF`（次级灰）；聊天品牌色 `#96A4FF`，粉色强调 `#FCD9F0`。

### 1.4 行高与对齐

- ImGui 的行高 = `FontSize`（13px）；控件框架高度 = `FontSize + FramePadding.y × 2`。
- NL 的控件几乎都是**垂直居中**（图标 + 文本 + 右侧开关同轴）。
- 复刻提供 `textCenteredY / textCenteredX / textRight` 三个居中对齐原语，行内高统一用控件高度做基准。

---

## 2. 窗口与布局

### 2.1 数据模型（确证）

菜单不是手写控件，而是"**描述表 + 通用渲染器**"：

```
描述表 (id, 类型, 范围, 默认值, 配置绑定)
        ↓ 遍历
通用渲染器 (checkbox / slider / combo / color / button)
        ↓ 取值
本地化表 @ .rdata 0x77E760  1582 × { char* id; char* text; }
```

ID 命名本身就编码了整棵树：

```
tab_<tab>                  顶层标签页
group_<tab>_<group>        页内分组框
section_<name>             子标题
<tab>_<group>_<item>       单个控件
<...>_tooltip              该控件的悬浮提示
window_<...> / menu_<...>  菜单外壳（水印、聊天、按键表、关于、侧栏）
```

### 2.2 顶层结构（确证，来自 888 条控件表）

| Tab | 条目 | 分组 |
|---|---|---|
| `tab_ragebot` Rage | 106 | Main / Anti-Aim / Selection / Other / Ungrouped（+ 27 条武器预设面板） |
| `tab_legitbot` Legit | 62 | Aimbot / Triggerbot / Ungrouped |
| `tab_visuals` Visuals | 527 | Enemy / Enemy Model / Players / Local Player Model / Teammates / Teammate Model / HUD / World ESP / View / Miscellaneous / Effects |
| `tab_miscellaneous` Misc | 95 | Features / Movement |
| `tab_inventory` Inventory | 50 | Loadout(CT/T) / Skin Options / Customization / Inspect / Move |
| `tab_lua` Extensions | 21 | Lua 脚本编辑器（新建/编辑/刷新/删除） |

合计 **888** 个可映射控件、**207** 条 tooltip、**1582** 条本地化。

### 2.3 外壳窗口（确证存在的模块）

- `window_watermark`（水印，80 条配置键：logo/用户名/FPS/延迟/丢包/CPU/GPU/内存/时间…）
- `window_chat`（游戏内聊天）
- `window_hotkeylist` + `window_allhotkeys`（按键列表，支持 dynamic header / right aligned / inverted 样式）
- `window_spectatorlist`（旁观者列表）
- `window_about`（关于：分支、许可、报告问题、更新日期）
- `window_tooltip`（悬浮提示）

### 2.4 窗口尺寸

二进制里**没有**把窗口基准像素写成常量/字符串：

- 尺寸由 `menu_scale`（整体）、`widgets_scale`（控件）、`menu_height`（高度）三个设置驱动；
- 高度可独立调节，说明高度是运行时变量而非硬编码；
- 宽度没有独立键，推测由内容基线与 `menu_scale` 相乘得到；
- 默认值大概率存放在加密段 `.nlprof`（`NLPROF1` 魔数 + 加密块，本次未解密）。

**Zomrat 复刻尺寸**（逻辑像素，可被 ClickGui Scale 整体缩放）：

```
┌──────────────────────────────────────────────────────────┐ 800 × 600
│ Header 46px：品牌方块20 + "Zomrat"17px + 版本小字 + 关闭钮22   │
├──────────┬───────────────────────────────────────────────┤
│ 侧栏 132 │ 内容 sheet：652 × 494                          │
│ 图标16   │  ┌ 卡片 34px 高（模块行）                     │
│ 文本13   │  │  左 12px 内边距 + 开关 24×12 + 展开箭头     │
│ 行高 34  │  └ 展开后：设置区 26px/行，plate 背景          │
│ 间距 3   │                                                │
├──────────┴───────────────────────────────────────────────┤
│ Footer 44px：头像26 + 用户名15 + UID 11 + 角色/积分右侧      │
└──────────────────────────────────────────────────────────┘
```

| 区域 | 复刻值 |
|---|---|
| 窗口 | 800 × 600，圆角 6，外阴影 |
| 顶部 Header | 46px；Logo 20×20；标题 17px；关闭 Chip 22×22 |
| 左侧 Rail | 132px（面板 120）；Tab 行高 34、间距 3 |
| 内容 Sheet | 652 × 494；内边距 10；卡片间距 6 |
| 模块行 | 34px 高；开关 24×12；左 accent 标记 3×16 |
| 设置行 | 26px 高 |
| 底部 Footer | 44px；头像 26×26 |

---

## 3. 圆角（核心差异点）

### 3.1 数学定义（确证，来自 `neverwin_sdf_shadow` 着色器）

```hlsl
// neverlose 的矩形距离函数（0xf3d2c0）
float n = 2.0 + 3.6 * smoothing;
float radius = r / max(1.0 - 0.6 * smoothing, 0.01);
float2 q = abs(p) - half_size + radius;
float2 m = max(q, 0.0);
float outer = pow(pow(m.x, n) + pow(m.y, n), 1.0 / n);
return outer + min(max(q.x, q.y), 0.0) - radius;
```

要点：

1. **不是圆弧**，是超椭圆；`smoothing = 0` 时退化为普通圆角矩形（等价 ImGui `AddRectFilled`）。
2. `smoothing > 0` 时，角部被"拉方"成 squircle，半径同时被放大（`/ (1−0.6s)`），所以看起来**更柔和、转角更饱满**。
3. 半径上限被夹到 `min(w,h)/2 − 1`（和 ImGui 的 clamp 一致，阴影才能贴合形状）。
4. 边缘抗锯齿：`w = |ddx d| + |ddy d|`，`o = smoothstep(saturate((d + w) / 2w))`；圆角为 0 时用硬边 `d >= 0`。

### 3.2 smoothing 语义对照

| smoothing | n | 半径放大 | 观感 |
|---|---|---|---|
| 0.0 | 2.0 | ×1.00 | 标准圆角矩形 |
| 0.25 | 2.9 | ×1.18 | 轻微 squircle |
| **0.35（复刻采用）** | **3.26** | **×1.27** | NL 菜单外壳的柔和感 |
| 0.5 | 3.8 | ×1.43 | 明显 squircle |
| 1.0 | 5.6 | ×2.5 | 极软/接近胶囊 |

### 3.3 各元素圆角（复刻值）

| 元素 | 半径 | 备注 |
|---|---|---|
| 窗口外框 | 6 | 最大一级，配 6px 外阴影 |
| 内容 Sheet / 侧栏面板 | 5 | |
| 模块卡片 | 5 | |
| 输入框 / 下拉框 / 按钮 / 工具提示 | 4 | |
| Chip（键位、色块、Tab 高亮） | 3 | |
| 开关 | 高 ÷ 2 | 全圆胶囊 |
| 滑块轨道 | 2 | 高 4px 的细轨 |
| 分区发丝线 | 1 | accent 标记 1.5–2 |

> 二进制里能确证的是**公式与层级**（窗口 > 卡片 > 输入框），具体每个控件的半径值属于布局代码常量，未逐一提取。

---

## 4. 阴影

### 4.1 阴影类型（确证，着色的 `params.z` 分支）

| kind（params.z） | 类型 | 行为 |
|---|---|---|
| 0 – 0.5 | **纯阴影**（shadow_type 2） | 只输出 `alpha × falloff × outside` |
| 0.5 – 1.5 | **带垂直渐变的阴影/发光** | 再乘以垂直渐变（0.1 处 0 → 0.5 处 1 → 0.9 处 0） |
| 1.5 – 2.5 | 纯填充 | `color.a × coverage` |
| 2.5 – 3.5 | 模糊帧 | 填充里采样模糊纹理 × 颜色（面板毛玻璃） |
| 3.5 – 4.5 | **Accent Bar** | 六段垂直渐变 + 同色外发光 |
| 4.5 – 5.5 | 偏移发光 | 用 `rect_distance(pixel − offset)` 采样，向外发光 |
| > 5.5 | 内发光 | 内部按偏移距离做 `color → color2` 渐变 |

### 4.2 阴影几何（确证）

```hlsl
// 阴影衰减：size = 扩散尺寸
float t = saturate((d + size * 0.5) / size);
float falloff = 1.0 - t * t * (3.0 - 2.0 * t);   // 1 - smoothstep

// 绘制范围（保证柔边不被裁掉）
float reach = size * 0.5 + length(offset) + 2.0;  // +2 给抗锯齿边缘
```

含义：

- `d` 是像素到形状的距离函数值；`d < 0` 在内部，`d > 0` 在外部；
- 阴影从形状边缘向内/外各延伸 `size/2`，并在 `size` 距离上平滑衰减到 0；
- 偏移发光（kind 4.5–5.5）用"移位的距离场"实现，等价于**带位移的投影**。

### 4.3 复刻实现

用固定管线模拟 SDF：**多层半透明圆角矩形叠加**，每层扩大 `spread × t`、透明度按 `(1−t)³` 衰减。

| 用途 | spread | 基色（含 alpha） | 层数 |
|---|---|---|---|
| 窗口投影 | 16px | `0x99 000000` | 6 |
| 工具提示投影 | 8px | `0xCC 000000` | 6 |
| 滑块 accent 光晕 | 3px | `0x33 + accent` | 1（外扩 1.5px） |

---

## 5. 发光

### 5.1 Accent Bar（确证，着色器注释原文）

- 一个"多渐变图元"（`prim_type 3`，垂直），**六个 stop**：`0: 透明, 0.1: 透明, 0.5: 实色, 0.5: 实色, 0.9: 透明, 1: 透明`；
- 同一图元上挂了 glow（vtable +136，`shadow_type 1`），发光色 = **同色、alpha 的 0.75**，offset 0；
- 片元计算：

```hlsl
float v = (pixel.y - rect.y) / (rect.w - rect.y);      // 0..1 垂直位置
float g = v < 0.5 ? saturate((v - 0.1) / 0.4)          // 0.1 → 0.5 渐入
                  : saturate((0.9 - v) / 0.4);         // 0.9 → 0.5 渐出
float gradient_alpha = color.a * g;
float fill_alpha = gradient_alpha * (1 - outside);      // 形状内
float glow_alpha = gradient_alpha * (0.75 * color.a) * falloff; // 形状外
return float4(color.rgb, lerp(fill_alpha, glow_alpha, outside));
```

观感：一条**上下两端淡出、中间实心**的竖条，外围再包一圈同色柔光。典型用途是激活项指示条、分隔装饰。

### 5.2 复刻中的发光用法

| 位置 | 做法 |
|---|---|
| 内容 Sheet 顶部 accent 发丝线 | 1.5px 高圆角条，alpha 0x8A |
| 左侧 Tab 激活标记 | 3px 宽、上下留 8px，纯 accent |
| 滑块已填充部分 | 1.5px 外扩 + alpha 0x33 的柔光，再叠实色 4px 轨道 |
| 开关打开态 | 轨道 accent + 1px 半透明 accent 描边 |
| 悬停 Chip | 描边从 `sheet_border` 渐变到 accent（alpha 0x77） |

---

## 6. 颜色系统

### 6.1 默认主题表（确证，21 槽）

来源：`.text:0x33C4D0` 的 `{ const char* slot; ImU32 color; }[21]`，启动时从 `.data`（`0x9F54BC`、`0x9F3BDC`、`0x960EB8` … `0x960F60`）拷入菜单状态。`ImU32` 为 `0xAABBGGRR`，下表已转成常用 ARGB / RGB。

| 槽位 | 原始值 | RGB | Alpha | 用途 | Zomrat 常量 |
|---|---|---|---|---|---|
| `frame` | `DB0F0805` | `#05080F` | DB / 86% | 菜单外框 | `FRAME` |
| `panel` | `70140F0F` | `#0F0F14` | 70 / 44% | 侧栏/面板底 | `PANEL` |
| `sheet` | `D11A1212` | `#12121A` | D1 / 82% | 内容板/下拉/弹层 | `SHEET` |
| `sheet_border` | `3C3C3C3C` | `#3C3C3C` | 3C / 24% | 发丝描边 | `SHEET_BORDER` |
| `card` | `B41D1515` | `#15151D` | B4 / 71% | 卡片底 | `CARD` |
| `card_border` | `3C3C3C3C` | `#3C3C3C` | 3C / 24% | 卡片描边 | `CARD_BORDER` |
| `card_line` | `782E2624` | `#24262E` | 78 / 47% | 卡片内分隔线 | `CARD_LINE` |
| `field` | `78322121` | `#212132` | 78 / 47% | 输入框/下拉框底 | `FIELD` |
| `field_hovered` | `78463737` | `#373746` | 78 / 47% | 输入框悬停 | `FIELD_HOVERED` |
| `hover` | `2E574D4D` | `#4D4D57` | 2E / 18% | 行/项悬停 | `HOVER` |
| `action` | `FF000000` | `#000000` | FF | 按钮底 | `ACTION` |
| `action_hovered` | `FF181818` | `#181818` | FF | 按钮悬停 | `ACTION_HOVERED` |
| `toggle_off` | `FF0F0805` | `#05080F` | FF | 开关关闭态轨道 | `TOGGLE_OFF` |
| `slider_track` | `4A453833` | `#333845` | 4A / 29% | 滑块轨道 | `SLIDER_TRACK` |
| `text` | `FFF2F2F2` | `#F2F2F2` | FF | 主文字 | `TEXT` |
| `item_text` | `FFC2BDBD` | `#BDBDC2` | FF | 常规文字 | `ITEM_TEXT` |
| `caption` | `FF665E5C` | `#5C5E66` | FF | 小标题 | `CAPTION` |
| `muted` | `C87D7373` | `#73737D` | C8 / 78% | 次要文字 | `MUTED` |
| `accent` | `FFFF7D4F` | `#4F7DFF` | FF | 强调色 | `ACCENT` |
| `accent_hovered` | `FFFF7D4F` | `#4F7DFF` | FF | 强调色悬停（默认同值） | — |
| `error` | `FF8D8DFC` | `#FC8D8D` | FF | 错误/警告 | `ERROR` |

### 6.2 层级与叠色

NL 的层次感来自**半透明叠加**，不是纯色填充：

```
frame #05080F 86%  →  sheet #12121A 82%  →  card #15151D 71%  →  field #212132 47%
```

同色系、逐层变亮，越靠内的元素透明度越低（越"实"）。这也是复刻必须使用 ARGB 而不是不透明色的原因。

### 6.3 Accent 主题化

- `accent` / `accent_hovered` 是主题表里的普通槽位，用户可以在主题编辑器里改（`menu_accent`、`##palette_theme_blend`、`nl_style_swatch`）；
- **Zomrat 复刻**：accent 取自 `ClientTheme.getColor()`，默认纯色 `#3CA2FD`，也支持彩虹/渐变；未取到主题时回退 NL 默认 `#4F7DFF`。语义与 NL 一致（用户可主题化），而不是写死。

---

## 7. 动画

### 7.1 动画槽位（确证，来自字符串池）

NL 没有"动画曲线"配置，全部是**状态淡入淡出**，每个动画在控件状态里都有独立 slot：

| 槽位 | 作用 |
|---|---|
| `menu_fade` | 菜单开合整体淡入淡出 |
| `header_tab_fade` | 顶部标签页切换淡入 |
| `media_fade` | 媒体面板淡入 |
| `tab_hover` / `row_hover` / `label_hover` | 标签、行、文字的悬停淡入 |
| `mode_tab_hover` / `tile_hover` | 模式切换器、磁贴悬停 |
| `glyph_hover` / `glyph_lit` | 图标悬停/激活 |
| `field_hovered` / `action_hovered` / `accent_hovered` | 输入框、按钮、accent 悬停 |
| `wear_hover` / `inv_tip_fade` | 皮肤磨损、物品提示淡入 |

### 7.2 复刻时长表

| 动画 | 时长 | 缓动 |
|---|---|---|
| 菜单开场（menu_fade）+ 0.985→1.0 轻微缩放 | 220ms | cubic ease-out |
| 切换标签页（header_tab_fade） | 200ms | cubic ease-out |
| 内容切换 | 160ms | cubic ease-out |
| 行/图标悬停 | 120ms | cubic ease-out |
| 开关滑块 | 180ms | cubic ease-out |
| 滑块数值跟随 | 90ms（指数跟随） | 二次缓动 |
| 滚动 | 每帧 20% 指数逼近 | — |

> 具体毫秒数在二进制中没有确证（动画状态是浮点 fade 值 + delta time 累加），上表是复刻选定的可调参数。

---

## 8. 图标

### 8.1 双通道机制（确证）

```cpp
bool icon_button(const char* imgui_id, const char* svg, const char* fa_name);
void glyph(const char* glyph_id, const char* svg);
```

- 优先用内置 SVG（`nl_glyph_*`），失败/缺省回退 FontAwesome（`fa_*`）。
- 例：`0x3253C4 "<svg viewBox='0 0 384 512'>" + "fa_xmark"` → 关闭按钮。

### 8.2 `nl_glyph_*` 清单（54 个，确证）

| 类别 | 字形 |
|---|---|
| 导航/标签 | `angle_down` `angle_right` `angle_right_10` `arrow_up` `arrows` `list` `ellipsis` `ellipsis_vertical` |
| 状态 | `check` `xmark` `circle_plus` `circle_exclamation` `circle_radius` `spread` |
| 功能 | `eye` `eye_tab` `crosshairs` `magnifying_glass` `pen` `trash` `refresh` `sync` `share` `link` `link_10` `folder_open` `keyboard` `computer_mouse` `paper_plane_awesome` |
| 计量/设置 | `menu_scale` `window_scale` `esp_scale` `dpi` `units` `style` `customize` `safe_mode` |
| 内容 | `user` `users` `chat` `skull` `head_side` `damage_received` `volume` `timer` `sun` `sun_bright` `moon` `earth` `globe` `skybox` `inventory` `misc` `developer` |

### 8.3 FontAwesome 回退（确证出现过）

`fa_xmark` `fa_angle_right` `fa_ellipsis` `fa_toggle_on` `fa_toggle_off` `fa_copyright` `fa_square_share` `fa_ambience_add`，预设面板另有一组：`presets_fa_plus/check/trash/floppy/copy/share/sort/store/cloud/cloud_down/rotate_left/rotate_right/auto_save/recently_deleted/extensions/default_extensions/api_docs`，水印用 `wp_fa_layer_plus`。

### 8.4 复刻图标尺寸

| 位置 | 像素 | FA 码点（复刻） |
|---|---|---|
| 侧栏分类 | 16 | `F05B` 准星 / `F06E` 眼睛 / `F007` 用户 / `F53F` 调色板 / `F07B` 文件夹 |
| 侧栏底部（Edit HUD / Debug） | 14 | `F1DE` 滑杆 / `F120` 终端 |
| 折叠箭头 | 9 | `F107` / `F105` |
| 下拉左右箭头 | 8 | `F104` / `F105` |
| 关闭、Logo | 10–12 | `F00D` / `F0E7` |
| 配置按钮 | 12 | `F07C` `F0C7` `F067` `F1F8` `F021` |

---

## 9. 控件规格（复刻值）

| 控件 | 尺寸 | 底/描边 | 文字 | 状态 |
|---|---|---|---|---|
| 模块卡片 | 高 34，圆角 5 | `card` / `card_border` | `item_text`→`text` | 开：混入 18% accent 底 + 左侧 3px accent 标记；悬停：`hover` 18% |
| 开关 | 24×12，全圆 | 关 `toggle_off`，开 accent | — | 滑块白色圆 r=4，180ms 平移；开态描边 accent 65% |
| 滑块 | 轨道高 4、宽 180 | 轨道 `slider_track` | 标签 13px、数值 11px`muted` | 填充 accent + 3px 光晕；圆点 r=3（悬停 4） |
| 下拉框 | 118×18，圆角 4 | `field` / `field_hovered` | 居中 13px | 左右箭头切换；悬停描边 accent 47% |
| 双端滑块 | 同滑块 | 同滑块 | 区间文字 | 两个白色圆点，区间内 accent |
| 颜色选择器 | 色板 148 高 + 色相条 16 宽 | 预览块 16×16 + 描边 | 标题 13 + hex 11 | 光标为双层圆环 |
| 键位绑定 | 键位 chip 70×16、Hold chip 44×16 | `field` / 开态 accent 29% | 11–13px | 绑定中 chip 变 accent 33% + accent 描边 |
| 文本输入 | chip 130×16 | `field` | 居中 | 悬停描边 accent |
| 按钮（配置页） | 高 30、圆角 4 | `action`/`action_hovered` | 13px + 12px 图标 | 悬停描边 accent 40% |
| 预设列表行 | 高 24，圆角 3 | 选中 `card` + 2.5px accent 条 | 13px | 悬停 `hover` |
| 武器侧栏行 | 高 34 | 选中 `card` + accent 条 | 13px，折叠时隐藏 | 悬停 `hover` 85% |
| 工具提示 | 内边距 9×6，圆角 4 | `sheet` 95% + 描边 + 8px 阴影 | 13px `item_text` | 左侧 2px accent 竖条 |

---

## 10. 复刻代码对照

| 规格项 | 文件 | 关键常量/方法 |
|---|---|---|
| 调色板 / 尺寸 / 字号 / 动画时长 | `src/main/java/zomrat/clientvisual/ui/clickgui/style/NeverloseTheme.java` | `FRAME`…`ERROR`、`RADIUS_*`、`SMOOTHING`、`FONT_*`、`ANIM_*` |
| 圆角/描边/阴影/渐变/图标/文字/裁剪 | `.../style/NeverloseRender.java` | `smoothRect` `outline` `shadow` `gradientV` `accentBar` `toggle` `chip` `iconCentered` `scissorStart` |
| 动画 | `.../style/NeverloseAnim.java` | `set(target, ms)` / `easeOutCubic` |
| 图标码点 | `.../style/NeverloseIcons.java` | `RAGE`…`CONFIGS`、`forCategory()` |
| 窗口/侧栏/内容/页脚/提示 | `src/main/java/zomrat/clientvisual/ui/ClickGui.java` | `drawNeverloseWindow/Header/Sidebar/Content/Footer/Tooltip` |
| 卡片、开关 | `.../components/ModuleComponent.java` | `drawNeverlose`、`MODULE_H` |
| 设置行 | `CheckBoxComponent` `SliderComponent` `ModeComponent` `ColorSliderComponent` `BindComponent` `TextComponent` `BoundsComponent` | 各自 `draw()` 内的 Neverlose 分支 |
| 配置页、武器栏 | `ConfigCategoryComponent` / `RageCategoryComponent` | `renderNeverlose()` / `render()` 内的 Neverlose 分支 |

### 常用调参入口

| 想改什么 | 改哪里 |
|---|---|
| 整体色调 | `NeverloseTheme` 顶部 21 个常量 |
| 圆角"软硬" | `NeverloseTheme.SMOOTHING`（0=普通圆角，0.5=更方） |
| 窗口/侧栏/页脚尺寸 | 窗口宽高在 `ClickGui.windowWidth/windowHeight`；`SIDEBAR_W / HEADER_H / FOOTER_H / PAD` 在 `NeverloseTheme` |
| 行高密度 | `MODULE_H`、`SETTING_H`、`MODULE_GAP`、`TAB_H` |
| 字号 | `FONT_TINY/SMALL/BODY/TITLE`（数值 = 像素×2） |
| 动画快慢 | `ANIM_OPEN/TAB/CONTENT/HOVER/TOGGLE` |
| 阴影强度 | `NeverloseRender.shadow(...)` 的 `spread` 与颜色 alpha |
| 发光 | `accentBar()`、滑块光晕、`withAlpha(accent, …)` 处 |

---

## 11. 未确证项 / 已知边界

1. **窗口基准像素尺寸**：没有硬编码常量，受 `menu_scale`/`widgets_scale`/`menu_height` 控制；默认值可能在加密的 `.nlprof` 中。复刻用 800×600。
2. **每个控件的精确半径、内边距、动画毫秒**：属于布局代码中的浮点常量，未逐个反汇编确认；文中表格是复刻采用值（与 NL 观感对齐）。
3. **字体文件不可分发**：ProggyForever/ProggyClean 是 ImGui 内置资源，复刻用"13px 指标 + 用户所选字体"替代；想要像素观感请把字体切到 `Minecraft`。
4. **`nl_glyph_*` SVG 原始路径**已提取在 `D:\Minecraft\_nl_analysis\svg_assets\`（198 个），复刻改用 FontAwesome 同义字形以控制资源体积。
5. **`.nlprof` 加密配置**：未解密（含授权/配置块），因此主题之外的用户级默认值（水印项、按键表样式等）无法静态确认。

---

## 附：原始十六进制速查

```
主题表 21 槽（ImU32，0xAABBGGRR）：
accent          FFFF7D4F      accent_hovered  FFFF7D4F
text            FFF2F2F2      caption         FF665E5C
muted           C87D7373      field           78322121
field_hovered   78463737      hover           2E574D4D
frame           DB0F0805      panel           70140F0F
sheet           D11A1212      sheet_border    3C3C3C3C
action          FF000000      action_hovered  FF181818
toggle_off      FF0F0805      slider_track    4A453833
item_text       FFC2BDBD      card            B41D1515
card_border     3C3C3C3C      card_line       782E2624
error           FF8D8DFC
```

*文档基于 2026-12 的 DLL 样本与本次复刻代码整理。*
