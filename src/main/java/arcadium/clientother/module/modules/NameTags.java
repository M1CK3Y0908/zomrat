package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.enums.ChatColors;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmain.mixin.IAccessorRenderManager;
import arcadium.clientother.module.Module;
import arcadium.clientvisual.render.ColorUtil;
import arcadium.clientvisual.render.RenderUtil;
import arcadium.clientother.util.TeamUtil;
import arcadium.clientother.property.properties.*;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.ModeProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class NameTags extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final DecimalFormat healthFormatter = new DecimalFormat("0.0", new DecimalFormatSymbols(Locale.US));

    public final FloatProperty scale = new FloatProperty("scale", 1.0F, 0.5F, 2.0F);
    public final BooleanProperty autoScale = new BooleanProperty("auto-scale", true);
    public final PercentProperty backgroundOpacity = new PercentProperty("background", 25);
    public final BooleanProperty shadow = new BooleanProperty("shadow", true);
    public final ModeProperty distanceMode = new ModeProperty("distance", 0, new String[]{"NONE", "DEFAULT", "VAPE"});
    public final ModeProperty healthMode = new ModeProperty("health", 2, new String[]{"NONE", "HP", "HEARTS", "TAB"});
    public final BooleanProperty armor = new BooleanProperty("armor", true);
    public final BooleanProperty effects = new BooleanProperty("effects", true);
    public final BooleanProperty players = new BooleanProperty("players", true);
    public final BooleanProperty friends = new BooleanProperty("friends", true);
    public final BooleanProperty enemies = new BooleanProperty("enemies", true);
    public final BooleanProperty bossees = new BooleanProperty("bosses", false);
    public final BooleanProperty mobs = new BooleanProperty("mobs", false);
    public final BooleanProperty creepers = new BooleanProperty("creepers", false);
    public final BooleanProperty endermans = new BooleanProperty("endermen", false);
    public final BooleanProperty blazes = new BooleanProperty("blazes", false);
    public final BooleanProperty animals = new BooleanProperty("animals", false);
    public final BooleanProperty self = new BooleanProperty("self", true);
    public final BooleanProperty bots = new BooleanProperty("bots", false);

    public NameTags() {
        super("NameTags", false);
    }

    public boolean shouldRenderTags(EntityLivingBase entityLivingBase) {
        if (entityLivingBase == null || entityLivingBase.deathTime > 0) {
            return false;
        } else if (mc.getRenderViewEntity() != null && mc.getRenderViewEntity().getDistanceToEntity(entityLivingBase) > 512.0F) {
            return false;
        } else if (entityLivingBase instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityLivingBase;
            // 排除 FreeCam 的虚拟相机替身
            if (FreeCam.cameraEntity != null && player == FreeCam.cameraEntity) {
                return false;
            }

            if (player == mc.thePlayer) {
                FreeCam freeCam = (FreeCam) Arcadium.moduleManager.modules.get(FreeCam.class);
                boolean inFreeCam = (freeCam != null && freeCam.isEnabled());
                boolean inFreeLook = (FreeLook.active);
                boolean inThirdPerson = (mc.gameSettings != null && mc.gameSettings.thirdPersonView != 0);

                if (inFreeCam || inFreeLook || inThirdPerson) {
                    return this.self.getValue();
                }
                return false;
            } else {
                if (TeamUtil.isBot(player)) {
                    return this.bots.getValue();
                } else if (TeamUtil.isFriend(player)) {
                    return this.friends.getValue();
                } else {
                    return TeamUtil.isTarget(player) ? this.enemies.getValue() : this.players.getValue();
                }
            }
        } else if (entityLivingBase instanceof EntityDragon || entityLivingBase instanceof EntityWither) {
            return !entityLivingBase.isInvisible() && (this.bossees.getValue() || this.mobs.getValue());
        } else if (entityLivingBase instanceof EntityCreeper) {
            return this.creepers.getValue() || this.mobs.getValue();
        } else if (entityLivingBase instanceof EntityEnderman) {
            return this.endermans.getValue() || this.mobs.getValue();
        } else if (entityLivingBase instanceof EntityBlaze) {
            return this.blazes.getValue() || this.mobs.getValue();
        } else if (isMobEntity(entityLivingBase)) {
            return this.mobs.getValue() || arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().inZombiesGame;
        } else {
            return (entityLivingBase instanceof EntityAnimal
                    || entityLivingBase instanceof EntityBat
                    || entityLivingBase instanceof EntitySquid
                    || entityLivingBase instanceof EntityVillager) && this.animals.getValue();
        }
    }

    private boolean isMobEntity(EntityLivingBase entity) {
        return entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityIronGolem ||
               entity instanceof EntityWolf || entity instanceof EntityGhast || entity instanceof EntityGiantZombie ||
               entity instanceof EntitySilverfish || entity instanceof EntityEndermite;
    }

    @EventTarget
    public void onRender(Render3DEvent event) {
        if (!this.isEnabled()) return;

        List<Entity> entityList = TeamUtil.getLoadedEntitiesSorted();
        for (Entity entity : entityList) {
            if (!(entity instanceof EntityLivingBase)) continue;
            EntityLivingBase living = (EntityLivingBase) entity;

            if (!this.shouldRenderTags(living)) continue;
            if (!entity.ignoreFrustumCheck && !RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 10.0)) continue;

            String teamName = TeamUtil.stripName(entity);
            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                String rawName = net.minecraft.util.StringUtils.stripControlCodes(entity.getName());
                String syncUsername = null;
                String syncRole = null;

                if (entity == mc.thePlayer && arcadium.clientmisc.backend.WebClient.isLoggedIn) {
                    syncUsername = arcadium.clientmisc.backend.WebClient.currentUsername;
                    syncRole = arcadium.clientmisc.backend.WebClient.currentRole;
                } else if (arcadium.clientmisc.backend.WsClient.getInstance() != null && arcadium.clientmisc.backend.WsClient.getInstance().syncedPlayers.containsKey(rawName)) {
                    arcadium.clientmisc.backend.WsClient.ClientSyncData data = arcadium.clientmisc.backend.WsClient.getInstance().syncedPlayers.get(rawName);
                    syncUsername = data.username;
                    syncRole = data.role;
                }

                // 1. 先对 Minecraft 游戏 IGN 名字进行假名替换
                teamName = NameHider.formatPlayerName(player, teamName);

                // 2. 拼装云端同步身份标识（保持真实云端用户名，不被 NameHider 替换覆盖）
                if (syncUsername != null && !syncUsername.isEmpty()) {
                    String role = syncRole != null ? syncRole : "User";
                    String prefix;
                    if ("Dev".equalsIgnoreCase(role) || "Developer".equalsIgnoreCase(role)) {
                        prefix = "&c[Dev] ";
                    } else if ("Admin".equalsIgnoreCase(role)) {
                        prefix = "&9[Admin] ";
                    } else {
                        prefix = "&a[User] ";
                    }
                    teamName = prefix + "&7[" + syncUsername + "]&r " + teamName;
                }
            }

            if (StringUtils.isBlank(EnumChatFormatting.getTextWithoutFormattingCodes(teamName))) continue;

            double x = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, event.getPartialTicks())
                    - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
            double y = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, event.getPartialTicks())
                    - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY()
                    + (double) entity.getEyeHeight();
            double z = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, event.getPartialTicks())
                    - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();
            double distance = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().getDistanceToEntity(entity) : 0.0;

            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + (entity.isSneaking() ? 0.225 : 0.4), z);

            // 完美对齐 FreeLook 与 FreeCam 真实相机朝向
            float viewY = (FreeLook.active ? FreeLook.cameraYaw : mc.getRenderManager().playerViewY);
            float viewX = (FreeLook.active ? FreeLook.cameraPitch : mc.getRenderManager().playerViewX);
            GlStateManager.rotate(viewY * -1.0F, 0.0F, 1.0F, 0.0F);
            float view = mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F;
            GlStateManager.rotate(viewX, view, 0.0F, 0.0F);

            double scale = Math.pow(Math.min(Math.max(this.autoScale.getValue() ? distance : 0.0, 6.0), 128.0), 0.75) * 0.0075;
            GlStateManager.scale(-scale * (double) this.scale.getValue(), -scale * (double) this.scale.getValue(), 1.0);

            // 彻底隔离并初始化纯净 OpenGL 渲染状态，防止变灰与遮罩污染
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            GlStateManager.enableTexture2D();
            GlStateManager.depthMask(false);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            String distanceText = "";
            switch (this.distanceMode.getValue()) {
                case 1:
                    distanceText = String.format("&7%dm&r ", (int) distance);
                    break;
                case 2:
                    distanceText = String.format("&a[&f%d&a]&r ", (int) distance);
                    break;
            }

            float health = living.getHealth();
            float absorption = living.getAbsorptionAmount();
            float max = living.getMaxHealth();
            float percent = Math.min(Math.max((health + absorption) / max, 0.0F), 1.0F);

            String healColor = "&a";
            if (percent < 0.25f) healColor = "&c";
            else if (percent < 0.5f) healColor = "&6";
            else if (percent < 0.75f) healColor = "&e";

            String healText = "";
            switch (this.healthMode.getValue()) {
                case 1:
                    healText = String.format(" %s%d%s", healColor, (int) health, absorption > 0.0F ? String.format(" &6%d&r", (int) absorption) : "&r");
                    break;
                case 2:
                    healText = String.format(
                            " %s%s%s",
                            healColor,
                            healthFormatter.format((double) health / 2.0),
                            absorption > 0.0F ? String.format(" &6%s&r", healthFormatter.format((double) absorption / 2.0)) : "&r"
                    );
                    break;
                case 3:
                    if (entity instanceof EntityPlayer) {
                        Scoreboard scoreboard = mc.theWorld.getScoreboard();
                        if (scoreboard != null) {
                            ScoreObjective objective = scoreboard.getObjectiveInDisplaySlot(2);
                            if (objective != null) {
                                Score score = scoreboard.getValueFromObjective(entity.getName(), objective);
                                if (score != null) {
                                    healText = String.format(" &e%d&r", score.getScorePoints());
                                }
                            }
                        }
                    }
                    break;
            }

            String zombiesBadge = "";
            if (entity instanceof EntityPlayer && arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().inZombiesGame) {
                arcadium.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats zStats =
                        arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(entity.getName());
                if (zStats != null) {
                    zombiesBadge = " &e[🏆" + zStats.wins + "]";
                } else {
                    arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(entity.getName(), null);
                }
            }

            String color = ChatColors.formatColor(distanceText + teamName + zombiesBadge + healText);
            int width = arcadium.Arcadium.fontManager.getFont(18).getStringWidth(color);

            // 绘制半透明底色背景
            if (this.backgroundOpacity.getValue() > 0) {
                Color bgColor = !entity.isSneaking() && !entity.isInvisible()
                        ? new Color(0.0F, 0.0F, 0.0F, (float) this.backgroundOpacity.getValue() / 100.0F)
                        : new Color(0.33F, 0.0F, 0.33F, (float) this.backgroundOpacity.getValue() / 100.0F);
                RenderUtil.enableRenderState();
                RenderUtil.drawRect(
                        (float) (-width) / 2.0F - 2.0F,
                        (float) (-arcadium.Arcadium.fontManager.getFont(18).getHeight()) - 2.0F,
                        (float) width / 2.0F + 2.0F,
                        this.shadow.getValue() ? 1.0F : 0.0F,
                        bgColor.getRGB()
                );
                RenderUtil.disableRenderState();
            }

            // 绘制文字内容（确保使用纯白基色叠加格式化颜色，绝不变灰）
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            arcadium.Arcadium.fontManager.getFont(18).drawString(
                    color,
                    (float) (-width) / 2.0F,
                    (float) (-arcadium.Arcadium.fontManager.getFont(18).getHeight()),
                    0xFFFFFFFF,
                    this.shadow.getValue()
            );
            GlStateManager.enableDepth();

            // 绘制装备（玩家与穿戴装备的怪物统一渲染）
            int height = arcadium.Arcadium.fontManager.getFont(18).getHeight() + 2;
            if (this.armor.getValue()) {
                ArrayList<ItemStack> renderingItems = new ArrayList<>();
                for (int i = 4; i >= 0; i--) {
                    ItemStack itemStack = null;
                    if (i == 0) {
                        itemStack = living.getHeldItem();
                    } else {
                        itemStack = living.getCurrentArmor(i - 1);
                    }
                    if (itemStack != null) {
                        renderingItems.add(itemStack);
                    }
                }
                if (!renderingItems.isEmpty()) {
                    int offset = renderingItems.size() * -8;
                    for (int i = 0; i < renderingItems.size(); i++) {
                        RenderUtil.renderItemInGUI(renderingItems.get(i), offset + i * 16, -height - 16);
                    }
                    height += 16;
                    // 物品渲染后重置 GL 状态
                    RenderHelper.disableStandardItemLighting();
                    GlStateManager.disableLighting();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.enableTexture2D();
                    GlStateManager.enableBlend();
                }
            }

            if (entity instanceof EntityPlayer) {
                if (this.effects.getValue()) {
                    List<PotionEffect> effects = ((EntityPlayer) entity)
                            .getActivePotionEffects()
                            .stream()
                            .filter(potionEffect -> Potion.potionTypes[potionEffect.getPotionID()].hasStatusIcon())
                            .collect(Collectors.toList());
                    if (!effects.isEmpty()) {
                        GlStateManager.pushMatrix();
                        GlStateManager.scale(0.5F, 0.5F, 1.0F);
                        int offset = effects.size() * -9;
                        for (int i = 0; i < effects.size(); i++) {
                            RenderUtil.renderPotionEffect(effects.get(i), offset + i * 18, -(height * 2) - 18);
                        }
                        GlStateManager.popMatrix();
                        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                        GlStateManager.enableTexture2D();
                        GlStateManager.enableBlend();
                    }
                }
                if (TeamUtil.isFriend((EntityPlayer) entity)) {
                    RenderUtil.enableRenderState();
                    float x1 = (float) (-width) / 2.0F - 2.0F;
                    float yTop = (float) (-arcadium.Arcadium.fontManager.getFont(18).getHeight()) - 2.0F;
                    float x2 = (float) width / 2.0F + 2.0F;
                    float yBottom = this.shadow.getValue() ? 1.0F : 0.0F;
                    int friendColor = Arcadium.friendManager.getColor().getRGB();
                    RenderUtil.drawOutlineRect(x1, yTop, x2, yBottom, 1.5F, 0, friendColor);
                    RenderUtil.disableRenderState();
                } else if (TeamUtil.isTarget((EntityPlayer) entity)) {
                    RenderUtil.enableRenderState();
                    float x1 = (float) (-width) / 2.0F - 2.0F;
                    float yTop = (float) (-arcadium.Arcadium.fontManager.getFont(18).getHeight()) - 2.0F;
                    float x2 = (float) width / 2.0F + 2.0F;
                    float yBottom = this.shadow.getValue() ? 1.0F : 0.0F;
                    int targetColor = Arcadium.targetManager.getColor().getRGB();
                    RenderUtil.drawOutlineRect(x1, yTop, x2, yBottom, 1.5F, 0, targetColor);
                    RenderUtil.disableRenderState();
                }
            }

            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }
}
