# 第三方说明：Neverlose 菜单（移植自 PrismDeck 1.0.6）

本客户端的 `Neverlose` ClickGui 样式移植自 **PrismDeck 1.0.6**（`F:\Download\PrismDeck-1.0.6源码`）。

移植范围
- `zomrat/clientvisual/ui/nlmenu/`：菜单外壳、导航、工具栏、面板、控件、弹层、动画与输入模型；
- `Draw` / `FontAtlas` / `MenuTheme` / `MenuIcons` / `MenuTextEditor` 为 PrismDeck 原实现（仅改包名与资源路径）；
- 页面内容改为绑定 Zomrat 的模块与属性（PrismDeck 原页面为演示控件）；
- 已移植：Watermark（HUD 渲染 + 菜单 HUD 页配置 + 持久化）。\n未移植：Hitlog / Hotkeys / Indicators、3D 玩家预览、背景毛玻璃（BackdropBlur）。

字体与图标（随包分发，原始许可文件已放入 `assets/zomrat/fonts/nl/`）\n\n> 菜单字体优先使用系统自带的 **Microsoft YaHei**（`C:\\Windows\\Fonts\\msyh.ttc` / `msyhbd.ttc`，仅在运行时读取，不随包分发）；找不到时回退到随包的 PrismDeck Rounded。
- **PrismDeck Rounded**（由 Nunito 派生的 650 / 800 两个静态字重）
  Copyright 2014 The Nunito Project Authors，SIL Open Font License 1.1；
  许可：`assets/zomrat/fonts/nl/OFL-Nunito.txt`
- **Font Awesome Free 6.7.2 Solid**（`fa-solid-900.ttf`）
  Fonticons, Inc.，字体适用 SIL OFL 1.1，图标 SVG/JS 为 CC BY 4.0，库代码 MIT；
  许可：`assets/zomrat/fonts/nl/fa-solid-LICENSE.txt`

说明
- 菜单默认主题色沿用 PrismDeck 的 `#96A4FF`（NL 蓝紫）；
- 菜单设置（缩放/不透明度/动画/强调色）当前为会话内保存，未写入磁盘；
- 若需要 PrismDeck 的 HUD 与毛玻璃，可在后续版本继续移植对应模块。
