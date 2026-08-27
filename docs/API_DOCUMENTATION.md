# 📖 Arcadium 客户端全量 Lua 脚本 API 开发者手册 (Full API Documentation)

欢迎使用 **Arcadium** 客户端 Lua 脚本开发手册。Arcadium 为脚本开发者提供了面向高竞技性、底层高自由度、全子系统开放的脚本开发环境，涵盖**原始 OpenGL 状态机渲染、矢量字体排版、3D A* 自动寻路、GCD 鼠标微步拟合、运动学方向与虚空判定、物理轨迹前瞻预测、网络封包篡改与队列、服务端静默槽位伪造、智能配装与垃圾丢弃、鼠标键盘底层硬件模拟、跨脚本 IPC 通信**等全部系统，同时配备了严格的安全沙箱防护。

---

## 📑 目录 (Table of Contents)

1. [脚本基础与配置控件 (`script`)](#1-脚本基础与配置控件-script)
2. [战斗与自瞄引擎 (`combat`)](#2-战斗与自瞄引擎-combat)
3. [玩家控制与动作 (`player`)](#3-玩家控制与动作-player)
4. [运动学与物理微操 (`movement`)](#4-运动学与物理微操-movement)
5. [3D A* 自动寻路 (`pathfinding`)](#5-3d-a-自动寻路-pathfinding)
6. [世界与实体感知 (`world`)](#6-世界与实体感知-world)
7. [智能背包与配装矩阵 (`inventory`)](#7-智能背包与配装矩阵-inventory)
8. [鼠标/键盘输入模拟 (`input`) 与音效 (`sound`)](#8-鼠标键盘输入模拟-input-与音效-sound)
9. [2D/3D 高级渲染引擎 (`render`)](#9-2d3d-高级渲染引擎-render)
10. [原始 OpenGL 底层管线 (`gl`)](#10-原始-opengl-底层管线-gl)
11. [矢量字体排版系统 (`font`)](#11-矢量字体排版系统-font)
12. [向量数学与几何工具 (`vec` & `math`)](#12-向量数学与几何工具-vec--math)
13. [封包与网络流水线 (`packet` & `network`)](#13-封包与网络流水线-packet--network)
14. [客户端全局与用户身份 (`client`)](#14-客户端全局与用户身份-client)
15. [相机视点与游戏时钟 (`camera` & `timer`)](#15-相机视点与游戏时钟-camera--timer)
16. [现代化 HUD 注册 (`hud`)](#16-现代化-hud-注册-hud)
17. [跨脚本 IPC 通信与存储 (`ipc` & `storage`)](#17-跨脚本-ipc-通信与存储-ipc--storage)
18. [异步 HTTP 与 Web 通信 (`http`)](#18-异步-http-与-web-通信-http)
19. [Zombies 模式雷达 (`zombies`)](#19-zombies-模式雷达-zombies)
20. [事件系统全集 (Events Reference)](#20-事件系统全集-events-reference)
21. [包装对象手册 (Wrappers Reference)](#21-包装对象手册-wrappers-reference)

---

## 1. 脚本基础与配置控件 (`script`)

`script` 全局对象代表当前运行的脚本实例，用于配置元数据、在 ClickGUI 中注册交互控件、注册生命周期与事件监听。

### 1.1 脚本元数据
```lua
script.name = "UltimateCombat"
script.author = "ArcadiumMaster"
script.version = "2.0.0"
script.description = "由 Lua 驱动的全功能高竞技性辅助模块"
```

### 1.2 动态 ClickGUI 控件注册

#### `script:addBoolean(name, defaultValue)`
* **描述**：在 ClickGUI 中注册开关项。
```lua
local silentAim = script:addBoolean("Silent Aim", true)
local isEnabled = silentAim:get()
silentAim:set(false)
```

#### `script:addSlider(name, defaultValue, min, max)`
* **描述**：注册浮点数单滑块。
```lua
local reach = script:addSlider("Attack Reach", 4.2, 3.0, 6.0)
local val = reach:get()
reach:set(4.5)
```

#### `script:addIntSlider(name, defaultValue, min, max)`
* **描述**：注册整数单滑块。
```lua
local fov = script:addIntSlider("FOV Limit", 90, 30, 360)
local val = fov:get()
```

#### `script:addBounds(name, defaultMin, defaultMax, min, max)`
* **描述**：注册双滑块区间选择器（适用于随机化 CPS、攻击距离等）。
```lua
local cps = script:addBounds("CPS Limits", 9.0, 14.0, 1.0, 20.0)
local minVal = cps:getMin()
local maxVal = cps:getMax()
local randVal = cps:getRandom() -- 获取区间内的随机值
cps:setBounds(10.0, 15.0)
```

#### `script:addMode(name, modesTable, defaultMode)`
* **描述**：注册下拉/切换模式项。
```lua
local mode = script:addMode("Target Priority", {"Distance", "Health", "FOV", "Armor"}, "Health")
local curMode = mode:get()
mode:next()
mode:set("FOV")
```

#### `script:addColor(name, defaultColorHex)`
* **描述**：注册颜色选择器。
```lua
local color = script:addColor("ESP Color", render.rgb(255, 60, 60))
local c = color:get()
```

#### `script:addText(name, defaultText)`
* **描述**：注册可编辑文本框。
```lua
local prefix = script:addText("Custom Tag", "[VIP]")
local str = prefix:get()
```

#### `script:addKey(name, defaultKey)`
* **描述**：注册按键绑定项。
```lua
local key = script:addKey("Keybind", 19) -- 19 为 R 键
```

### 1.3 定时器与数据存储
* `script:setTimeout(delayMs, callback)`：延迟单次执行。
* `script:setInterval(intervalMs, callback)`：定时循环执行。
* `script:save(key, value)` / `script:load(key, default)`：脚本独立持久化存储。

---

## 2. 战斗与自瞄引擎 (`combat`)

`combat` 提供了一整套防作弊绕过级别的战斗算法：

### 2.1 GCD 视角步进拟合 (`combat.applyGCD`)
* `combat.applyGCD(targetYaw, targetPitch)`
  * **描述**：计算 Minecraft 鼠标真实微步，返回绕过 GrimAC / Matrix / Polar 视角精确度检测的 `{ yaw, pitch }`。
* `combat.getGCDSensitivity()`：获取当前鼠标灵敏度的最小 GCD 步进值。

```lua
-- 示例：计算自瞄角度并过 GCD 检查
local target = world.getNearestEntity(4.5, "player")
if target then
    local rot = player.getRotationsToEntity(target)
    if rot then
        local fixedRot = combat.applyGCD(rot.yaw, rot.pitch)
        event:setRotation(fixedRot.yaw, fixedRot.pitch, 100)
    end
end
```

### 2.2 多点 Hitbox 骨骼命中与最近向量
* `combat.getBestHitVector(entity)`
  * **描述**：计算当前视线距离目标 AABB 最近的表面相交三维点。
  * **返回值**：`{ x, y, z }` 或 `nil`。
* `combat.getHitboxPoints(entity)`
  * **描述**：生成目标包围盒上的关键检测点数组（头部、躯干、脚底、边缘棱角）。

```lua
local hitVec = combat.getBestHitVector(target)
if hitVec then
    local rot = player.getRotationsToBlock(hitVec.x, hitVec.y, hitVec.z)
    player.setRotation(rot.yaw, rot.pitch)
end
```

### 2.3 伤害与破甲计算
* `combat.getWeaponDamage(itemStack)`：计算武器基础伤害 + 锋利/火焰等附魔加成。
* `combat.getArmorReduction(entity, rawDamage)`：精确计算目标护甲值、保护附魔、抗性药水减伤后的最终伤害。

```lua
local bestSword = inventory.getStackInSlot(inventory.findBestWeapon())
local rawDamage = combat.getWeaponDamage(bestSword)
local realDamage = combat.getArmorReduction(target, rawDamage)
print("预计打在目标身上的净伤害: " .. realDamage .. " HP")
```

### 2.4 运动学前瞻追踪与攻击检测
* `combat.predictPosition(entity, ticks)`：根据目标速度向量与重力加速度预测未来第 $N$ 帧位置。
* `combat.isLookingAt(entity, maxDistance, [hitboxExpand])`：准星是否正指向目标。
* `combat.canAttack(entity, reachDistance)`：判断是否存活且处于攻击范围内。

---

## 3. 玩家控制与动作 (`player`)

### 3.1 坐标与物理运动
* `player.getX()`, `player.getY()`, `player.getZ()`, `player.getPrevX()`, `player.getPrevY()`, `player.getPrevZ()`
* `player.getMotionX()`, `player.getMotionY()`, `player.getMotionZ()`
* `player.setPosition(x, y, z)`, `player.setMotion(mx, my, mz)`
* `player.isMoving()`, `player.setSpeed(speed)`, `player.jump()`

### 3.2 视线与瞄准
* `player.getYaw()`, `player.getPitch()`, `player.setRotation(yaw, pitch)`
* `player.getRotationsToEntity(entity)` -> `{ yaw, pitch }`
* `player.getRotationsToBlock(x, y, z)` -> `{ yaw, pitch }`

### 3.3 状态与药水效果
* `player.getHealth()`, `player.getMaxHealth()`, `player.getAbsorption()`, `player.getFoodLevel()`, `player.getHurtTime()`
* `player.isBurning()`, `player.isSneaking()`, `player.isSprinting()`
* `player.getActivePotionEffects()` -> 返回数组 `{ { id, name, duration, durationTicks, amplifier, isAmbient }, ... }`
* `player.hasPotionEffect(potionId)`
* `player.getPotionDuration(potionId)`
* `player.getPotionAmplifier(potionId)`

### 3.4 服务端静默槽位伪造 (Silent Slot Spoof)
* `player.spoofSlot(slot)`：在服务端伪造手持槽位 (0~8)，本地视觉保持原样。
* `player.resetSlot()`：还原槽位。
* `player.getServerSlot()`, `player.isSlotSpoofed()`

---

## 4. 运动学与物理微操 (`movement`)

* `movement.getDirection([yaw])`：根据 WASD 输入计算当前精确移动弧度角。
* `movement.getBaseMoveSpeed()`：自动计算药水加成后的 Base Move Speed。
* `movement.getJumpMotion()`：自动计算跳跃药水加成后的跳跃初速度。
* `movement.getSpeed()`：获取当前水平合速度 $\sqrt{v_x^2 + v_z^2}$。
* `movement.isOverVoid([x, y, z])`：判断当前位置下方是否为虚空。
* `movement.getDistanceToGround()`：向下射线检测距离地面的精确高度差。
* `movement.getFallDistance()`, `movement.setFallDistance(dist)`：读取与篡改掉落高度。
* `movement.isInLiquid()`, `movement.isInWeb()`
* `movement.isCollidedHorizontally()`, `movement.isCollidedVertically()`
* `movement.getStepHeight()`, `movement.setStepHeight(h)`
* `movement.stop()`：瞬间抹除水平速度。
* `movement.forward(speed)`, `movement.strafe(speed)`

```lua
-- 示例：自动防虚空拉回
if movement.isOverVoid() and movement.getFallDistance() > 3.0 then
    player.setMotionY(0.5)
    movement.forward(0.4)
end
```

---

## 5. 3D A* 自动寻路 (`pathfinding`)

* `pathfinding.findPath(startX, startY, startZ, targetX, targetY, targetZ, [maxIterations])`
  * **描述**：运行 3D A* 算法计算从起点到终点的可行走避障路径。
  * **返回值**：`{ {x = ..., y = ..., z = ...}, ... }`。
* `pathfinding.isWalkable(x, y, z)`：判断指定方块空间是否可供玩家站立通行。

```lua
-- 示例：计算到目标的寻路节点
local path = pathfinding.findPath(math.floor(player.getX()), math.floor(player.getY()), math.floor(player.getZ()), 100, 64, 200, 500)
for i, node in ipairs(path) do
    print(string.format("Node %d: (%d, %d, %d)", i, node.x, node.y, node.z))
end
```

---

## 6. 世界与实体感知 (`world`)

### 6.1 实体检索
* `world.getEntities()`, `world.getPlayers()`, `world.getMobs()`, `world.getAnimals()`, `world.getItems()`
* `world.getEntityById(id)`
* `world.getNearestEntity(maxDist, [typeFilter])` (过滤器支持 `"player"`, `"mob"`, `"animal"`, `"all"`)
* `world.getEntitiesInAABB(minX, minY, minZ, maxX, maxY, maxZ)`

### 6.2 方块、瓦片实体与环境
* `world.getBlock(x, y, z)`, `world.getBlockAt(x, y, z)`
* `world.searchBlocks(radius, blockIdOrName)`：以玩家为中心扫描特定方块（如钻石矿、箱子、床）。
* `world.getSignText(x, y, z)`：读取告示牌四行文字。
* `world.getBlockHardness(x, y, z)`, `world.getBlockSlipperiness(x, y, z)`
* `world.spawnParticle(particleName, x, y, z, vx, vy, vz)`：生成粒子效果。
* `world.getTime()`, `world.setTime(time)`, `world.isRaining()`, `world.getScoreboard()`

### 6.3 物理前瞻模拟预测与射线相交
* `world.simulatePlayer(ticks, [forward, strafe, jump, sneak, yaw, pitch, sprint])`
* `world.createSimulation()`
* `world.raycastBlock(distance, [yaw, pitch])`
* `world.raycastEntity(distance, [yaw, pitch])`
* `world.canPlaceBlock(x, y, z, side)`, `world.placeBlock(x, y, z, side, hx, hy, hz)`

---

## 7. 智能背包与配装矩阵 (`inventory`)

### 7.1 最优装备与工具识别
* `inventory.findBestWeapon()`：评估背包内全部武器并返回伤害最高者所在的槽位。
* `inventory.findBestArmor(armorType)`：评估最优防具（0: 靴子, 1: 护腿, 2: 胸甲, 3: 头盔）。
* `inventory.findItem(itemIdOrName)`：查找指定物品所在的槽位索引。
* `inventory.getItemCount(itemIdOrName)`：统计指定物品在背包内的总数量。

### 7.2 快捷槽位操作
* `inventory.swap(fromSlot, toSlot)`：快速调换两个槽位。
* `inventory.shiftClick(slot)`：模拟 Shift 快速转移。
* `inventory.dropSlot(slot, [all])`：快速丢弃指定槽位物品。
* `inventory.getSlot()`, `inventory.setSlot(slot)`
* `inventory.getStackInSlot(slot)`, `inventory.getStackInChestSlot(slot)`
* `inventory.getChestSize()`, `inventory.getChest()`
* `inventory.spoofSlot(slot)`, `inventory.resetSlot()`, `inventory.getServerSlot()`, `inventory.getServerStack()`

```lua
-- 示例：自动穿戴最强防具 (AutoArmor)
for armorType = 0, 3 do
    local best = inventory.findBestArmor(armorType)
    if best ~= -1 and best ~= (8 - armorType) then
        inventory.shiftClick(best)
    end
end
```

---

## 8. 鼠标/键盘输入模拟 (`input`) 与音效 (`sound`)

### 8.1 键盘与鼠标底层探测 (`input`)
* `input.isKeyDown(keyCode)`, `input.isMouseButtonDown(button)`
* `input.getMouseX()`, `input.getMouseY()`, `input.getMouseDX()`, `input.getMouseDY()`, `input.getDWheel()`
* `input.pressKey(keyCode)`, `input.releaseKey(keyCode)`
* `input.clickMouse(button)`
* `input.setLeftClicking(state)`, `input.setRightClicking(state)`

### 8.2 音效系统 (`sound`)
* `sound.play(name, [volume, pitch])`
* `sound.stopAll()`

---

## 9. 2D/3D 高级渲染引擎 (`render`)

### 9.1 2D 几何与 Shader
* `render.drawRect(x1, y1, x2, y2, color)`
* `render.drawRoundedRect(x, y, w, h, radius, color)`
* `render.drawOutline(x1, y1, x2, y2, lineWidth, color)`
* `render.drawGradient(x1, y1, x2, y2, color1, color2, vertical)`
* `render.drawCircle(cx, cy, radius, color)`
* `render.drawCircleOutline(cx, cy, radius, lineWidth, color)`
* `render.drawArc(cx, cy, radius, startAngle, endAngle, lineWidth, color)`：绘制动态圆弧/环形进度条。
* `render.blur(radius, x, y, width, height)`：高斯模糊虚化区域。

### 9.2 3D 世界渲染与投影
* `render.worldToScreen(x, y, z)` -> `{ x, y, depth }`
* `render.line3d(x1, y1, z1, x2, y2, z2, lineWidth, color)`
* `render.draw3DBox(minX, minY, minZ, maxX, maxY, maxZ, color, fillAlpha, outlineAlpha, lineWidth)`
* `render.drawBlockBox(x, y, z, color, [fillAlpha, outlineAlpha, lineWidth])`：高亮 3D 方块框。
* `render.drawEntityBox(entity, color, [partialTicks, fillAlpha, outlineAlpha, lineWidth])`
* `render.drawTracer(entity, lineWidth, color)`
* `render.drawItem(itemStack, x, y, [scale])`

### 9.3 颜色计算
* `render.rgb(r, g, b)`, `render.rgba(r, g, b, a)`, `render.rainbow(speed, offset)`, `render.getThemeColor([offset])`

---

## 10. 原始 OpenGL 底层管线 (`gl`)

* **矩阵操作**：`gl.pushMatrix()`, `gl.popMatrix()`, `gl.translate(x, y, z)`, `gl.rotate(ang, x, y, z)`, `gl.scale(x, y, z)`
* **能力开关**：`gl.enableBlend()`, `gl.disableBlend()`, `gl.enableDepth()`, `gl.disableDepth()`, `gl.enableTexture2D()`, `gl.disableTexture2D()`, `gl.blendFunc(src, dst)`
* **颜色与线条**：`gl.color4f(r, g, b, a)`, `gl.color(colorHex)`, `gl.lineWidth(w)`, `gl.pointSize(s)`
* **顶点流**：`gl.begin(mode)`, `gl.vertex2d(x, y)`, `gl.vertex3d(x, y, z)`, `gl.texCoord2d(u, v)`, `gl.glEnd()`
* **局部裁剪与模板测试**：`gl.scissor(x, y, w, h)`, `gl.stencilWrite()`, `gl.stencilErase()`, `gl.stencilEnd()`

---

## 11. 矢量字体排版系统 (`font`)

* `local f = font.get(20)` / `font.getIconFont(18)`
* `f:drawString(text, x, y, color, [dropShadow])`
* `f:drawStringWithShadow(text, x, y, color)`
* `f:drawCenteredString(text, cx, cy, color)`
* `f:getStringWidth(text)`, `f:getHeight()`

---

## 12. 向量数学与几何工具 (`vec` & `math`)

### 12.1 2D/3D 向量库 (`vec`)
* `local v2 = vec.create2d(x, y)`：`v2:add(ox, oy)`, `v2:sub`, `v2:mul`, `v2:div`, `v2:length()`, `v2:distanceTo(ox, oy)`
* `local v3 = vec.create3d(x, y, z)`：`v3:add(ox, oy, oz)`, `v3:sub`, `v3:mul`, `v3:div`, `v3:length()`, `v3:normalize()`, `v3:distanceTo(ox, oy, oz)`

### 12.2 数学插值与常用函数 (`math`)
* `math.interpolate(current, target, speed)`
* `math.clamp(val, min, max)`
* `math.wrapAngle180(angle)`
* `math.round(val, decimals)`
* `math.randomFloat(min, max)`, `math.randomInt(min, max)`

---

## 13. 封包与网络流水线 (`packet` & `network`)

### 13.1 封包工厂构造
* `packet.createC03(onGround)`, `packet.createC04(x, y, z, onGround)`, `packet.createC05(yaw, pitch, onGround)`, `packet.createC06(x, y, z, yaw, pitch, onGround)`
* `packet.createC08(x, y, z, side, itemStack, hx, hy, hz)`, `packet.createC07(action, x, y, z, side)`, `packet.createC02(entityId, action)`, `packet.createC09(slot)`, `packet.createC01(msg)`

### 13.2 网络通道
* `network.send(packet)`：走正常客户端事件流水线。
* `network.sendNoEvent(packet)`：**直接压入 Netty Channel** 绕过事件监听。
* `network.receive(packet)`：模拟注入服务端封包。
* `network.getPing()`, `network.getServerIP()`

---

## 14. 客户端全局与用户身份 (`client`)

* **脱敏用户身份**：`client.getUser()` -> `{ username, uid, role, group, points, isLoggedIn, avatarUrl }`, `client.getUsername()`, `client.getUID()`, `client.getRole()`, `client.getGroup()`, `client.getPoints()`, `client.isLoggedIn()`, `client.getAvatarUrl()`
* **ClickGUI 控制**：`client.openClickGui()`, `client.closeClickGui()`, `client.isClickGuiOpen()`, `client.getThemeName()`, `client.getThemeColor()`
* **模块联动**：`client.getModules()`, `client.getModule(name)` (`getName`, `getDescription`, `isEnabled`, `setEnabled`, `toggle`, `getKey`, `setKey`, `getProperties`, `getProperty`)
* **配置系统**：`client.loadConfig(name)`, `client.saveConfig(name)`
* **核心管理器直连**：
  * `client.managers.rotation.setRotation(yaw, pitch, priority, force)`
  * `client.managers.blink.startBlink()`, `client.managers.blink.releaseBlink()`, `client.managers.blink.getBufferSize()`, `client.managers.blink.isBlinking()`
  * `client.managers.friend.isFriend(name)`, `client.managers.friend.add(name)`, `client.managers.friend.remove(name)`
  * `client.managers.target.isTarget(name)`, `client.managers.target.add(name)`, `client.managers.target.remove(name)`
* **杂项辅助**：`client.chat(msg)`, `client.sendChat(msg)`, `client.getFPS()`, `client.getScreenWidth()`, `client.getScreenHeight()`, `client.getClipboard()`, `client.setClipboard(text)`, `client.translate(key)`

---

## 15. 相机视点与游戏时钟 (`camera` & `timer`)

* `camera.getFov()`, `camera.setFov(val)`, `camera.getThirdPersonView()`, `camera.setThirdPersonView(val)`, `camera.getGamma()`, `camera.setGamma(val)`, `camera.getRenderPos()` -> `{ x, y, z }`
* `timer.getSpeed()`, `timer.setSpeed(speed)`, `timer.reset()`, `timer.getElapsedPartialTicks()`

---

## 16. 现代化 HUD 注册 (`hud`)

* `hud.registerIndicator(id, content, color)`：向 HUD 注册动态状态行（支持传入实时回调函数）。
* `hud.removeIndicator(id)`
* `hud.registerElement(name, renderCallback, x, y, width, height)`：向 HUD 注册可拖拽定位的独立卡片组件。
* `hud.unregisterElement(name)`
* `hud.getWatermark()`, `hud.isHudEnabled()`, `hud.setHudEnabled(state)`, `hud.getArrayList()`

---

## 17. 跨脚本 IPC 通信与存储 (`ipc` & `storage`)

### 17.1 跨脚本 IPC 通信
```lua
-- 脚本 A 广播数据
ipc.broadcast("TargetLocked", { name = "EnemyPlayer", x = 100, y = 64, z = 200 })

-- 脚本 B 监听广播
ipc.on("TargetLocked", function(data)
    print("收到目标锁定广播: " .. data.name)
end)
```

### 17.2 独立沙箱 JSON 存储
* `storage.set(key, value)`, `storage.get(key, [default])`, `storage.getNumber(key, [default])`, `storage.getBoolean(key, [default])`, `storage.save()`

---

## 18. 异步 HTTP 与 Web 通信 (`http`)

* `http.get(url, [headers], callback)`
* `http.post(url, body, [headers], callback)`

```lua
http.get("https://api.github.com/zen", function(code, body)
    if code == 200 then
        print("GitHub Zen: " .. body)
    end
end)
```

---

## 19. Zombies 模式雷达 (`zombies`)

* `zombies.isInZombies()`, `zombies.getMapName()`, `zombies.getWave()` / `zombies.getRound()`, `zombies.getZombiesLeft()`, `zombies.getLuckyChestRoom()`, `zombies.getPowerUps()`

---

## 20. 事件系统全集 (Events Reference)

| 事件名称 | 触发时机 | 常用字段与方法 |
| :--- | :--- | :--- |
| `tick` | 每 Tick 触发 (20次/秒) | `event.isPre`, `event.isPost` |
| `update` | 玩家位置更新前触发 | `event.getYaw()`, `event.getPitch()`, `event.setRotation(yaw, pitch, [priority])` |
| `playerUpdate` | 玩家状态刷新 | `event.isPre`, `event.isPost` |
| `render2d` | 2D HUD 绘制帧 | `event.getPartialTicks()` |
| `render3d` | 3D 场景绘制帧 | `event.getPartialTicks()` |
| `packet` | 封包收发触发 | `event.packet` (`LuaPacketWrapper`), `event.isSend()`, `event.isReceive()`, `event:cancel()` |
| `packetSent` | 仅在发包时触发 | `event.packet`, `event:cancel()` |
| `packetReceived` | 仅在收包时触发 | `event.packet`, `event:cancel()` |
| `key` | 键盘按键触发 | `event.getKey()`, `event.getKeyName()` |
| `attack` | 攻击实体触发 | `event.getTarget()` (`EntityWrapper`), `event:cancel()` |
| `strafe` | 玩家移动计算触发 | `event.getStrafe()`, `event.getForward()`, `event.getFriction()`, `event.setStrafe(s)`, `event.setForward(f)`, `event.setFriction(frc)` |
| `knockback` | 受到击退时触发 | `event.getX()`, `event.getY()`, `event.getZ()`, `event.setX(x)`, `event.setY(y)`, `event.setZ(z)`, `event:cancel()` |
| `safeWalk` | 悬崖防掉落检测 | `event.isSafeWalk()`, `event.setSafeWalk(bool)` |
| `livingUpdate` | 实体生存状态刷新 | 通用包装 |
| `loadWorld` | 世界载入/切图 | 通用包装 |

---

## 21. 包装对象手册 (Wrappers Reference)

### 21.1 `EntityWrapper`
* `getName()`, `getId()`, `getUUID()`, `getX()`, `getY()`, `getZ()`, `getMotionX()`, `getMotionY()`, `getMotionZ()`, `getYaw()`, `getPitch()`, `getHealth()`, `getMaxHealth()`, `isDead()`, `isOnGround()`, `isInvisible()`, `isBurning()`, `isSneaking()`, `isSprinting()`, `getDistanceTo(target)`, `isPlayer()`, `isMob()`, `isAnimal()`, `isItem()`, `getHeldItem()`, `getArmorInSlot(slot)`

### 21.2 `BlockWrapper`
* `getName()`, `getUnlocalizedName()`, `getId()`, `isAir()`, `isSolid()`, `isLiquid()`, `getX()`, `getY()`, `getZ()`

### 21.3 `ItemStackWrapper`
* `getName()`, `getDisplayName()`, `getId()`, `getStackSize()`, `getMaxStackSize()`, `getDamage()`, `getMaxDamage()`, `isBlock()`, `isSword()`, `isArmor()`, `isFood()`, `isTool()`, `isAir()`, `getEnchantmentLevel(id)`

### 21.4 `LuaPacketWrapper`
* 通用：`getName()`, `isCancelable()`, `cancel()`
* S08：`getX()`, `getY()`, `getZ()`, `getYaw()`, `getPitch()`, `setX()`, `setY()`, `setZ()`, `setYaw()`, `setPitch()`
* S12：`getEntityId()`, `getMotionX()`, `getMotionY()`, `getMotionZ()`, `setMotionX()`, `setMotionY()`, `setMotionZ()`
* C03/C04/C05/C06：`isOnGround()`, `setOnGround()`, `getX()`, `getY()`, `getZ()`, `getYaw()`, `getPitch()`
* C08：`getBlockX()`, `getBlockY()`, `getBlockZ()`, `getPlacedBlockDirection()`
* C02：`getTargetEntityId()`, `getAction()`
* C09：`getSlot()`, `setSlot()`
* C01：`getMessage()`, `setMessage()`
