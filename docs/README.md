# 🚀 Arcadium 客户端脚本系统 (Arcadium Lua Scripting Engine)

Arcadium 搭载了面向竞技与模块化定制的高性能、全开放且安全隔离的 **Lua 5.2+ 嵌入式脚本引擎**。

---

## 📚 文档导航 (Navigation)
* 📖 **[全量 API 手册与代码示例 (API_DOCUMENTATION.md)](./API_DOCUMENTATION.md)**：包含 15 大类底层子系统全部 API 签名、详细说明与代码示例。
* 🛡️ **[底层开放与安全架构规范 (open_layer_security_architecture.md)](../open_layer_security_architecture.md)**：底层渲染与安全防护技术规范。

---

## ⚡ 快速起步 (Quick Start)

在客户端的 `arcadium/scripts/` 目录下新建一个 `.lua` 文件（如 `AutoAura.lua`），编写以下代码：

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

-- 3. 监听每帧更新并执行自瞄
script:on("update", function(event)
    local target = world.getNearestEntity(rangeSlider:get(), "player")
    if target and target:getId() ~= player.getId() then
        local rot = player.getRotationsToEntity(target)
        if rot then
            if silentAim:get() then
                -- 静默朝向修改
                event:setRotation(rot.yaw, rot.pitch, 100)
            else
                -- 原生拉枪
                player.setRotation(rot.yaw, rot.pitch)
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

保存后在游戏中打开 ClickGUI 即可看到该模块并实时调试！
