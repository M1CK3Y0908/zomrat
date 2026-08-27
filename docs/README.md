# 🚀 Arcadium 客户端脚本系统 (Arcadium Lua Scripting Engine)

Arcadium 搭载了面向竞技与模块化定制的高性能、全开放且安全隔离的 **Lua 5.2+ 嵌入式脚本引擎**。

---

## 🔒 脚本目录与安全签名机制 (Directory & Security Authentication)
* 📁 **专用脚本目录**：`C:\arc.yuzaki.xyz\Lua\`
* 🛡️ **防伪造安全机制**：
  * **不支持外部任意放入未受信任的脚本**。
  * **必须在客户端 ClickGUI 内点击创建脚本**，客户端会自动在脚本头部注入经过 **SHA-256 加密签名**的身份认证头：
    ```lua
    -- @ArcadiumAuth: <用户名>:<UID>:<创建时间戳>:<SHA-256哈希值>
    ```
  * 如果脚本未包含该数字签名或哈希校验失败，**客户端绝不加载该脚本，也不会在 ClickGUI 脚本界面中显示**，从物理上杜绝外部恶意木马注入。

---

## 📚 文档导航 (Navigation)
* 📖 **[全量 API 手册与代码示例 (API_DOCUMENTATION.md)](./API_DOCUMENTATION.md)**：包含 21 大类底层子系统全部 API 签名、详细说明与代码示例。
* 🛡️ **[底层开放与安全架构规范 (open_layer_security_architecture.md)](../open_layer_security_architecture.md)**：底层渲染与安全防护技术规范。

---

## ⚡ 快速起步 (Quick Start)

在客户端中按 `RShift` 打开 ClickGUI，切换至 **Scripts 分类**，点击 **New Script** 输入名称（如 `AutoAura.lua`），客户端将自动生成带数字防伪签名的脚本文档。你可以直接编辑：

```lua
-- 1. 声明模块元数据
script.name = "AutoAura"
script.author = "ArcadiumDev"
script.version = "1.0.0"
script.description = "由 Lua 驱动的平滑自瞄与攻击模块"

-- 2. 绑定 ClickGUI 控件
local rangeSlider = script:addSlider("Attack Range", 4.2, 3.0, 6.0)
local cpsBounds = script:addBounds("CPS Limits", 9.0, 14.0, 1.0, 20.0)
local silentAim = script:addBoolean("Silent Rotation", true)

-- 3. 监听每帧更新并执行自瞄 (配合 GCD 灵敏度平滑)
script:on("update", function(event)
    local target = world.getNearestEntity(rangeSlider:get(), "player")
    if target and target:getId() ~= player.getId() then
        local rot = player.getRotationsToEntity(target)
        if rot then
            local fixed = combat.applyGCD(rot.yaw, rot.pitch)
            if silentAim:get() then
                event:setRotation(fixed.yaw, fixed.pitch, 100)
            else
                player.setRotation(fixed.yaw, fixed.pitch)
            end
        end
    end
end)

-- 4. 监听 2D 渲染绘制 HUD
script:on("render2d", function(event)
    render.drawRoundedRect(20, 20, 120, 30, 6, render.rgba(20, 20, 20, 200))
    render.drawText("AutoAura Active", 30, 28, -1)
end)
```

保存后在 ClickGUI 中点击 **Reload** 即可实时热重载并测试！
