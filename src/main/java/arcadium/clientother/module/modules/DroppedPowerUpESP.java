package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmain.mixin.IAccessorRenderManager;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.TickEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.util.LanguageUtils;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DroppedPowerUpESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final BooleanProperty throughWalls = new BooleanProperty("Through Walls", true);
    public final FloatProperty scale = new FloatProperty("Scale", 1.0F, 0.5F, 2.0F);

    public enum PowerupType {
        INSTANT_KILL("Instant Kill", "瞬杀"),
        MAX_AMMO("Max Ammo", "弹药全满"),
        DOUBLE_GOLD("Double Gold", "双倍金币"),
        CARPENTER("Carpenter", "全图修窗"),
        BONUS_GOLD("Bonus Gold", "额外金币"),
        SHOPPING_SPREE("Shopping Spree", "大甩卖");

        private final String enName;
        private final String cnName;

        PowerupType(String enName, String cnName) {
            this.enName = enName;
            this.cnName = cnName;
        }

        public String getDisplayName() {
            return I18n.isChinese() ? this.cnName : this.enName;
        }

        public static PowerupType match(String name) {
            if (name == null) return null;
            String clean = EnumChatFormatting.getTextWithoutFormattingCodes(name).trim().toUpperCase();
            if (clean.contains("INSTA") || clean.contains("INSTANT") || clean.contains("瞬杀") || clean.contains("秒杀")) {
                return INSTANT_KILL;
            } else if (clean.contains("MAX AMMO") || clean.contains("MAKS AMMO") || clean.contains("全满") || clean.contains("最大弹药") || clean.contains("满弹药")) {
                return MAX_AMMO;
            } else if (clean.contains("DOUBLE GOLD") || clean.contains("DOUBO") || clean.contains("双倍")) {
                return DOUBLE_GOLD;
            } else if (clean.contains("CARPENTER") || clean.contains("木工") || clean.contains("修窗")) {
                return CARPENTER;
            } else if (clean.contains("BONUS GOLD") || clean.contains("奖励金币") || clean.contains("额外金币")) {
                return BONUS_GOLD;
            } else if (clean.contains("SHOPPING SPREE") || clean.contains("SHOP SPREE") || clean.contains("狂欢购") || clean.contains("半价")) {
                return SHOPPING_SPREE;
            }
            return null;
        }
    }

    private static class DroppedItem {
        final int entityId;
        final PowerupType type;
        final long spawnTime;
        final long totalDurationMs = 60000L; // 60s 掉落寿命

        DroppedItem(int entityId, PowerupType type, long spawnTime) {
            this.entityId = entityId;
            this.type = type;
            this.spawnTime = spawnTime;
        }

        float getRemainingSeconds() {
            long elapsed = System.currentTimeMillis() - spawnTime;
            return Math.max(0.0f, (totalDurationMs - elapsed) / 1000.0f);
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - spawnTime) >= totalDurationMs;
        }
    }

    private final Map<Integer, DroppedItem> activeDrops = new ConcurrentHashMap<>();

    public DroppedPowerUpESP() {
        super("DroppedPowerUpESP", true);
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.theWorld == null) {
            activeDrops.clear();
            return;
        }

        // 扫描世界中盔甲架实体
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityArmorStand) {
                EntityArmorStand stand = (EntityArmorStand) entity;
                if (stand.hasCustomName()) {
                    String customName = stand.getCustomNameTag();
                    PowerupType type = PowerupType.match(customName);
                    if (type != null && !activeDrops.containsKey(stand.getEntityId())) {
                        activeDrops.put(stand.getEntityId(), new DroppedItem(stand.getEntityId(), type, System.currentTimeMillis()));
                    }
                }
            }
        }

        // 清理已销毁或已过期的掉落物
        activeDrops.entrySet().removeIf(entry -> {
            Entity ent = mc.theWorld.getEntityByID(entry.getKey());
            return ent == null || ent.isDead || entry.getValue().isExpired();
        });
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled()) return;

        // 监听拾取激活聊天消息，捡起后立刻移除对应的掉落小窗口
        if (event.getPacket() instanceof S02PacketChat) {
            S02PacketChat chat = (S02PacketChat) event.getPacket();
            String msg = chat.getChatComponent().getUnformattedText();
            if (msg.contains("activated") || msg.contains("激活了") || msg.contains("获得了")) {
                PowerupType type = PowerupType.match(msg);
                if (type != null) {
                    activeDrops.entrySet().removeIf(e -> e.getValue().type == type);
                }
            }
        }
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null || activeDrops.isEmpty()) return;

        IAccessorRenderManager rm = (IAccessorRenderManager) mc.getRenderManager();
        if (rm == null) return;

        UFontRenderer font = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
        if (font == null) return;

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        for (Map.Entry<Integer, DroppedItem> entry : activeDrops.entrySet()) {
            Entity ent = mc.theWorld.getEntityByID(entry.getKey());
            if (ent == null || ent.isDead) continue;

            DroppedItem drop = entry.getValue();
            float remSec = drop.getRemainingSeconds();
            if (remSec <= 0) continue;

            double x = RenderUtil.lerpDouble(ent.posX, ent.lastTickPosX, event.getPartialTicks()) - rm.getRenderPosX();
            double y = RenderUtil.lerpDouble(ent.posY, ent.lastTickPosY, event.getPartialTicks()) - rm.getRenderPosY() + 1.25;
            double z = RenderUtil.lerpDouble(ent.posZ, ent.lastTickPosZ, event.getPartialTicks()) - rm.getRenderPosZ();

            double distance = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().getDistanceToEntity(ent) : 0.0;
            if (distance > 128.0) continue;

            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);

            // 强制对齐相机视角 (Billboard)
            float viewY = (FreeLook.active ? FreeLook.cameraYaw : mc.getRenderManager().playerViewY);
            float viewX = (FreeLook.active ? FreeLook.cameraPitch : mc.getRenderManager().playerViewX);
            GlStateManager.rotate(-viewY, 0.0F, 1.0F, 0.0F);
            float view = (mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F);
            GlStateManager.rotate(viewX, view, 0.0F, 0.0F);

            // 距离自适应缩放 (兼顾远近可读性)
            double scaleFactor = Math.pow(Math.min(Math.max(distance, 4.0), 96.0), 0.75) * 0.0055 * (double) this.scale.getValue();
            GlStateManager.scale(-scaleFactor, -scaleFactor, 1.0);

            // GL 渲染状态隔离
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            GlStateManager.enableTexture2D();

            if (this.throughWalls.getValue()) {
                GlStateManager.disableDepth();
                GlStateManager.depthMask(false);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            // 文字内容拼装 (名称 + 实时倒计时)
            String nameText = drop.type.getDisplayName();
            String timeText = String.format("%.1fs", remSec);
            String fullText = nameText + "  " + timeText;

            int textW = font.getStringWidth(fullText);
            int padX = 7;
            int padY = 4;
            float cardW = textW + padX * 2;
            float cardH = font.getHeight() + padY * 2;
            float halfW = cardW / 2.0f;
            float halfH = cardH / 2.0f;

            // 1. ClickGUI 风格暗黑半透明底色卡片
            RenderUtil.drawRect(-halfW, -halfH, halfW, halfH, new Color(20, 20, 20, 220).getRGB());

            // 2. 顶部高亮线条 (严格联动 ClickGUI 主题颜色模式)
            RenderUtil.drawRect(-halfW, -halfH, halfW, -halfH + 2.0f, themeColor);

            // 3. 微弱外发光边框
            RenderUtil.drawOutlineRect(-halfW, -halfH, halfW, halfH, 1.0F, 0, new Color(255, 255, 255, 35).getRGB());

            // 4. 绘制文字 (高精度阴影渲染)
            font.drawString(fullText, -halfW + padX, -halfH + padY + 1.0f, 0xFFFFFFFF, true);

            if (this.throughWalls.getValue()) {
                GlStateManager.depthMask(true);
                GlStateManager.enableDepth();
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }
}
