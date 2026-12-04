package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.module.modules.Rage;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseIcons;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import zomrat.clientother.util.text.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RageCategoryComponent extends CategoryComponent {

    private int currentTabIndex = 0;
    private int tabScroll = 0;
    private double animTabScroll = 0;
    private double animTabY = 0;
    private double animTabW = 36;
    private double expandProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();
    private double[] tabHoverProgress = new double[14];

    private final String[] tabs = {"global", "pistol", "rifle", "shotgun", "flame", "soaker", "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel"};
    private final ItemStack[] tabIcons = {
            new ItemStack(Items.diamond_sword), // General
            new ItemStack(Items.wooden_hoe),    // Pistol
            new ItemStack(Items.stone_hoe),     // Rifle
            new ItemStack(Items.iron_hoe),      // Shotgun
            new ItemStack(Items.golden_hoe),    // Flame
            new ItemStack(Items.diamond_hoe),   // Soaker
            new ItemStack(Items.wooden_shovel), // Sniper
            new ItemStack(Items.stone_shovel),  // Rocket
            new ItemStack(Items.iron_shovel),   // Dart
            new ItemStack(Items.golden_shovel), // Rainbow
            new ItemStack(Items.golden_pickaxe),// GoldDigger
            new ItemStack(Items.diamond_pickaxe),// Zapper
            new ItemStack(Items.shears),        // Elder
            new ItemStack(Items.flint_and_steel)// DBarrel
    };

    private static final String[] tabGlyphs = {
            NeverloseIcons.CROSSHAIRS, NeverloseIcons.MOUSE, NeverloseIcons.GAMEPAD,
            NeverloseIcons.POWER, NeverloseIcons.BOLT, NeverloseIcons.DOT_CIRCLE,
            NeverloseIcons.EYE, NeverloseIcons.ANGLE_RIGHT, NeverloseIcons.CIRCLE,
            NeverloseIcons.PALETTE, NeverloseIcons.COG, NeverloseIcons.TERMINAL,
            NeverloseIcons.CHECK, NeverloseIcons.CIRCLE
    };

    private ModuleComponent settingsComponent;
    private Module rbMod;

    public RageCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();

        rbMod = Zomrat.moduleManager.getModule(Rage.class);
        if (rbMod != null) {
            settingsComponent = new ModuleComponent(rbMod, this, 0);
            settingsComponent.hideHeader = true;
            rebuildSettings();
            this.modulesInCategory.add(settingsComponent);
        }
    }

    @Override
    public int getX() {
        return super.x + (int) animTabW;
    }

    @Override
    public int getWidth() {
        return super.width - (int) animTabW;
    }

    private void rebuildSettings() {
        if (settingsComponent == null) return;
        settingsComponent.settings.clear();

        String prefix = tabs[currentTabIndex];

        if (Zomrat.propertyManager.properties.containsKey(rbMod.getClass())) {
            for (Property<?> baseProperty : Zomrat.propertyManager.properties.get(rbMod.getClass())) {
                String pName = baseProperty.getName();

                boolean isWeaponSpecific = pName.endsWith("Range") || pName.endsWith("Smooth") || pName.endsWith("Delay")
                        || pName.endsWith("Hitbox") || pName.endsWith("Prediction") || pName.endsWith("SwapRange");

                if (isWeaponSpecific) {
                    if (pName.equals("FireDelay(ms)") || pName.equals("PredictDelay(ms)")
                            || pName.equals("SwapDelay(ms)") || pName.equals("Prediction")) {
                        isWeaponSpecific = false;
                    }
                }

                boolean shouldAdd = false;
                if (currentTabIndex == 0) {
                    if (!isWeaponSpecific || pName.startsWith("global")) {
                        shouldAdd = true;
                    }
                } else {
                    if (isWeaponSpecific && pName.toLowerCase().startsWith(prefix.toLowerCase())) {
                        shouldAdd = true;
                    }
                }

                if (shouldAdd) {
                    if (baseProperty instanceof BooleanProperty) {
                        settingsComponent.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, settingsComponent, 0));
                    } else if (baseProperty instanceof FloatProperty) {
                        settingsComponent.settings.add(new SliderComponent(new zomrat.clientvisual.ui.clickgui.dataset.impl.FloatSlider((FloatProperty) baseProperty), settingsComponent, 0));
                    } else if (baseProperty instanceof ModeProperty) {
                        settingsComponent.settings.add(new ModeComponent((ModeProperty) baseProperty, settingsComponent, 0));
                    } else if (baseProperty instanceof TextProperty) {
                        settingsComponent.settings.add(new TextComponent((TextProperty) baseProperty, settingsComponent, 0));
                    }
                }
            }
        }

        if (currentTabIndex == 0) {
            settingsComponent.settings.add(new BindComponent(settingsComponent, 0));
        }
    }

    @Override
    public void render(int mouseX, int mouseY) {
        int maxScroll = Math.max(0, totalHeight - height + 20);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;
        animScroll += (scroll - animScroll) * 0.2;

        float scale = renderScale();
        boolean neverlose = isNeverlose();

        UFontRenderer font = neverlose ? NeverloseTheme.smallFont() : Zomrat.fontManager.getFont(36);

        boolean hoveredLeftPanel = mouseX >= x && mouseX <= x + Math.max(36, animTabW) && mouseY >= y && mouseY <= y + height;

        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastFrameTime;
        lastFrameTime = currentTime;
        if (deltaTime > 100) deltaTime = 100;
        if (deltaTime < 0) deltaTime = 0;

        double progressDelta = deltaTime / 300.0;

        if (hoveredLeftPanel) {
            expandProgress += progressDelta;
        } else {
            expandProgress -= progressDelta;
        }
        expandProgress = Math.max(0.0, Math.min(1.0, expandProgress));

        // Ease In Out Quint on the rail width
        double easedProgress = expandProgress < 0.5
                ? 16 * Math.pow(expandProgress, 5)
                : 1 - Math.pow(-2 * expandProgress + 2, 5) / 2;

        animTabW = 36 + (180 - 36) * easedProgress;
        int tabW = (int) animTabW;
        int textAlpha = (int) (255 * easedProgress);

        int tabH = neverlose ? NeverloseTheme.TAB_H : font.getHeight() * 2;
        int totalTabsH = tabH * tabs.length + 15;

        int maxTabScroll = Math.max(0, totalTabsH - height);
        if (tabScroll > maxTabScroll) tabScroll = maxTabScroll;
        if (tabScroll < 0) tabScroll = 0;
        animTabScroll += (tabScroll - animTabScroll) * 0.2;

        int accent = NeverloseTheme.accent();

        // --- LEFT RAIL ---
        if (neverlose) {
            NeverloseRender.smoothRect(x, y, x + tabW, y + height, NeverloseTheme.RADIUS_SHEET,
                    NeverloseTheme.withAlpha(NeverloseTheme.PANEL, 0xB4));
            NeverloseRender.outline(x, y, x + tabW, y + height, NeverloseTheme.RADIUS_SHEET,
                    NeverloseTheme.withAlpha(NeverloseTheme.SHEET_BORDER, 0x44));
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + tabW, y + height, new Color(30, 30, 30, 255).getRGB());
        }

        NeverloseRender.scissorStart(x, y, tabW, height, scale);

        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float) -animTabScroll, 0);

        double targetTabY = y + currentTabIndex * tabH;
        if (animTabY == 0) animTabY = targetTabY;
        animTabY += (targetTabY - animTabY) * 0.2;

        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        if (neverlose) {
            // sliding selection plate
            NeverloseRender.smoothRect(x + 4, (float) animTabY + 2, x + tabW - 4, (float) animTabY + tabH - 2,
                    NeverloseTheme.RADIUS_FIELD, NeverloseTheme.CARD);
            NeverloseRender.smoothRect(x + 4, (float) animTabY + 8, x + 6.5F, (float) animTabY + tabH - 8,
                    1.25F, accent);
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, (int) animTabY, x + tabW, (int) animTabY + tabH, new Color(65, 65, 65, 255).getRGB());
            net.minecraft.client.gui.Gui.drawRect(x, (int) animTabY, x + 2, (int) animTabY + tabH, clientColor);
        }

        for (int i = 0; i < tabs.length; i++) {
            String tab = tabs[i];
            String displayTab = I18n.get(tab);
            ItemStack icon = tabIcons[i];

            int btnY = y + i * tabH;

            int adjustedMouseY = mouseY + (int) animTabScroll;
            boolean hovered = mouseX >= x && mouseX <= x + tabW && mouseY >= y && mouseY <= y + height
                    && adjustedMouseY >= btnY && adjustedMouseY < btnY + tabH;

            if (hovered) {
                tabHoverProgress[i] += progressDelta;
            } else {
                tabHoverProgress[i] -= progressDelta;
            }
            tabHoverProgress[i] = Math.max(0.0, Math.min(1.0, tabHoverProgress[i]));

            if (i != currentTabIndex && tabHoverProgress[i] > 0 && !neverlose) {
                int r = (int) (30 + (56 - 30) * tabHoverProgress[i]);
                net.minecraft.client.gui.Gui.drawRect(x, btnY, x + tabW, btnY + tabH, new Color(r, r, r, 255).getRGB());
            } else if (neverlose && i != currentTabIndex && tabHoverProgress[i] > 0.01) {
                NeverloseRender.smoothRect(x + 4, btnY + 2, x + tabW - 4, btnY + tabH - 2,
                        NeverloseTheme.RADIUS_FIELD,
                        NeverloseTheme.alpha(NeverloseTheme.HOVER, (float) tabHoverProgress[i] * 0.85F));
            }

            int iconY = btnY + (tabH - 16) / 2;

            if (neverlose) {
                int iconColor = i == currentTabIndex ? NeverloseTheme.accent()
                        : NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.ITEM_TEXT,
                        (float) tabHoverProgress[i]);
                NeverloseRender.iconCentered(tabGlyphs[i], x + 4.0F, btnY, tabH, iconColor, 14);
            } else {
                GL11.glPushMatrix();
                RenderHelper.enableGUIStandardItemLighting();
                Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(icon, x + 10, iconY);
                RenderHelper.disableStandardItemLighting();
                GL11.glPopMatrix();
            }

            if (textAlpha > 5) {
                int shift = (ClientTheme.getInstance().fontMode.getValue() == 0) ? 0 : 2;
                int baseColor;
                if (neverlose) {
                    baseColor = i == currentTabIndex ? NeverloseTheme.accent()
                            : NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT,
                            (float) tabHoverProgress[i]);
                } else {
                    baseColor = i == currentTabIndex ? 0xFFFFFF : new Color(170, 170, 170).getRGB();
                }
                int finalColor = (baseColor & 0x00FFFFFF) | (textAlpha << 24);
                font.drawString(displayTab, x + 32, btnY + (tabH - font.getHeight()) / 2 - shift, finalColor);
            }
        }

        GL11.glPopMatrix();
        NeverloseRender.scissorEnd();

        // --- RIGHT PANEL (MODULE SETTINGS) ---
        int rightX = getX();
        int rightW = getWidth();

        NeverloseRender.scissorStart(rightX, y, rightW, height, scale);

        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float) -animScroll, 0);

        AtomicInteger offset = new AtomicInteger(0);
        for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
            c.draw(offset);
        }

        GL11.glPopMatrix();
        NeverloseRender.scissorEnd();
    }

    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        int tabW = (int) animTabW;

        if (mouseX >= x && mouseX <= x + tabW && mouseY >= y && mouseY <= y + height) {
            UFontRenderer font = Zomrat.fontManager.getFont(36);
            int tabH = isNeverlose() ? NeverloseTheme.TAB_H : font.getHeight() * 2;

            int adjustedMouseY = mouseY + (int) animTabScroll;
            if (adjustedMouseY >= y) {
                int clickedTab = (adjustedMouseY - y) / tabH;

                if (clickedTab >= 0 && clickedTab < tabs.length && clickedTab != currentTabIndex) {
                    currentTabIndex = clickedTab;
                    rebuildSettings();

                    int tabTop = clickedTab * tabH;
                    int tabBottom = tabTop + tabH;
                    if (tabTop < tabScroll) {
                        tabScroll = tabTop;
                    } else if (tabBottom > tabScroll + height) {
                        tabScroll = tabBottom - height;
                    }
                }
            }
            return;
        }

        if (mouseX > x + tabW) {
            for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
                c.mouseDown(mouseX, (int) (mouseY + animScroll), button);
            }
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        int tabW = (int) animTabW;
        if (mouseX > x + tabW) {
            for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
                c.mouseReleased(mouseX, (int) (mouseY + animScroll), state);
            }
        }
    }

    @Override
    public void onScroll(int mouseX, int mouseY, int scrollDir) {
        int tabW = (int) animTabW;
        if (mouseX >= x && mouseX <= x + tabW) {
            tabScroll -= scrollDir * 30;
        } else {
            scroll -= scrollDir * 30;
        }
    }

    @Override
    public void update(int mouseX, int mouseY) {
        int currentY = 0;
        for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int) (mouseY + animScroll));
            currentY += c.getHeight() + rowGap();
        }
        totalHeight = currentY + 15;
    }
}
