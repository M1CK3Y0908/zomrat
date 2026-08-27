# 📖 Arcadium 客户端全量 Lua 脚本 API 文档

欢迎使用 **Arcadium** 客户端 Lua 脚本开发手册。Arcadium 为脚本开发者提供了媲美客户端原生 Java 模块的超强底层操控力，涵盖**原始 OpenGL 渲染、矢量字体排版、物理轨迹前瞻模拟、网络封包篡改与队列、服务端槽位伪造、客户端核心管理器直连**等全部系统，同时配备了严格的安全沙箱防护。

---

## 📑 目录 (Table of Contents)

1. [脚本基础与配置控件 (`script`)](#1-脚本基础与配置控件-script)
2. [玩家控制与动作 (`player`)](#2-玩家控制与动作-player)
3. [世界与实体感知 (`world`)](#3-世界与实体感知-world)
4. [背包与容器交互 (`inventory`)](#4-背包与容器交互-inventory)
5. [2D/3D 高级渲染引擎 (`render`)](#5-2d3d-高级渲染引擎-render)
6. [原始 OpenGL 底层管线 (`gl`)](#6-原始-opengl-底层管线-gl)
7. [矢量字体排版系统 (`font`)](#7-矢量字体排版系统-font)
8. [封包与网络流水线 (`packet` & `network`)](#8-封包与网络流水线-packet--network)
9. [客户端全局与用户身份 (`client`)](#9-客户端全局与用户身份-client)
10. [相机视点与游戏时钟 (`camera` & `timer`)](#10-相机视点与游戏时钟-camera--timer)
11. [现代化 HUD 注册 (`hud`)](#11-现代化-hud-注册-hud)
12. [异步 HTTP 与数据存储 (`http` & `storage`)](#12-异步-http-与数据存储-http--storage)
13. [Zombies 模式雷达 (`zombies`)](#13-zombies-模式雷达-zombies)
14. [事件系统全集 (Events Reference)](#14-事件系统全集-events-reference)
15. [包装对象手册 (Wrappers Reference)](#15-包装对象手册-wrappers-reference)

---

## 1. 脚本基础与配置控件 (`script`)

`script` 全局对象代表当前运行的脚本实例，用于配置脚本元数据、注册 ClickGUI 交互式控件、注册生命周期与事件监听。

### 1.1 脚本元数据
```lua
script.name = "MyCustomModule"
script.author = "Developer"
script.version = "1.0.0"
script.description = "这是一个由 Lua 驱动的进阶功能模块"
```

### 1.2 动态 ClickGUI 控件注册

#### `script:addBoolean(name, defaultValue)`
* **描述**：在 ClickGUI 中注册一个开关项。
* **返回值**：`PropertyAdapter`
```lua
local silentAim = script:addBoolean("Silent Aim", true)
print("当前开关状态: " .. tostring(silentAim:get()))
silentAim:set(false) -- 动态修改值
```

#### `script:addSlider(name, defaultValue, min, max)`
* **描述**：注册一个浮点数单滑块控件。
* **返回值**：`PropertyAdapter`
```lua
local range = script:addSlider("Attack Range", 4.2, 3.0, 6.0)
local currentRange = range:get() -- 获取浮点数
range:set(5.0)
```

#### `script:addIntSlider(name, defaultValue, min, max)`
* **描述**：注册一个整数单滑块控件。
* **返回值**：`PropertyAdapter`
```lua
local fov = script:addIntSlider("FOV Limit", 90, 30, 360)
local curFov = fov:get()
fov:set(120)
```

#### `script:addBounds(name, defaultMin, defaultMax, min, max)`
* **描述**：注册一个双滑块区间选择器（适用于随机化 CPS、距离范围等）。
* **返回值**：`BoundsPropertyAdapter`
```lua
local cps = script:addBounds("CPS Limits", 8.0, 14.0, 1.0, 20.0)
local minCps = cps:getMin()        -- 获取下限
local maxCps = cps:getMax()        -- 获取上限
local randCps = cps:getRandom()    -- 获取区间内的随机值
cps:setBounds(10.0, 16.0)          -- 设定范围
```

#### `script:addMode(name, modesTable, defaultMode)`
* **描述**：注册一个下拉/切换模式项。
* **返回值**：`ModePropertyAdapter`
```lua
local targetMode = script:addMode("Target Mode", {"Single", "Switch", "Multi"}, "Switch")
local currentMode = targetMode:get() -- 返回当前模式字符串
targetMode:next()                   -- 切换下一个模式
targetMode:set("Multi")             -- 直接设定模式
```

#### `script:addColor(name, defaultColorHex)`
* **描述**：注册一个颜色选择器项。
* **返回值**：`PropertyAdapter`
```lua
local espColor = script:addColor("ESP Color", render.rgb(255, 60, 60))
local c = espColor:get()
espColor:set(render.rgba(0, 255, 128, 200))
```

#### `script:addText(name, defaultText)`
* **描述**：注册一个可编辑文本框。
* **返回值**：`PropertyAdapter`
```lua
local customTag = script:addText("Custom Tag", "[VIP]")
local tag = customTag:get()
customTag:set("[Pro]")
```

#### `script:addKey(name, defaultKey)`
* **描述**：注册一个按键绑定项。
* **返回值**：`PropertyAdapter`
```lua
local bind = script:addKey("Keybind", 19) -- 19 为 R 键
local k = bind:get()
```

### 1.3 事件注册与解绑
#### `script:on(eventName, callback)`
* **描述**：监听指定事件。
```lua
script:on("update", function(event)
    -- 每帧更新逻辑
end)
```

### 1.4 定时器与持久化
#### `script:setTimeout(delayMs, callback)`
* **描述**：延时执行一次任务。
```lua
script:setTimeout(1000, function()
    print("1 秒后触发")
end)
```

#### `script:setInterval(intervalMs, callback)`
* **描述**：循环周期执行任务。
```lua
script:setInterval(500, function()
    -- 每 500ms 执行一次
end)
```

#### `script:save(key, value)` / `script:load(key, defaultValue)`
* **描述**：快速保存/加载持久化数据到脚本专属存储。
```lua
script:save("lastTarget", "Player123")
local last = script:load("lastTarget", "None")
```

---

## 2. 玩家控制与动作 (`player`)

`player` 全局对象用于操控本地玩家的运动学、视线、动作、生命值与槽位。

### 2.1 坐标与物理速度
* `player.getX()` / `player.getY()` / `player.getZ()`：获取当前三维坐标。
* `player.getPrevX()` / `player.getPrevY()` / `player.getPrevZ()`：获取上一帧三维坐标。
* `player.getMotionX()` / `player.getMotionY()` / `player.getMotionZ()`：获取各轴动量速度。
* `player.setPosition(x, y, z)`：设定玩家绝对物理位置。
* `player.setMotion(mx, my, mz)`：设定玩家三维速度动量。
* `player.setMotionX(mx)` / `player.setMotionY(my)` / `player.setMotionZ(mz)`。
* `player.isMoving()`：判断玩家当前是否有 WASD 移动输入。
* `player.setSpeed(speed)`：根据当前移动方向自动计算并赋予水平移动速度。

```lua
-- 示例：跳跃并加速
if player.isOnGround() and player.isMoving() then
    player.jump()
    player.setSpeed(0.48)
end
```

### 2.2 视线与瞄准计算
* `player.getYaw()` / `player.getPitch()`：获取当前玩家朝向角。
* `player.setRotation(yaw, pitch)`：直接设定玩家视线。
* `player.getRotationsToEntity(entity)`：计算瞄准目标实体的精确 `yaw` 和 `pitch`。
* `player.getRotationsToBlock(x, y, z)`：计算瞄准目标方块坐标的精确 `yaw` 和 `pitch`。

```lua
-- 示例：计算自瞄角度
local target = world.getNearestEntity(6.0, "player")
if target then
    local rot = player.getRotationsToEntity(target)
    if rot then
        print("建议瞄准角度 Yaw: " .. rot.yaw .. ", Pitch: " .. rot.pitch)
    end
end
```

### 2.3 战斗与交互动作
* `player.attack(entity)`：向目标实体发起原版攻击。
* `player.swing()`：触发本地手臂挥动动画并发送挥臂封包。
* `player.jump()`：触发跳跃。
* `player.dropItem(dropStack)`：丢弃手持物品（布尔值表示是否丢弃整组）。
* `player.setSneaking(state)` / `player.isSneaking()`。
* `player.setSprinting(state)` / `player.isSprinting()`。

### 2.4 生命状态与属性
* `player.getHealth()` / `player.getMaxHealth()`：获取当前与最大生命值。
* `player.getAbsorption()`：获取金苹果/伤害吸收额外血量。
* `player.getFoodLevel()`：获取饱食度。
* `player.getHurtTime()`：获取受击红字硬直 Tick 数。
* `player.isBurning()`：判断是否处于着火状态。
* `player.getName()` / `player.getUUID()`。

### 2.5 服务端静默槽位伪造 (Silent Slot Spoof)
* `player.spoofSlot(slot)`：在服务端将手持槽位伪造为指定索引 (0~8)，本地第一人称视角保持不变。
* `player.resetSlot()`：还原恢复手持槽位。
* `player.getServerSlot()`：获取当前服务端认为的手持槽位。
* `player.isSlotSpoofed()`：检查当前是否处于槽位伪造状态。

```lua
-- 示例：静默切到 3 号槽格挡/放置
player.spoofSlot(3)
-- 执行动作...
player.resetSlot()
```

---

## 3. 世界与实体感知 (`world`)

`world` 对象提供对当前 Minecraft 维度、实体列表、方块体、射线检测与物理轨迹预测的完整操控。

### 3.1 实体检索与过滤
* `world.getEntities()`：获取当前加载的所有实体数组（`EntityWrapper`）。
* `world.getPlayers()`：获取所有玩家实体列表。
* `world.getMobs()`：获取所有敌对怪物列表。
* `world.getAnimals()`：获取所有被动动物列表。
* `world.getItems()`：获取所有掉落物实体列表。
* `world.getEntityById(id)`：根据数字 EntityID 获取实体。
* `world.getNearestEntity(maxDistance, [typeFilter])`：获取最近实体（过滤器支持 `"player"`, `"mob"`, `"animal"`, `"all"`）。
* `world.getEntitiesInAABB(minX, minY, minZ, maxX, maxY, maxZ)`：获取指定空间包围盒内的所有实体。

```lua
-- 示例：寻找 4.5 格内的最近敌人
local nearestPlayer = world.getNearestEntity(4.5, "player")
if nearestPlayer then
    print("锁定目标: " .. nearestPlayer:getName() .. " 血量: " .. nearestPlayer:getHealth())
end
```

### 3.2 方块与世界环境
* `world.getBlock(x, y, z)` / `world.getBlockAt(x, y, z)`：获取指定方块对象（`BlockWrapper`）。
* `world.getTime()` / `world.setTime(time)`：读取与修改世界时间。
* `world.isRaining()` / `world.isThundering()`：判断天气。
* `world.getDimension()`：获取当前维度名称（如 `"Overworld"`, `"Nether"`, `"The End"`）。
* `world.getScoreboard()`：获取右侧计分板的所有文本行数组。
* `world.playSound(name, x, y, z, volume, pitch)`：播放立体声音效。

### 3.3 物理前瞻模拟与预测引擎
* `world.simulatePlayer(ticks, [forward, strafe, jump, sneak, yaw, pitch, sprint])`
  * **描述**：在内存中模拟未来 $N$ 个 Tick 的完整 1.8.9 物理移动，返回包含每一 Tick 坐标、速度与着地状态的轨迹表。
* `world.createSimulation()`
  * **描述**：创建独立的面向对象物理模拟器。

```lua
-- 示例：预测未来 10 Tick 的落点
local trajectory = world.simulatePlayer(10, 1.0, 0.0, true, false, player.getYaw(), player.getPitch(), true)
for t, step in ipairs(trajectory) do
    print(string.format("Tick %d: X=%.2f, Y=%.2f, Z=%.2f, OnGround=%s", t, step.x, step.y, step.z, tostring(step.onGround)))
end

-- 面向对象模拟器使用
local sim = world.createSimulation()
sim:setForward(1.0)
sim:setJump(true)
sim:tick(5) -- 模拟 5 个 Tick
print("模拟器最终 X: " .. sim:getX() .. " Y: " .. sim:getY())
```

### 3.4 高级射线检测与方块放置
* `world.raycastBlock(distance, [yaw, pitch])`
  * **描述**：沿视线或指定角度投射射线，返回命中的方块坐标、击中面（UP, DOWN, NORTH 等）与精确碰撞点。
* `world.raycastEntity(distance, [yaw, pitch])`
  * **描述**：投射实体相交检测射线，返回命中的实体对象与精确击中坐标。
* `world.canPlaceBlock(x, y, z, side)`：判断当前手持方块是否可放置在该位置。
* `world.placeBlock(x, y, z, side, hitX, hitY, hitZ)`：发送右键交互封包放置方块。

```lua
-- 示例：自动搭路检测
local hit = world.raycastBlock(4.5)
if hit then
    print(string.format("击中方块 (%d, %d, %d) 击中面: %s", hit.x, hit.y, hit.z, hit.side))
    world.placeBlock(hit.x, hit.y, hit.z, hit.side, hit.hitX, hit.hitY, hit.hitZ)
end
```

---

## 4. 背包与容器交互 (`inventory`)

`inventory` 对象用于快捷管理快捷栏、背包、箱子、工作台以及服务端静默槽位。

### 4.1 槽位与容器信息
* `inventory.getSlot()`：获取本地当前选中的快捷栏槽位索引 (0~8)。
* `inventory.setSlot(slot)`：切换本地当前选中的快捷栏槽位 (0~8)。
* `inventory.getSize()`：获取本地背包总格数。
* `inventory.getChest()`：获取当前打开的箱子标题名称。
* `inventory.getChestSize()`：获取当前打开箱子的槽位总数。
* `inventory.getContainer()`：获取当前打开的容器类型名称。

### 4.2 物品读取与操作
* `inventory.getStackInSlot(slot)`：获取背包指定槽位的物品（`ItemStackWrapper`）。
* `inventory.getStackInChestSlot(slot)`：获取箱子指定槽位的物品。
* `inventory.getStackInCraftingSlot(slot)`：获取合成栏指定槽位的物品。
* `inventory.getCraftResult()`：获取合成结果物品。
* `inventory.click(slot, button, mode)`：模拟窗口点击（用于快速穿甲、自动丢垃圾、偷箱子）。
* `inventory.open()`：打开背包界面。
* `inventory.close()`：关闭当前界面。
* `inventory.dropItem(dropStack)`：丢弃手持物品。

```lua
-- 示例：快速偷箱子
local chestSize = inventory.getChestSize()
if chestSize > 0 then
    for slot = 0, chestSize - 1 do
        local stack = inventory.getStackInChestSlot(slot)
        if stack and not stack:isAir() then
            inventory.click(slot, 0, 1) -- Shift-Click 快速存入背包
        end
    end
end
```

### 4.3 服务端静默槽位伪造 (Silent Slot Spoof)
* `inventory.spoofSlot(slot)`：静默切槽（发送 `C09PacketHeldItemChange` 给服务端，本地不切槽）。
* `inventory.resetSlot()`：还原槽位。
* `inventory.getServerSlot()`：获取服务端当前手持槽位。
* `inventory.isSlotSpoofed()`：检查槽位是否处于伪造状态。
* `inventory.getServerStack()`：获取服务端当前手持的物品（`ItemStackWrapper`）。

---

## 5. 2D/3D 高级渲染引擎 (`render`)

`render` 对象提供 2D 平面绘制、3D 空间实体/方块框、3D 轨迹连线、世界投影与着色器特效。

### 5.1 2D 平面几何与 Shader
* `render.drawRect(x1, y1, x2, y2, color)`：绘制基础实心矩形。
* `render.drawRoundedRect(x, y, w, h, radius, color)`：使用着色器绘制抗锯齿圆角矩形。
* `render.drawOutline(x1, y1, x2, y2, lineWidth, color)`：绘制矩形边框。
* `render.drawGradient(x1, y1, x2, y2, color1, color2, vertical)`：绘制渐变矩形。
* `render.drawCircle(cx, cy, radius, color)`：绘制实心圆。
* `render.blur(radius, x, y, width, height)`：使用高斯模糊着色器对指定屏幕区域进行背景虚化。

```lua
-- 示例：绘制现代化 HUD 磨砂玻璃卡片
script:on("render2d", function(event)
    local x, y, w, h = 20, 20, 160, 60
    render.blur(15.0, x, y, w, h) -- 背景高斯模糊
    render.drawRoundedRect(x, y, w, h, 8, render.rgba(20, 20, 20, 180)) -- 半透明黑色圆角底板
    render.drawText("Arcadium Client", x + 10, y + 10, -1)
end)
```

### 5.2 3D 渲染与世界投影
* `render.worldToScreen(x, y, z)`
  * **描述**：将 3D 世界坐标投影计算为屏幕 2D 坐标。
  * **返回值**：`{ x = screenX, y = screenY, depth = depth }` 或 `nil`（在视线背后时）。
* `render.line3d(x1, y1, z1, x2, y2, z2, lineWidth, color)`：在 3D 空间中绘制抗锯齿连线。
* `render.draw3DBox(minX, minY, minZ, maxX, maxY, maxZ, color, fillAlpha, outlineAlpha, lineWidth)`：绘制 3D 空间包围盒。
* `render.drawEntityBox(entity, color, [partialTicks, fillAlpha, outlineAlpha, lineWidth])`：绘制实体 3D ESP 箱体。
* `render.drawTracer(entity, lineWidth, color)`：从准星向目标实体绘制 3D 追踪线。
* `render.drawItem(itemStack, x, y, [scale])`：在 2D 屏幕上渲染带光照的 3D 原版物品图标。

```lua
-- 示例：2D NameTags (基于 worldToScreen 投影)
script:on("render2d", function(event)
    for _, p in ipairs(world.getPlayers()) do
        if p:getId() ~= player.getId() then
            local pos = render.worldToScreen(p:getX(), p:getY() + 2.0, p:getZ())
            if pos then
                render.drawCenteredText(p:getName() .. " [" .. math.floor(p:getHealth()) .. " HP]", pos.x, pos.y, -1)
            end
        end
    end
end)
```

### 5.3 颜色计算工具
* `render.rgb(r, g, b)`：将 0~255 的 RGB 转换为十六进制 ARGB 整数。
* `render.rgba(r, g, b, a)`：将 0~255 的 RGBA 转换为十六进制 ARGB 整数。
* `render.rainbow(speed, offset)`：根据时间戳计算彩虹渐变色。
* `render.getThemeColor([offset])`：获取当前客户端配置的主题色（带平滑动画过渡）。

---

## 6. 原始 OpenGL 底层管线 (`gl`)

`gl` 对象向脚本完全开放了底层 **LWJGL 2.9 OpenGL** 状态机与原生顶点绘制管线，允许脚本编写任意复杂的图形渲染。

### 6.1 矩阵变换
* `gl.pushMatrix()` / `gl.popMatrix()`：入栈与出栈矩阵。
* `gl.translate(x, y, z)`：平移矩阵。
* `gl.rotate(angle, x, y, z)`：旋转矩阵。
* `gl.scale(x, y, z)`：缩放矩阵。

### 6.2 状态机控制
* `gl.enable(cap)` / `gl.disable(cap)`：开启/关闭指定 OpenGL 能力。
* `gl.enableBlend()` / `gl.disableBlend()`：开启/关闭颜色混合。
* `gl.enableDepth()` / `gl.disableDepth()`：开启/关闭深度测试。
* `gl.enableTexture2D()` / `gl.disableTexture2D()`：开启/关闭 2D 纹理映射。
* `gl.blendFunc(srcFactor, dstFactor)`：设定混合函数因子。

### 6.3 颜色、线条与顶点流
* `gl.color4f(r, g, b, a)` / `gl.color3f(r, g, b)` / `gl.color(hexColor)`：设定当前顶点着色。
* `gl.lineWidth(width)`：设定线宽。
* `gl.pointSize(size)`：设定点大小。
* `gl.begin(mode)`：开始原始顶点流（模式如 `gl.GL_LINES`, `gl.GL_QUADS`, `gl.GL_TRIANGLES`）。
* `gl.vertex2d(x, y)` / `gl.vertex3d(x, y, z)`：提交顶点。
* `gl.texCoord2d(u, v)`：提交纹理 UV 坐标。
* `gl.glEnd()`：结束并提交顶点绘制。

### 6.4 裁剪与模板缓冲 (Scissor & Stencil)
* `gl.scissor(x, y, width, height)`：开启屏幕局部矩形剪裁（超出区域不绘制）。
* `gl.stencilWrite()`：开启模板缓冲写入。
* `gl.stencilErase()`：开启模板应用。
* `gl.stencilEnd()`：关闭模板测试。

```lua
-- 示例：使用原生 OpenGL 绘制自定义旋转五角星/多边形
gl.pushMatrix()
gl.enableBlend()
gl.disableTexture2D()
gl.blendFunc(gl.GL_SRC_ALPHA, gl.GL_ONE_MINUS_SRC_ALPHA)
gl.translate(100, 100, 0)
gl.rotate(45, 0, 0, 1)

gl.color4f(1.0, 0.8, 0.2, 0.9)
gl.begin(gl.GL_TRIANGLE_FAN)
gl.vertex2d(0, 0)
for i = 0, 360, 45 do
    local rad = math.rad(i)
    gl.vertex2d(math.cos(rad) * 30, math.sin(rad) * 30)
end
gl.glEnd()

gl.enableTexture2D()
gl.disableBlend()
gl.popMatrix()
```

---

## 7. 矢量字体排版系统 (`font`)

`font` 对象允许获取客户端内置的高清矢量抗锯齿字体（`MiSans` 多字重）与图标字体。

### 7.1 字体获取
* `font.get(size)` / `font.getFont(size)`：获取当前客户端主题设定的矢量字体对象。
* `font.getIconFont(size)`：获取 FontAwesome 矢量图标字体。

### 7.2 字体渲染方法 (FontRendererWrapper)
* `fontRenderer:drawString(text, x, y, color, [dropShadow])`：绘制文字。
* `fontRenderer:drawStringWithShadow(text, x, y, color)`：绘制带阴影文字。
* `fontRenderer:drawCenteredString(text, x, y, color)`：绘制居中文字。
* `fontRenderer:getStringWidth(text)`：精确测量文字像素宽度。
* `fontRenderer:getHeight()`：获取字号高度。

```lua
-- 示例：矢量字体排版
local f = font.get(22)
local title = "Arcadium Script System"
local width = f:getStringWidth(title)
f:drawCenteredString(title, 200, 50, render.rgb(0, 200, 255))
```

---

## 8. 封包与网络流水线 (`packet` & `network`)

### 8.1 封包工厂构造 (`packet.*`)
* `packet.createC03(onGround)`：玩家移动基类封包。
* `packet.createC04(x, y, z, onGround)`：玩家坐标封包。
* `packet.createC05(yaw, pitch, onGround)`：玩家视线角度封包。
* `packet.createC06(x, y, z, yaw, pitch, onGround)`：玩家位置与视线复合封包。
* `packet.createC08(x, y, z, side, itemStack, hitX, hitY, hitZ)`：方块放置封包。
* `packet.createC07(action, x, y, z, side)`：方块挖掘封包。
* `packet.createC02(entityId, action)`：实体交互/攻击封包（`"ATTACK"`, `"INTERACT"`）。
* `packet.createC09(slot)`：手持槽位切换封包。
* `packet.createC0A()`：手臂摆动封包。
* `packet.createC01(message)`：聊天与指令发送封包。
* `packet.createS12(entityId, motionX, motionY, motionZ)`：实体击退速度模拟封包。

### 8.2 底层网络通道 (`network.*`)
* `network.send(packet)`：通过客户端正常事件总线发包。
* `network.sendNoEvent(packet)`：**直接压入 Netty Channel**，绕过客户端事件监听拦截。
* `network.receive(packet)`：向客户端主流水线模拟注入入站服务端封包。
* `network.getPing()`：获取当前玩家延迟（ms）。
* `network.getServerIP()`：获取当前服务器 IP。

```lua
-- 示例：伪造静默视线发包 (Silent Packet Rotation)
local c06 = packet.createC06(player.getX(), player.getY(), player.getZ(), targetYaw, targetPitch, player.isOnGround())
network.sendNoEvent(c06)
```

---

## 9. 客户端全局与用户身份 (`client`)

### 9.1 用户身份与权限体系 (安全隔离)
* `client.getUser()`：返回脱敏用户信息 `{ username, uid, role, group, points, isLoggedIn, avatarUrl }`。
* `client.getUsername()`：获取当前客户端用户名。
* `client.getUID()`：获取用户唯一数字 UID。
* `client.getRole()` / `client.getGroup()`：获取用户身分组（如 `"Admin"`, `"VIP"`, `"User"`）。
* `client.getPoints()`：获取用户积分。
* `client.isLoggedIn()`：获取云端登录状态。
* `client.getAvatarUrl([username])`：获取用户头像直链。

### 9.2 ClickGUI 与主题控制
* `client.openClickGui()`：呼出打开 ClickGUI 界面。
* `client.closeClickGui()`：关闭 ClickGUI。
* `client.isClickGuiOpen()`：判断 ClickGUI 是否处于打开状态。
* `client.getThemeName()`：获取当前主题名称。
* `client.getThemeColor([offset])`：获取动态计算的客户端主题色。

### 9.3 模块与属性联动
* `client.getModules()`：返回客户端所有 40+ 个模块的名称数组。
* `client.getModule(name)`：获取指定模块的包装对象（`ModuleWrapper`）：
  * `mod:getName()` / `mod:getDescription()`
  * `mod:isEnabled()` / `mod:setEnabled(state)` / `mod:toggle()`
  * `mod:getKey()` / `mod:setKey(key)`
  * `mod:getProperties()`：获取该模块的所有属性对象列表。
  * `mod:getProperty(propName)`：获取该模块的指定配置属性（`PropertyAdapter`）。
* `client.loadConfig(configName)`：加载云端/本地配置。
* `client.saveConfig(configName)`：保存云端/本地配置。

### 9.4 核心管理器直接访问 (`client.managers.*`)
* **`client.managers.rotation`**：
  * `setRotation(yaw, pitch, priority, force)`：向核心视线管理器提交目标朝向。
* **`client.managers.blink`**：
  * `startBlink()`：开启 Blink 封包暂存。
  * `releaseBlink()`：瞬间释放冲刷所有被暂存的封包。
  * `getBufferSize()`：获取当前积压封包数。
  * `isBlinking()`：判断是否处于 Blink 状态。
* **`client.managers.friend`**：
  * `isFriend(name)` / `add(name)` / `remove(name)`。
* **`client.managers.target`**：
  * `isTarget(name)` / `add(name)` / `remove(name)`。

### 9.5 杂项辅助
* `client.chat(msg)`：向客户端本地聊天框输出带前缀的提示消息。
* `client.sendChat(msg)`：向服务器发送聊天信息或指令。
* `client.playSound(name)`：播放音效。
* `client.getFPS()`：获取当前游戏帧率。
* `client.getScreenWidth()` / `client.getScreenHeight()` / `client.getScaleFactor()`。
* `client.getClipboard()` / `client.setClipboard(text)`：系统剪贴板读写。
* `client.isKeyDown(keyOrName)`：判断指定按键是否被按下。
* `client.translate(key)` / `client.isChinese()` / `client.getLanguage()`。

---

## 10. 相机视点与游戏时钟 (`camera` & `timer`)

### 10.1 相机视点 (`camera`)
* `camera.getFov()` / `camera.setFov(val)`：读取与修改当前视场角。
* `camera.getThirdPersonView()` / `camera.setThirdPersonView(val)`：获取与切换第几人称视角 (0: 第一人称, 1: 第三人称背面, 2: 第三人称正面)。
* `camera.getGamma()` / `camera.setGamma(val)`：读取与设置亮度。
* `camera.getRenderPos()`：获取当前渲染帧插值后的平滑摄像机坐标 `{ x, y, z }`。

### 10.2 游戏时钟 (`timer`)
* `timer.getSpeed()`：获取当前客户端游戏时钟速度倍率。
* `timer.setSpeed(speed)`：设定游戏时钟加速/减速（例如 `1.2` 为加速 20%）。
* `timer.reset()`：还原游戏时钟倍率为 `1.0`。
* `timer.getElapsedPartialTicks()`：获取帧平滑插值比例。

---

## 11. 现代化 HUD 注册 (`hud`)

* `hud.registerIndicator(id, content, color)`：向 HUD 侧边栏/指示栏添加动态状态行（`content` 支持字符串或实时返回字符串的回调函数）。
* `hud.removeIndicator(id)`：移除指定状态行。
* `hud.registerElement(name, callback, x, y, width, height)`：向 HUD 注册可拖拽定位的独立卡片组件。
* `hud.unregisterElement(name)`：注销 HUD 独立卡片。
* `hud.getWatermark()`：获取客户端水印字符串。
* `hud.isHudEnabled()` / `hud.setHudEnabled(state)`：读取与控制原生 HUD 模块。
* `hud.getArrayList()`：获取当前所有开启且展示在屏幕上的模块列表。

---

## 12. 异步 HTTP 与数据存储 (`http` & `storage`)

### 12.1 异步 Web 请求 (`http`)
* `http.get(url, [headers], callback)`：发起异步 HTTP GET 请求。
* `http.post(url, body, [headers], callback)`：发起异步 HTTP POST 请求。

```lua
-- 示例：异步获取 Web API 数据
http.get("https://api.github.com/zen", function(code, body)
    if code == 200 then
        print("GitHub Zen: " .. body)
    end
end)
```

### 12.2 本地持久化隔离存储 (`storage`)
* `storage.set(key, value)`：写入键值。
* `storage.get(key, [default])`：读取字符串/值。
* `storage.getNumber(key, [default])`：读取数值。
* `storage.getBoolean(key, [default])`：读取布尔值。
* `storage.save()`：将数据持久化写入 JSON 文件。

---

## 13. Zombies 模式雷达 (`zombies`)

专门针对 Hypixel Zombies 僵尸末日模式的内置探测接口：
* `zombies.isInZombies()`：判断当前是否处于 Zombies 游戏中。
* `zombies.getMapName()`：获取当前地图（如 `"Dead End"`, `"Bad Blood"`, `"Alien Arcadium"`）。
* `zombies.getWave()` / `zombies.getRound()`：获取当前回合波次。
* `zombies.getZombiesLeft()`：获取当前场上剩余僵尸数量。
* `zombies.getLuckyChestRoom()`：获取幸运箱当前所在房间位置。
* `zombies.getPowerUps()`：获取场上当前激活的 Power-Up 强化掉落物列表。

---

## 14. 事件系统全集 (Events Reference)

通过 `script:on("事件名", function(event) ... end)` 监听：

| 事件名称 | 描述 | 事件对象属性与方法 |
| :--- | :--- | :--- |
| `tick` | 游戏每 Tick 触发 (20次/秒) | `event.isPre`, `event.isPost` |
| `update` | 玩家位置更新前触发 | `event.getYaw()`, `event.getPitch()`, `event.setRotation(yaw, pitch, [priority])` |
| `playerUpdate` | 玩家实体状态更新 | `event.isPre`, `event.isPost` |
| `render2d` | 2D HUD 渲染帧触发 | `event.getPartialTicks()` |
| `render3d` | 3D 空间渲染帧触发 | `event.getPartialTicks()` |
| `packet` | 收到或发送封包触发 | `event.packet` (`LuaPacketWrapper`), `event.isSend()`, `event.isReceive()`, `event:cancel()` |
| `packetSent` | 仅在发送封包时触发 | `event.packet`, `event:cancel()` |
| `packetReceived` | 仅在收到服务端封包时触发 | `event.packet`, `event:cancel()` |
| `key` | 键盘按键按下触发 | `event.getKey()`, `event.getKeyName()` |
| `attack` | 攻击实体时触发 | `event.getTarget()` (`EntityWrapper`), `event:cancel()` |
| `strafe` | 玩家机动转向计算触发 | `event.getStrafe()`, `event.getForward()`, `event.getFriction()`, `event.setStrafe(s)`, `event.setForward(f)`, `event.setFriction(frc)` |
| `knockback` | 受到实体击退冲击时触发 | `event.getX()`, `event.getY()`, `event.getZ()`, `event.setX(x)`, `event.setY(y)`, `event.setZ(z)`, `event:cancel()` |
| `safeWalk` | 悬崖边缘边缘检测触发 | `event.isSafeWalk()`, `event.setSafeWalk(bool)` |
| `livingUpdate` | 实体生存状态刷新触发 | 通用事件包装 |
| `loadWorld` | 切换服务器或进入新世界触发 | 通用事件包装 |

---

## 15. 包装对象手册 (Wrappers Reference)

### 15.1 `EntityWrapper` (实体对象)
* `entity:getName()`, `entity:getId()`, `entity:getUUID()`
* `entity:getX()`, `entity:getY()`, `entity:getZ()`
* `entity:getMotionX()`, `entity:getMotionY()`, `entity:getMotionZ()`
* `entity:getYaw()`, `entity:getPitch()`
* `entity:getHealth()`, `entity:getMaxHealth()`
* `entity:isDead()`, `entity:isOnGround()`, `entity:isInvisible()`, `entity:isBurning()`, `entity:isSneaking()`, `entity:isSprinting()`
* `entity:getDistanceTo(targetEntity)` / `entity:getDistanceTo(x, y, z)`
* `entity:isPlayer()`, `entity:isMob()`, `entity:isAnimal()`, `entity:isItem()`
* `entity:getHeldItem()` -> `ItemStackWrapper`
* `entity:getArmorInSlot(slot)` (0: 靴子, 1: 护腿, 2: 胸甲, 3: 头盔)

### 15.2 `BlockWrapper` (方块对象)
* `block:getName()`, `block:getUnlocalizedName()`, `block:getId()`
* `block:isAir()`, `block:isSolid()`, `block:isLiquid()`
* `block:getX()`, `block:getY()`, `block:getZ()`

### 15.3 `ItemStackWrapper` (物品堆栈)
* `item:getName()`, `item:getDisplayName()`, `item:getId()`
* `item:getStackSize()`, `item:getMaxStackSize()`, `item:getDamage()`, `item:getMaxDamage()`
* `item:isBlock()`, `item:isSword()`, `item:isArmor()`, `item:isFood()`, `item:isTool()`, `item:isAir()`
* `item:getEnchantmentLevel(enchantmentId)`

### 15.4 `LuaPacketWrapper` (封包包装对象)
* 通用方法：`packet:getName()`, `packet:isCancelable()`, `packet:cancel()`
* `S08`：`packet:getX()`, `packet:getY()`, `packet:getZ()`, `packet:getYaw()`, `packet:getPitch()`, `packet:setX(v)`, `packet:setY(v)`, `packet:setZ(v)`, `packet:setYaw(v)`, `packet:setPitch(v)`
* `S12`：`packet:getEntityId()`, `packet:getMotionX()`, `packet:getMotionY()`, `packet:getMotionZ()`, `packet:setMotionX(v)`, `packet:setMotionY(v)`, `packet:setMotionZ(v)`
* `C03/C04/C05/C06`：`packet:isOnGround()`, `packet:setOnGround(v)`, `packet:getX()`, `packet:getY()`, `packet:getZ()`, `packet:getYaw()`, `packet:getPitch()`
* `C08`：`packet:getBlockX()`, `packet:getBlockY()`, `packet:getBlockZ()`, `packet:getPlacedBlockDirection()`
* `C02`：`packet:getTargetEntityId()`, `packet:getAction()`
* `C09`：`packet:getSlot()`, `packet:setSlot(v)`
* `C01`：`packet:getMessage()`, `packet:setMessage(v)`
