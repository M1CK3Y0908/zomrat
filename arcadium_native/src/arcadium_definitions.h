#pragma once

const char* const g_ArcadiumTypeDefinitions = R"lua(---@meta

--- Arcadium Client Lua 5.2+ Embedded Scripting API Type Definitions
--- For EmmyLua, Lua Language Server (LuaLS), and Visual Studio Code

--- =========================================================================
--- SCRIPT METADATA & CONTROL
--- =========================================================================

---@class ScriptModule
---@field name string
---@field author string
---@field version string
---@field description string
script = {}

---@class BooleanProperty
---@field get fun(): boolean
---@field set fun(val: boolean)

---@class FloatProperty
---@field get fun(): number
---@field set fun(val: number)

---@class IntProperty
---@field get fun(): number
---@field set fun(val: number)

---@class BoundsProperty
---@field getMin fun(): number
---@field getMax fun(): number
---@field getRandom fun(): number
---@field setBounds fun(min: number, max: number)

---@class ModeProperty
---@field get fun(): string
---@field set fun(mode: string)
---@field next fun(): string

---@class ColorProperty
---@field get fun(): number
---@field set fun(hex: number)

---@class TextProperty
---@field get fun(): string
---@field set fun(text: string)

---@class KeyProperty
---@field get fun(): number
---@field set fun(keyCode: number)

---@param name string
---@param defaultValue boolean
---@return BooleanProperty
function script:addBoolean(name, defaultValue) end

---@param name string
---@param defaultValue number
---@param min number
---@param max number
---@return FloatProperty
function script:addSlider(name, defaultValue, min, max) end

---@param name string
---@param defaultValue number
---@param min number
---@param max number
---@return IntProperty
function script:addIntSlider(name, defaultValue, min, max) end

---@param name string
---@param defaultMin number
---@param defaultMax number
---@param min number
---@param max number
---@return BoundsProperty
function script:addBounds(name, defaultMin, defaultMax, min, max) end

---@param name string
---@param modes string[]
---@param defaultMode string
---@return ModeProperty
function script:addMode(name, modes, defaultMode) end

---@param name string
---@param defaultHex number
---@return ColorProperty
function script:addColor(name, defaultHex) end

---@param name string
---@param defaultText string
---@return TextProperty
function script:addText(name, defaultText) end

---@param name string
---@param defaultKey number
---@return KeyProperty
function script:addKey(name, defaultKey) end

---@param eventName "tick"|"update"|"playerUpdate"|"livingUpdate"|"render2d"|"render3d"|"packet"|"packetSent"|"packetReceived"|"key"|"attack"|"strafe"|"knockback"|"safeWalk"|"loadWorld"|"enable"|"disable"
---@param callback fun(event: any)
function script:on(eventName, callback) end

---@param delayMs number
---@param callback fun()
---@return number
function script:setTimeout(delayMs, callback) end

---@param handle number
function script:clearTimeout(handle) end

---@param intervalMs number
---@param callback fun()
---@return number
function script:setInterval(intervalMs, callback) end

---@param handle number
function script:clearInterval(handle) end

---@param key string
---@param value any
function script:save(key, value) end

---@param key string
---@param defaultVal any
---@return any
function script:load(key, defaultVal) end

--- =========================================================================
--- COMBAT SYSTEM
--- =========================================================================

combat = {}

---@param targetYaw number
---@param targetPitch number
---@return { yaw: number, pitch: number }
function combat.applyGCD(targetYaw, targetPitch) end

---@return number
function combat.getGCDSensitivity() end

---@param entity EntityWrapper
---@return { x: number, y: number, z: number }|nil
function combat.getBestHitVector(entity) end

---@param entity EntityWrapper
---@return { x: number, y: number, z: number }[]
function combat.getHitboxPoints(entity) end

---@param itemStack ItemStackWrapper
---@return number
function combat.getWeaponDamage(itemStack) end

---@param entity EntityWrapper
---@param rawDamage number
---@return number
function combat.getArmorReduction(entity, rawDamage) end

---@param entity EntityWrapper
---@param ticks number
---@return { x: number, y: number, z: number }
function combat.predictPosition(entity, ticks) end

---@param entity EntityWrapper
---@param maxDistance number
---@param hitboxExpand? number
---@return boolean
function combat.isLookingAt(entity, maxDistance, hitboxExpand) end

---@param entity EntityWrapper
---@param reachDistance number
---@return boolean
function combat.canAttack(entity, reachDistance) end

--- =========================================================================
--- MOVEMENT SYSTEM
--- =========================================================================

movement = {}

---@param yaw? number
---@return number
function movement.getDirection(yaw) end

---@return number
function movement.getBaseMoveSpeed() end

---@return number
function movement.getJumpMotion() end

---@return number
function movement.getSpeed() end

---@param x? number
---@param y? number
---@param z? number
---@return boolean
function movement.isOverVoid(x, y, z) end

---@return number
function movement.getDistanceToGround() end

---@return number
function movement.getFallDistance() end

---@param dist number
function movement.setFallDistance(dist) end

---@return boolean
function movement.isInLiquid() end

---@return boolean
function movement.isInWeb() end

---@return boolean
function movement.isCollidedHorizontally() end

---@return boolean
function movement.isCollidedVertically() end

---@return number
function movement.getStepHeight() end

---@param h number
function movement.setStepHeight(h) end

function movement.stop() end

---@param speed number
function movement.forward(speed) end

---@param speed number
function movement.strafe(speed) end

--- =========================================================================
--- PATHFINDING SYSTEM
--- =========================================================================

pathfinding = {}

---@param startX number
---@param startY number
---@param startZ number
---@param targetX number
---@param targetY number
---@param targetZ number
---@param maxIterations? number
---@return { x: number, y: number, z: number }[]
function pathfinding.findPath(startX, startY, startZ, targetX, targetY, targetZ, maxIterations) end

---@param x number
---@param y number
---@param z number
---@return boolean
function pathfinding.isWalkable(x, y, z) end

--- =========================================================================
--- PLAYER STATE & CONTROL
--- =========================================================================

player = {}

---@return number
function player.getX() end
---@return number
function player.getY() end
---@return number
function player.getZ() end
---@return number
function player.getPrevX() end
---@return number
function player.getPrevY() end
---@return number
function player.getPrevZ() end
---@return number
function player.getMotionX() end
---@return number
function player.getMotionY() end
---@return number
function player.getMotionZ() end
---@return number
function player.getYaw() end
---@return number
function player.getPitch() end
---@return number
function player.getHealth() end
---@return number
function player.getMaxHealth() end
---@return number
function player.getAbsorption() end
---@return number
function player.getFoodLevel() end
---@return number
function player.getHurtTime() end
---@return number
function player.getBPS() end
---@return boolean
function player.isMoving() end
---@return boolean
function player.isSneaking() end
---@return boolean
function player.isSprinting() end
---@return boolean
function player.isOnGround() end
---@return boolean
function player.isBurning() end
---@return number
function player.getId() end

---@param x number
---@param y number
---@param z number
function player.setPosition(x, y, z) end

---@param mx number
---@param my number
---@param mz number
function player.setMotion(mx, my, mz) end

---@param mx number
function player.setMotionX(mx) end
---@param my number
function player.setMotionY(my) end
---@param mz number
function player.setMotionZ(mz) end

---@param yaw number
function player.setYaw(yaw) end
---@param pitch number
function player.setPitch(pitch) end
---@param yaw number
---@param pitch number
function player.setRotation(yaw, pitch) end

---@param s boolean
function player.setSneaking(s) end
---@param s boolean
function player.setSprinting(s) end
---@param s boolean
function player.setOnGround(s) end

function player.jump() end
function player.swingItem() end
function player.respawn() end

---@param entity EntityWrapper
---@return { yaw: number, pitch: number }
function player.getRotationsToEntity(entity) end

---@param x number
---@param y number
---@param z number
---@return { yaw: number, pitch: number }
function player.getRotationsToBlock(x, y, z) end

---@return { id: number, name: string, amplifier: number, duration: number }[]
function player.getActivePotionEffects() end

---@param id number
---@return boolean
function player.hasPotionEffect(id) end

---@param id number
---@return number
function player.getPotionDuration(id) end

---@param id number
---@return number
function player.getPotionAmplifier(id) end

---@param slot number
function player.spoofSlot(slot) end
function player.resetSlot() end
---@return number
function player.getServerSlot() end
---@return boolean
function player.isSlotSpoofed() end

--- =========================================================================
--- WORLD PERCEPTION
--- =========================================================================

world = {}

---@return EntityWrapper[]
function world.getEntities() end
---@return EntityWrapper[]
function world.getPlayers() end
---@return EntityWrapper[]
function world.getMobs() end
---@return EntityWrapper[]
function world.getAnimals() end
---@return EntityWrapper[]
function world.getItems() end

---@param id number
---@return EntityWrapper|nil
function world.getEntityById(id) end

---@param maxDist number
---@param typeFilter? string
---@return EntityWrapper|nil
function world.getNearestEntity(maxDist, typeFilter) end

---@param minX number
---@param minY number
---@param minZ number
---@param maxX number
---@param maxY number
---@param maxZ number
---@return EntityWrapper[]
function world.getEntitiesInAABB(minX, minY, minZ, maxX, maxY, maxZ) end

---@param x number
---@param y number
---@param z number
---@return BlockWrapper
function world.getBlock(x, y, z) end

---@param x number
---@param y number
---@param z number
---@return BlockWrapper
function world.getBlockAt(x, y, z) end

---@param radius number
---@param blockIdOrName string|number
---@return { x: number, y: number, z: number }[]
function world.searchBlocks(radius, blockIdOrName) end

---@param x number
---@param y number
---@param z number
---@return string[]
function world.getSignText(x, y, z) end

---@param x number
---@param y number
---@param z number
---@return number
function world.getBlockHardness(x, y, z) end

---@param x number
---@param y number
---@param z number
---@return number
function world.getBlockSlipperiness(x, y, z) end

---@param name string
---@param x number
---@param y number
---@param z number
---@param vx number
---@param vy number
---@param vz number
function world.spawnParticle(name, x, y, z, vx, vy, vz) end

---@return number
function world.getTime() end
---@param t number
function world.setTime(t) end
---@return boolean
function world.isRaining() end
---@return string[]
function world.getScoreboard() end

---@param distance number
---@param yaw? number
---@param pitch? number
---@return RayTraceResultWrapper|nil
function world.raycastBlock(distance, yaw, pitch) end

---@param distance number
---@param yaw? number
---@param pitch? number
---@return EntityWrapper|nil
function world.raycastEntity(distance, yaw, pitch) end

---@return SimulationWrapper
function world.createSimulation() end

---@param ticks number
---@param options? table
---@return SimulationWrapper
function world.simulatePlayer(ticks, options) end

--- =========================================================================
--- SMART INVENTORY
--- =========================================================================

inventory = {}

---@return number
function inventory.findBestWeapon() end

---@param armorType number 0: boots, 1: leggings, 2: chest, 3: helmet
---@return number
function inventory.findBestArmor(armorType) end

---@param itemIdOrName string|number
---@return number
function inventory.findItem(itemIdOrName) end

---@param itemIdOrName string|number
---@return number
function inventory.getItemCount(itemIdOrName) end

---@return number
function inventory.getSlot() end
---@param slot number
function inventory.setSlot(slot) end

---@param slot number
---@return ItemStackWrapper|nil
function inventory.getStackInSlot(slot) end

---@param slot number
---@return ItemStackWrapper|nil
function inventory.getStackInChestSlot(slot) end

---@return number
function inventory.getChestSize() end

---@param fromSlot number
---@param toSlot number
function inventory.swap(fromSlot, toSlot) end

---@param slot number
function inventory.shiftClick(slot) end

---@param slot number
---@param all? boolean
function inventory.dropSlot(slot, all) end

---@param slot number
function inventory.spoofSlot(slot) end
function inventory.resetSlot() end
---@return number
function inventory.getServerSlot() end
---@return ItemStackWrapper|nil
function inventory.getServerStack() end

--- =========================================================================
--- HARDWARE INPUT & AUDIO
--- =========================================================================

input = {}
---@param keyCode number
---@return boolean
function input.isKeyDown(keyCode) end
---@param keyCode number
function input.pressKey(keyCode) end
---@param keyCode number
function input.releaseKey(keyCode) end
---@param button number 0: left, 1: right, 2: middle
---@return boolean
function input.isMouseButtonDown(button) end
---@return number
function input.getMouseX() end
---@return number
function input.getMouseY() end
---@return number
function input.getMouseDX() end
---@return number
function input.getMouseDY() end
---@return number
function input.getDWheel() end
---@param button number
function input.clickMouse(button) end
---@param state boolean
function input.setLeftClicking(state) end
---@param state boolean
function input.setRightClicking(state) end

sound = {}
---@param name string
---@param volume? number
---@param pitch? number
function sound.play(name, volume, pitch) end
function sound.stopAll() end

--- =========================================================================
--- RENDER & OPENGL
--- =========================================================================

render = {}
---@param x1 number
---@param y1 number
---@param x2 number
---@param y2 number
---@param color number
function render.drawRect(x1, y1, x2, y2, color) end

---@param x number
---@param y number
---@param w number
---@param h number
---@param radius number
---@param color number
function render.drawRoundedRect(x, y, w, h, radius, color) end

---@param x1 number
---@param y1 number
---@param x2 number
---@param y2 number
---@param lineWidth number
---@param color number
function render.drawOutline(x1, y1, x2, y2, lineWidth, color) end

---@param cx number
---@param cy number
---@param radius number
---@param color number
function render.drawCircle(cx, cy, radius, color) end

---@param cx number
---@param cy number
---@param radius number
---@param lineWidth number
---@param color number
function render.drawCircleOutline(cx, cy, radius, lineWidth, color) end

---@param cx number
---@param cy number
---@param radius number
---@param startAngle number
---@param endAngle number
---@param lineWidth number
---@param color number
function render.drawArc(cx, cy, radius, startAngle, endAngle, lineWidth, color) end

---@param radius number
---@param x number
---@param y number
---@param w number
---@param h number
function render.blur(radius, x, y, w, h) end

---@param x number
---@param y number
---@param z number
---@return { x: number, y: number, depth: number }|nil
function render.worldToScreen(x, y, z) end

---@param x1 number
---@param y1 number
---@param z1 number
---@param x2 number
---@param y2 number
---@param z2 number
---@param lineWidth number
---@param color number
function render.line3d(x1, y1, z1, x2, y2, z2, lineWidth, color) end

---@param x number
---@param y number
---@param z number
---@param color number
---@param fillAlpha? number
---@param outlineAlpha? number
---@param lineWidth? number
function render.drawBlockBox(x, y, z, color, fillAlpha, outlineAlpha, lineWidth) end

---@param entity EntityWrapper
---@param color number
---@param fillAlpha? number
---@param outlineAlpha? number
---@param lineWidth? number
function render.drawEntityESP(entity, color, fillAlpha, outlineAlpha, lineWidth) end

---@param entity EntityWrapper
---@param lineWidth number
---@param color number
function render.drawTracer(entity, lineWidth, color) end

---@param itemStack ItemStackWrapper
---@param x number
---@param y number
---@param scale? number
function render.drawItem(itemStack, x, y, scale) end

---@param r number
---@param g number
---@param b number
---@return number
function render.rgb(r, g, b) end

---@param r number
---@param g number
---@param b number
---@param a number
---@return number
function render.rgba(r, g, b, a) end

---@param speed number
---@param offset number
---@return number
function render.rainbow(speed, offset) end

---@param offset? number
---@return number
function render.getThemeColor(offset) end

gl = {}
function gl.pushMatrix() end
function gl.popMatrix() end
---@param x number
---@param y number
---@param z number
function gl.translate(x, y, z) end
---@param ang number
---@param x number
---@param y number
---@param z number
function gl.rotate(ang, x, y, z) end
---@param x number
---@param y number
---@param z number
function gl.scale(x, y, z) end
function gl.enableBlend() end
function gl.disableBlend() end
function gl.enableDepth() end
function gl.disableDepth() end
function gl.enableTexture2D() end
function gl.disableTexture2D() end
---@param src number
---@param dst number
function gl.blendFunc(src, dst) end
---@param r number
---@param g number
---@param b number
---@param a number
function gl.color4f(r, g, b, a) end
---@param hex number
function gl.color(hex) end
---@param w number
function gl.lineWidth(w) end
---@param s number
function gl.pointSize(s) end
---@param mode number 0: POINTS, 1: LINES, 4: TRIANGLES, 7: QUADS, 9: POLYGON
function gl.begin(mode) end
---@param x number
---@param y number
function gl.vertex2d(x, y) end
---@param x number
---@param y number
---@param z number
function gl.vertex3d(x, y, z) end
---@param u number
---@param v number
function gl.texCoord2d(u, v) end
function gl.glEnd() end
---@param x number
---@param y number
---@param w number
---@param h number
function gl.scissor(x, y, w, h) end
function gl.stencilWrite() end
function gl.stencilErase() end
function gl.stencilEnd() end

--- =========================================================================
--- VECTOR FONT
--- =========================================================================

---@class FontRendererInstance
---@field drawString fun(self: FontRendererInstance, text: string, x: number, y: number, color: number, dropShadow?: boolean)
---@field drawStringWithShadow fun(self: FontRendererInstance, text: string, x: number, y: number, color: number)
---@field drawCenteredString fun(self: FontRendererInstance, text: string, centerX: number, y: number, color: number)
---@field getStringWidth fun(self: FontRendererInstance, text: string): number
---@field getHeight fun(self: FontRendererInstance): number

font = {}
---@param size number
---@return FontRendererInstance
function font.get(size) end
---@param size number
---@return FontRendererInstance
function font.getIconFont(size) end

--- =========================================================================
--- VECTORS & MATH
--- =========================================================================

---@class Vector2DInstance
---@field x number
---@field y number
---@field add fun(self: Vector2DInstance, x: number, y: number): Vector2DInstance
---@field sub fun(self: Vector2DInstance, x: number, y: number): Vector2DInstance
---@field mul fun(self: Vector2DInstance, f: number): Vector2DInstance
---@field div fun(self: Vector2DInstance, f: number): Vector2DInstance
---@field length fun(self: Vector2DInstance): number
---@field normalize fun(self: Vector2DInstance): Vector2DInstance
---@field distanceTo fun(self: Vector2DInstance, x: number, y: number): number

---@class Vector3DInstance
---@field x number
---@field y number
---@field z number
---@field add fun(self: Vector3DInstance, x: number, y: number, z: number): Vector3DInstance
---@field sub fun(self: Vector3DInstance, x: number, y: number, z: number): Vector3DInstance
---@field mul fun(self: Vector3DInstance, f: number): Vector3DInstance
---@field div fun(self: Vector3DInstance, f: number): Vector3DInstance
---@field length fun(self: Vector3DInstance): number
---@field normalize fun(self: Vector3DInstance): Vector3DInstance
---@field distanceTo fun(self: Vector3DInstance, x: number, y: number, z: number): number

vec = {}
---@param x number
---@param y number
---@return Vector2DInstance
function vec.create2d(x, y) end
---@param x number
---@param y number
---@param z number
---@return Vector3DInstance
function vec.create3d(x, y, z) end

math.interpolate = function(current, target, speed) return 0 end
math.clamp = function(val, min, max) return 0 end
math.wrapAngle180 = function(angle) return 0 end
math.round = function(val, decimals) return 0 end
math.randomFloat = function(min, max) return 0 end
math.randomInt = function(min, max) return 0 end

--- =========================================================================
--- PACKET & NETWORK
--- =========================================================================

packet = {}
---@param msg string
---@return LuaPacketWrapper
function packet.createC01(msg) end
---@param entityId number
---@param action "ATTACK"|"INTERACT"|"INTERACT_AT"
---@return LuaPacketWrapper
function packet.createC02(entityId, action) end
---@param onGround boolean
---@return LuaPacketWrapper
function packet.createC03(onGround) end
---@param x number
---@param y number
---@param z number
---@param onGround boolean
---@return LuaPacketWrapper
function packet.createC04(x, y, z, onGround) end
---@param yaw number
---@param pitch number
---@param onGround boolean
---@return LuaPacketWrapper
function packet.createC05(yaw, pitch, onGround) end
---@param x number
---@param y number
---@param z number
---@param yaw number
---@param pitch number
---@param onGround boolean
---@return LuaPacketWrapper
function packet.createC06(x, y, z, yaw, pitch, onGround) end
---@param action "START_DESTROY_BLOCK"|"ABORT_DESTROY_BLOCK"|"STOP_DESTROY_BLOCK"|"DROP_ALL_ITEMS"|"DROP_ITEM"|"RELEASE_USE_ITEM"
---@param x number
---@param y number
---@param z number
---@param side number
---@return LuaPacketWrapper
function packet.createC07(action, x, y, z, side) end
---@param x number
---@param y number
---@param z number
---@param side number
---@param itemStack ItemStackWrapper
---@param hitX number
---@param hitY number
---@param hitZ number
---@return LuaPacketWrapper
function packet.createC08(x, y, z, side, itemStack, hitX, hitY, hitZ) end
---@param slot number
---@return LuaPacketWrapper
function packet.createC09(slot) end
---@return LuaPacketWrapper
function packet.createC0A() end
---@param entityId number
---@param action "START_SPRINTING"|"STOP_SPRINTING"|"START_SNEAKING"|"STOP_SNEAKING"|"RIDING_JUMP"|"OPEN_INVENTORY"
---@return LuaPacketWrapper
function packet.createC0B(entityId, action) end

network = {}
---@param pkt LuaPacketWrapper
function network.send(pkt) end
---@param pkt LuaPacketWrapper
function network.sendNoEvent(pkt) end
---@param pkt LuaPacketWrapper
function network.receive(pkt) end
---@return number
function network.getPing() end
---@return string
function network.getServerIP() end

--- =========================================================================
--- CLIENT GLOBAL & MANAGERS
--- =========================================================================

client = {
    managers = {
        rotation = {
            ---@param yaw number
            ---@param pitch number
            ---@param priority number
            ---@param force? boolean
            setRotation = function(yaw, pitch, priority, force) end
        },
        blink = {
            startBlink = function() end,
            releaseBlink = function() end,
            getBufferSize = function() return 0 end,
            isBlinking = function() return false end
        },
        friend = {
            ---@param name string
            ---@return boolean
            isFriend = function(name) return false end,
            ---@param name string
            add = function(name) end,
            ---@param name string
            remove = function(name) end
        },
        target = {
            ---@param name string
            ---@return boolean
            isTarget = function(name) return false end,
            ---@param name string
            add = function(name) end,
            ---@param name string
            remove = function(name) end
        }
    }
}

---@return { username: string, uid: number, role: string, group: string, points: number, avatarUrl: string }
function client.getUser() end
---@return string
function client.getUsername() end
---@return number
function client.getUID() end
---@return string
function client.getRole() end
---@return number
function client.getPoints() end
---@return boolean
function client.isLoggedIn() end
---@return string
function client.getAvatarUrl() end

function client.openClickGui() end
function client.closeClickGui() end
---@return boolean
function client.isClickGuiOpen() end
---@return string
function client.getThemeName() end
---@return number
function client.getThemeColor() end

---@param msg string
function client.chat(msg) end
---@param msg string
function client.sendChat(msg) end
---@return number
function client.getFPS() end
---@return number
function client.getScreenWidth() end
---@return number
function client.getScreenHeight() end
---@return string
function client.getClipboard() end
---@param text string
function client.setClipboard(text) end
---@param key string
---@return string
function client.translate(key) end

--- =========================================================================
--- CAMERA & TIMER
--- =========================================================================

camera = {}
---@return number
function camera.getFov() end
---@param fov number
function camera.setFov(fov) end
---@return number 0: First, 1: Third Back, 2: Third Front
function camera.getThirdPersonView() end
---@param mode number
function camera.setThirdPersonView(mode) end
---@return number
function camera.getGamma() end
---@param gamma number
function camera.setGamma(gamma) end
---@return { x: number, y: number, z: number }
function camera.getRenderPos() end

timer = {}
---@return number
function timer.getSpeed() end
---@param speed number
function timer.setSpeed(speed) end
function timer.reset() end
---@return number
function timer.getElapsedPartialTicks() end

--- =========================================================================
--- HUD OVERLAY SYSTEM
--- =========================================================================

hud = {}
---@param id string
---@param content string|fun(): string
---@param color? number
function hud.registerIndicator(id, content, color) end
---@param id string
function hud.removeIndicator(id) end
---@param name string
---@param renderCallback fun(x: number, y: number, w: number, h: number)
---@param defaultX number
---@param defaultY number
---@param width number
---@param height number
function hud.registerElement(name, renderCallback, defaultX, defaultY, width, height) end
---@param name string
function hud.unregisterElement(name) end
---@return boolean
function hud.isHudEnabled() end
---@param state boolean
function hud.setHudEnabled(state) end
function hud.getWatermark() end
function hud.getArrayList() end

--- =========================================================================
--- IPC & STORAGE
--- =========================================================================

ipc = {}
---@param channel string
---@param dataTable table
function ipc.broadcast(channel, dataTable) end
---@param channel string
---@param callback fun(data: table)
function ipc.on(channel, callback) end

storage = {}
---@param key string
---@param value any
function storage.set(key, value) end
---@param key string
---@param defaultVal? any
---@return any
function storage.get(key, defaultVal) end
---@param key string
---@param defaultVal? number
---@return number
function storage.getNumber(key, defaultVal) end
---@param key string
---@param defaultVal? boolean
---@return boolean
function storage.getBoolean(key, defaultVal) end
function storage.save() end

--- =========================================================================
--- ASYNC HTTP
--- =========================================================================

http = {}
---@param url string
---@param headersTable? table<string, string>
---@param callback fun(statusCode: number, responseBody: string)
function http.get(url, headersTable, callback) end
---@param url string
---@param bodyString string
---@param headersTable? table<string, string>
---@param callback fun(statusCode: number, responseBody: string)
function http.post(url, bodyString, headersTable, callback) end

--- =========================================================================
--- ZOMBIES MODE RADAR
--- =========================================================================

zombies = {}
---@return boolean
function zombies.isInZombies() end
---@return string
function zombies.getMapName() end
---@return number
function zombies.getWave() end
---@return number
function zombies.getRound() end
---@return number
function zombies.getZombiesLeft() end
---@return string
function zombies.getLuckyChestRoom() end
---@return { name: string, x: number, y: number, z: number }[]
function zombies.getPowerUps() end

--- =========================================================================
--- WRAPPER OBJECT CLASSES
--- =========================================================================

---@class EntityWrapper
---@field getName fun(self: EntityWrapper): string
---@field getId fun(self: EntityWrapper): number
---@field getUUID fun(self: EntityWrapper): string
---@field getX fun(self: EntityWrapper): number
---@field getY fun(self: EntityWrapper): number
---@field getZ fun(self: EntityWrapper): number
---@field getPrevX fun(self: EntityWrapper): number
---@field getPrevY fun(self: EntityWrapper): number
---@field getPrevZ fun(self: EntityWrapper): number
---@field getMotionX fun(self: EntityWrapper): number
---@field getMotionY fun(self: EntityWrapper): number
---@field getMotionZ fun(self: EntityWrapper): number
---@field getYaw fun(self: EntityWrapper): number
---@field getPitch fun(self: EntityWrapper): number
---@field getHealth fun(self: EntityWrapper): number
---@field getMaxHealth fun(self: EntityWrapper): number
---@field isDead fun(self: EntityWrapper): boolean
---@field isOnGround fun(self: EntityWrapper): boolean
---@field isInvisible fun(self: EntityWrapper): boolean
---@field isBurning fun(self: EntityWrapper): boolean
---@field getDistanceTo fun(self: EntityWrapper, target: any): number
---@field getDistanceToPlayer fun(self: EntityWrapper): number
---@field isPlayer fun(self: EntityWrapper): boolean
---@field isMob fun(self: EntityWrapper): boolean
---@field isAnimal fun(self: EntityWrapper): boolean
---@field isItem fun(self: EntityWrapper): boolean
---@field getHeldItem fun(self: EntityWrapper): ItemStackWrapper|nil
---@field getArmorInSlot fun(self: EntityWrapper, slot: number): ItemStackWrapper|nil

---@class BlockWrapper
---@field getName fun(self: BlockWrapper): string
---@field getUnlocalizedName fun(self: BlockWrapper): string
---@field getId fun(self: BlockWrapper): number
---@field isAir fun(self: BlockWrapper): boolean
---@field isSolid fun(self: BlockWrapper): boolean
---@field isLiquid fun(self: BlockWrapper): boolean
---@field getX fun(self: BlockWrapper): number
---@field getY fun(self: BlockWrapper): number
---@field getZ fun(self: BlockWrapper): number

---@class ItemStackWrapper
---@field getName fun(self: ItemStackWrapper): string
---@field getDisplayName fun(self: ItemStackWrapper): string
---@field getId fun(self: ItemStackWrapper): number
---@field getStackSize fun(self: ItemStackWrapper): number
---@field getMaxStackSize fun(self: ItemStackWrapper): number
---@field getDamage fun(self: ItemStackWrapper): number
---@field getMaxDamage fun(self: ItemStackWrapper): number
---@field isBlock fun(self: ItemStackWrapper): boolean
---@field isSword fun(self: ItemStackWrapper): boolean
---@field isArmor fun(self: ItemStackWrapper): boolean
---@field isFood fun(self: ItemStackWrapper): boolean
---@field isTool fun(self: ItemStackWrapper): boolean
---@field isAir fun(self: ItemStackWrapper): boolean
---@field getEnchantmentLevel fun(self: ItemStackWrapper, id: number): number

---@class LuaPacketWrapper
---@field getName fun(self: LuaPacketWrapper): string
---@field isCancelable fun(self: LuaPacketWrapper): boolean
---@field cancel fun(self: LuaPacketWrapper)
---@field getX fun(self: LuaPacketWrapper): number
---@field getY fun(self: LuaPacketWrapper): number
---@field getZ fun(self: LuaPacketWrapper): number
---@field getYaw fun(self: LuaPacketWrapper): number
---@field getPitch fun(self: LuaPacketWrapper): number
---@field setX fun(self: LuaPacketWrapper, x: number)
---@field setY fun(self: LuaPacketWrapper, y: number)
---@field setZ fun(self: LuaPacketWrapper, z: number)
---@field setYaw fun(self: LuaPacketWrapper, yaw: number)
---@field setPitch fun(self: LuaPacketWrapper, pitch: number)
---@field getEntityId fun(self: LuaPacketWrapper): number
---@field getMotionX fun(self: LuaPacketWrapper): number
---@field getMotionY fun(self: LuaPacketWrapper): number
---@field getMotionZ fun(self: LuaPacketWrapper): number
---@field setMotionX fun(self: LuaPacketWrapper, mx: number)
---@field setMotionY fun(self: LuaPacketWrapper, my: number)
---@field setMotionZ fun(self: LuaPacketWrapper, mz: number)
---@field isOnGround fun(self: LuaPacketWrapper): boolean
---@field setOnGround fun(self: LuaPacketWrapper, g: boolean)
---@field getSlot fun(self: LuaPacketWrapper): number
---@field setSlot fun(self: LuaPacketWrapper, s: number)
---@field getMessage fun(self: LuaPacketWrapper): string
---@field setMessage fun(self: LuaPacketWrapper, m: string)

---@class RayTraceResultWrapper
---@field isMiss fun(self: RayTraceResultWrapper): boolean
---@field isBlock fun(self: RayTraceResultWrapper): boolean
---@field isEntity fun(self: RayTraceResultWrapper): boolean
---@field getBlock fun(self: RayTraceResultWrapper): BlockWrapper|nil
---@field getEntity fun(self: RayTraceResultWrapper): EntityWrapper|nil
---@field getHitVec fun(self: RayTraceResultWrapper): { x: number, y: number, z: number }
---@field getSideHit fun(self: RayTraceResultWrapper): number

---@class SimulationWrapper
---@field simulate fun(self: SimulationWrapper, ticks: number, input?: table)
---@field getX fun(self: SimulationWrapper): number
---@field getY fun(self: SimulationWrapper): number
---@field getZ fun(self: SimulationWrapper): number
---@field getMotionX fun(self: SimulationWrapper): number
---@field getMotionY fun(self: SimulationWrapper): number
---@field getMotionZ fun(self: SimulationWrapper): number
---@field isOnGround fun(self: SimulationWrapper): boolean
---@field isCollidedHorizontally fun(self: SimulationWrapper): boolean
)lua";
