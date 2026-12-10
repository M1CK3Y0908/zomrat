package zomrat.clientvisual.ui;

import zomrat.Zomrat;
import zomrat.clientmisc.config.GuiConfig;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.module.modules.HUD;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.IntProperty;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.shaders.RQShader;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class GuiEditHUD extends GuiScreen {
    public static final int SAFETY_MARGIN = HUD.SAFETY_MARGIN;
    private static final float SNAP_THRESHOLD = 6.0f; // 磁吸吸附触发阈值 (像素)

    private final List<DraggableElement> elements = new ArrayList<>();

    // Context Menu State
    private DraggableElement activeMenuElement = null;
    private int menuX = 0, menuY = 0;

    // 全局中心线高亮状态
    private boolean isCenterHighlightX = false;
    private boolean isCenterHighlightY = false;

    public GuiEditHUD() {
    }

    @Override
    public void initGui() {
        super.initGui();
        elements.clear();

        HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
        if (hud == null || mc == null) return;

        ScaledResolution sr = new ScaledResolution(mc);
        hud.clampAllToSafetyZone(sr);

        if (hud.showWatermark.getValue()) {
            elements.add(new DraggableElement("Watermark", hud.watermarkX, hud.watermarkY, () -> hud.getWatermarkWidth(true), () -> hud.getWatermarkHeight(), () -> hud.drawWatermark(true), new ArrayList<>()));
        }

        if (hud.showZombiesInfo.getValue()) {
            elements.add(new DraggableElement("Zombies Info", hud.zombiesInfoX, hud.zombiesInfoY, () -> hud.getZombiesInfoWidth(true), () -> hud.getZombiesInfoHeight(true), () -> hud.drawZombiesInfoIndicator(true), Arrays.asList(hud.ziShowRound, hud.ziShowZombiesLeft, hud.ziShowDifficulty, hud.ziShowArea)));
        }

        if (hud.showSpawnTimes.getValue()) {
            elements.add(new DraggableElement("Spawn Times", hud.spawnTimesX, hud.spawnTimesY, () -> hud.getSpawnTimesWidth(true), () -> hud.getSpawnTimesHeight(true), () -> hud.drawSpawnTimesIndicator(true), new ArrayList<>()));
        }

        if (hud.showAlienSpawnOrder.getValue()) {
            elements.add(new DraggableElement("Alien Spawn Order", hud.alienSpawnOrderX, hud.alienSpawnOrderY, () -> hud.getAlienSpawnOrderWidth(true), () -> hud.getAlienSpawnOrderHeight(true), () -> hud.drawAlienSpawnOrderIndicator(true), new ArrayList<>()));
        }

        if (hud.showSpeedrunTimer.getValue()) {
            elements.add(new DraggableElement("Speedrun Timer", hud.speedrunTimerX, hud.speedrunTimerY, () -> hud.getSpeedrunTimerWidth(true), () -> hud.getSpeedrunTimerHeight(true), () -> hud.drawSpeedrunTimerIndicator(true), new ArrayList<>()));
        }

        if (hud.showPowerUp.getValue()) {
            elements.add(new DraggableElement("Power-Up Indicator", hud.powerUpX, hud.powerUpY, () -> hud.getPowerUpWidth(true), () -> hud.getPowerUpHeight(), () -> hud.drawPowerUpIndicator(true), Arrays.asList(hud.puShowName, hud.puShowTime)));
        }

        if (hud.showTargetHUD.getValue()) {
            elements.add(new DraggableElement("TargetHUD", hud.targetHUDX, hud.targetHUDY, () -> hud.getTargetHUDWidth(true), () -> hud.getTargetHUDHeight(), () -> hud.drawTargetHUD(true), Arrays.asList(hud.thShowName, hud.thShowHPText, hud.thShowHPBar)));
        }

        if (hud.showGold.getValue()) {
            elements.add(new DraggableElement("Gold Indicator", hud.goldX, hud.goldY, () -> hud.getGoldWidth(true), () -> hud.getGoldHeight(), () -> hud.drawGoldIndicator(true), Arrays.asList(hud.goldShowText)));
        }

        if (hud.showDPS.getValue()) {
            elements.add(new DraggableElement("DPS Counter", hud.dpsX, hud.dpsY, () -> hud.getDPSWidth(true), () -> hud.getDPSHeight(), () -> hud.drawDPSIndicator(true), new ArrayList<>()));
        }

        if (hud.showRage.getValue()) {
            elements.add(new DraggableElement("Rage Indicator", hud.rageX, hud.rageY, () -> hud.getRageWidth(), () -> hud.getRageHeight(), () -> hud.drawRageIndicator(true), Arrays.asList(hud.rbShowSwap, hud.rbShowSilentAim)));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // 1. 全屏暗化遮罩
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 115).getRGB());

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;

        // 2. 检查当前是否有组件吸附/靠近中心线
        this.isCenterHighlightX = false;
        this.isCenterHighlightY = false;

        for (DraggableElement el : elements) {
            el.update(mouseX, mouseY, this.width, this.height);
            if (el.isDragging) {
                if (el.isSnappedCenterX) this.isCenterHighlightX = true;
                if (el.isSnappedCenterY) this.isCenterHighlightY = true;
            }
        }

        // 3. 绘制安全区辅助虚线与实线框，以及 X/Y 动态中心参考线
        drawAuxiliaryGrid(r, g, b, themeColor);

        // 4. 渲染各可拖拽指示器
        UFontRenderer fontSmall = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(14) : null;
        for (DraggableElement el : elements) {
            el.renderCallback.run();

            int x = el.xProp.getValue();
            int y = el.yProp.getValue();
            int elWidth = el.widthSupplier.get();
            int elHeight = el.heightSupplier.get();

            boolean hovered = mouseX >= x && mouseX <= x + elWidth && mouseY >= y && mouseY <= y + elHeight;

            // 绘制指示器边界框（拖拽或悬浮时高亮）
            int borderColor = (el.isDragging || hovered) ? themeColor : new Color(255, 255, 255, 120).getRGB();
            net.minecraft.client.gui.Gui.drawRect(x, y, x + elWidth, y + 1, borderColor); // Top
            net.minecraft.client.gui.Gui.drawRect(x, y + elHeight - 1, x + elWidth, y + elHeight, borderColor); // Bottom
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 1, y + elHeight, borderColor); // Left
            net.minecraft.client.gui.Gui.drawRect(x + elWidth - 1, y, x + elWidth, y + elHeight, borderColor); // Right

            // 悬浮或拖拽时渲染微型标签与坐标/吸附提示
            if ((hovered || el.isDragging) && fontSmall != null) {
                String labelText = I18n.get(el.name);
                if (el.isDragging) {
                    labelText += " (" + x + ", " + y + ")";
                    if (el.isSnappedCenterX && el.isSnappedCenterY) {
                        labelText += " [" + I18n.get("XY Center Snapped") + "]";
                    } else if (el.isSnappedCenterX) {
                        labelText += " [" + I18n.get("X Center Snapped") + "]";
                    } else if (el.isSnappedCenterY) {
                        labelText += " [" + I18n.get("Y Center Snapped") + "]";
                    }
                }
                float labelW = fontSmall.getStringWidth(labelText);
                int tagY = (y - 12 < SAFETY_MARGIN) ? (y + elHeight + 2) : (y - 12);
                int tagX = Math.max(SAFETY_MARGIN, Math.min(x, this.width - (int) labelW - SAFETY_MARGIN - 6));
                net.minecraft.client.gui.Gui.drawRect(tagX, tagY, tagX + (int) labelW + 6, tagY + 11, new Color(20, 20, 20, 230).getRGB());
                net.minecraft.client.gui.Gui.drawRect(tagX, tagY, tagX + (int) labelW + 6, tagY + 1, themeColor);
                fontSmall.drawString(labelText, tagX + 3, tagY + 2, -1);
            }
        }

        // 5. 顶部控制栏与操作提示
        drawTopControlBar(mouseX, mouseY, themeColor);

        // 6. 绘制右键属性菜单
        if (activeMenuElement != null) {
            drawContextMenu(mouseX, mouseY);
        }
    }

    private void drawTopControlBar(int mouseX, int mouseY, int themeColor) {
        UFontRenderer font = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(18) : null;
        UFontRenderer fontSmall = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(14) : null;
        if (font == null) return;

        int barW = 360;
        int barH = 30;
        int barX = (this.width - barW) / 2;
        int barY = 8;

        net.minecraft.client.gui.Gui.drawRect(barX, barY, barX + barW, barY + barH, new Color(22, 22, 26, 235).getRGB());
        net.minecraft.client.gui.Gui.drawRect(barX, barY, barX + barW, barY + 2, themeColor);

        // Button 1: [Reset Layout]
        int btn1X = barX + 8;
        int btn1Y = barY + 4;
        int btn1W = 100;
        int btn1H = 22;
        boolean btn1Hover = mouseX >= btn1X && mouseX <= btn1X + btn1W && mouseY >= btn1Y && mouseY <= btn1Y + btn1H;
        net.minecraft.client.gui.Gui.drawRect(btn1X, btn1Y, btn1X + btn1W, btn1Y + btn1H, btn1Hover ? new Color(50, 50, 60, 240).getRGB() : new Color(34, 34, 40, 220).getRGB());
        if (btn1Hover) {
            net.minecraft.client.gui.Gui.drawRect(btn1X, btn1Y + btn1H - 2, btn1X + btn1W, btn1Y + btn1H, themeColor);
        }
        String btn1Text = I18n.get("Reset Layout");
        fontSmall.drawString(btn1Text, btn1X + (btn1W - fontSmall.getStringWidth(btn1Text)) / 2.0f, btn1Y + 5, btn1Hover ? -1 : new Color(200, 200, 200).getRGB());

        // Button 2: [Done]
        int btn2X = barX + barW - 8 - 80;
        int btn2Y = barY + 4;
        int btn2W = 80;
        int btn2H = 22;
        boolean btn2Hover = mouseX >= btn2X && mouseX <= btn2X + btn2W && mouseY >= btn2Y && mouseY <= btn2Y + btn2H;
        net.minecraft.client.gui.Gui.drawRect(btn2X, btn2Y, btn2X + btn2W, btn2Y + btn2H, btn2Hover ? themeColor : new Color(34, 34, 40, 220).getRGB());
        String btn2Text = I18n.get("Done");
        fontSmall.drawString(btn2Text, btn2X + (btn2W - fontSmall.getStringWidth(btn2Text)) / 2.0f, btn2Y + 5, -1);

        // Center Hint
        if (fontSmall != null) {
            String hint = I18n.get("Drag to adjust | Right-click to edit");
            fontSmall.drawString(hint, barX + 116, barY + 9, new Color(160, 160, 160).getRGB());
        }
    }

    /**
     * 绘制安全区边界（实线+四角加固）与内部虚线网格、X/Y中心吸附参考线
     */
    private void drawAuxiliaryGrid(int r, int g, int b, int themeColor) {
        int left = SAFETY_MARGIN;
        int top = SAFETY_MARGIN;
        int right = this.width - SAFETY_MARGIN;
        int bottom = this.height - SAFETY_MARGIN;

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int safeBorderColor = new Color(r, g, b, 45).getRGB();
        int safeCornerColor = new Color(r, g, b, 160).getRGB();
        int subtleDashedColor = new Color(255, 255, 255, 20).getRGB();

        // 1. 安全区外围实线框
        net.minecraft.client.gui.Gui.drawRect(left, top, right, top + 1, safeBorderColor);
        net.minecraft.client.gui.Gui.drawRect(left, bottom - 1, right, bottom, safeBorderColor);
        net.minecraft.client.gui.Gui.drawRect(left, top, left + 1, bottom, safeBorderColor);
        net.minecraft.client.gui.Gui.drawRect(right - 1, top, right, bottom, safeBorderColor);

        // 2. 四角 L 型加固角标
        int cornerLen = 14;
        // 左上
        net.minecraft.client.gui.Gui.drawRect(left, top, left + cornerLen, top + 2, safeCornerColor);
        net.minecraft.client.gui.Gui.drawRect(left, top, left + 2, top + cornerLen, safeCornerColor);
        // 右上
        net.minecraft.client.gui.Gui.drawRect(right - cornerLen, top, right, top + 2, safeCornerColor);
        net.minecraft.client.gui.Gui.drawRect(right - 2, top, right, top + cornerLen, safeCornerColor);
        // 左下
        net.minecraft.client.gui.Gui.drawRect(left, bottom - 2, left + cornerLen, bottom, safeCornerColor);
        net.minecraft.client.gui.Gui.drawRect(left, bottom - cornerLen, left + 2, bottom, safeCornerColor);
        // 右下
        net.minecraft.client.gui.Gui.drawRect(right - cornerLen, bottom - 2, right, bottom, safeCornerColor);
        net.minecraft.client.gui.Gui.drawRect(right - 2, bottom - cornerLen, right, bottom, safeCornerColor);

        // 3. 内部 1/4 与 3/4 辅助虚线
        drawDashedHorizontalLine(left, right, this.height / 4, 6, 6, subtleDashedColor);
        drawDashedHorizontalLine(left, right, 3 * this.height / 4, 6, 6, subtleDashedColor);
        drawDashedVerticalLine(this.width / 4, top, bottom, 6, 6, subtleDashedColor);
        drawDashedVerticalLine(3 * this.width / 4, top, bottom, 6, 6, subtleDashedColor);

        UFontRenderer fontSmall = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(14) : null;

        // 4. X 轴垂直中心线（吸附时高亮为实线 + 发光）
        if (this.isCenterHighlightX) {
            // 发光背景实线
            net.minecraft.client.gui.Gui.drawRect(centerX - 1, top, centerX + 2, bottom, new Color(r, g, b, 70).getRGB());
            // 核心高亮实线
            net.minecraft.client.gui.Gui.drawRect(centerX, top, centerX + 1, bottom, themeColor);

            if (fontSmall != null) {
                String centerTag = "X: Center (50%)";
                float tagW = fontSmall.getStringWidth(centerTag);
                int tagX = (int) (centerX - tagW / 2.0f - 4);
                net.minecraft.client.gui.Gui.drawRect(tagX, top + 42, tagX + (int) tagW + 8, top + 53, new Color(20, 20, 20, 230).getRGB());
                net.minecraft.client.gui.Gui.drawRect(tagX, top + 42, tagX + (int) tagW + 8, top + 43, themeColor);
                fontSmall.drawString(centerTag, tagX + 4, top + 44, themeColor);
            }
        } else {
            // 常态下为清晰的虚线辅助线
            drawDashedVerticalLine(centerX, top, bottom, 5, 5, new Color(255, 255, 255, 50).getRGB());
        }

        // 5. Y 轴水平中心线（吸附时高亮为实线 + 发光）
        if (this.isCenterHighlightY) {
            // 发光背景实线
            net.minecraft.client.gui.Gui.drawRect(left, centerY - 1, right, centerY + 2, new Color(r, g, b, 70).getRGB());
            // 核心高亮实线
            net.minecraft.client.gui.Gui.drawRect(left, centerY, right, centerY + 1, themeColor);

            if (fontSmall != null) {
                String centerTag = "Y: Center (50%)";
                float tagW = fontSmall.getStringWidth(centerTag);
                int tagY = (int) (centerY - 6);
                net.minecraft.client.gui.Gui.drawRect(left + 6, tagY, left + 14 + (int) tagW, tagY + 11, new Color(20, 20, 20, 230).getRGB());
                net.minecraft.client.gui.Gui.drawRect(left + 6, tagY, left + 7, tagY + 11, themeColor);
                fontSmall.drawString(centerTag, left + 10, tagY + 2, themeColor);
            }
        } else {
            // 常态下为清晰的虚线辅助线
            drawDashedHorizontalLine(left, right, centerY, 5, 5, new Color(255, 255, 255, 50).getRGB());
        }
    }

    private void drawDashedHorizontalLine(int x1, int x2, int y, int dashLen, int gapLen, int color) {
        for (int x = x1; x < x2; x += (dashLen + gapLen)) {
            int end = Math.min(x + dashLen, x2);
            net.minecraft.client.gui.Gui.drawRect(x, y, end, y + 1, color);
        }
    }

    private void drawDashedVerticalLine(int x, int y1, int y2, int dashLen, int gapLen, int color) {
        for (int y = y1; y < y2; y += (dashLen + gapLen)) {
            int end = Math.min(y + dashLen, y2);
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 1, end, color);
        }
    }

    private void drawContextMenu(int mouseX, int mouseY) {
        if (activeMenuElement == null || activeMenuElement.properties == null || activeMenuElement.properties.isEmpty()) return;

        UFontRenderer font = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(18) : null;
        if (font == null) return;

        int menuWidth = 140;
        int itemHeight = 18;
        int menuHeight = activeMenuElement.properties.size() * itemHeight + 6;

        int renderX = menuX;
        int renderY = menuY;
        if (renderX + menuWidth > this.width - SAFETY_MARGIN) renderX = this.width - menuWidth - SAFETY_MARGIN;
        if (renderY + menuHeight > this.height - SAFETY_MARGIN) renderY = this.height - menuHeight - SAFETY_MARGIN;
        if (renderX < SAFETY_MARGIN) renderX = SAFETY_MARGIN;
        if (renderY < SAFETY_MARGIN) renderY = SAFETY_MARGIN;

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        // Background
        net.minecraft.client.gui.Gui.drawRect(renderX, renderY, renderX + menuWidth, renderY + menuHeight, new Color(20, 20, 20, 245).getRGB());
        // Top accent line
        net.minecraft.client.gui.Gui.drawRect(renderX, renderY, renderX + menuWidth, renderY + 2, themeColor);

        int currentY = renderY + 4;
        for (BooleanProperty prop : activeMenuElement.properties) {
            boolean hovered = mouseX >= renderX && mouseX <= renderX + menuWidth && mouseY >= currentY && mouseY < currentY + itemHeight;
            if (hovered) {
                net.minecraft.client.gui.Gui.drawRect(renderX, currentY, renderX + menuWidth, currentY + itemHeight, new Color(45, 45, 45, 180).getRGB());
            }

            String label = I18n.get(prop.getName());
            if (label == null || label.equals(prop.getName())) {
                label = prop.getName().replace(activeMenuElement.name.split(" ")[0], "").trim();
            }
            font.drawString(label, renderX + 6, currentY + 5, -1);

            // Toggle Switch
            int switchX = renderX + menuWidth - 26;
            int switchY = currentY + 6;

            net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 20, switchY + 4, new Color(30, 30, 30).getRGB());
            if (prop.getValue()) {
                net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 20, switchY + 4, themeColor);
                net.minecraft.client.gui.Gui.drawRect(switchX + 14, switchY, switchX + 20, switchY + 6, themeColor);
            } else {
                net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 6, switchY + 6, new Color(140, 140, 140).getRGB());
            }

            currentY += itemHeight;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int barW = 360;
        int barH = 30;
        int barX = (this.width - barW) / 2;
        int barY = 8;

        // Button 1: [重置默认布局]
        int btn1X = barX + 8;
        int btn1Y = barY + 4;
        int btn1W = 100;
        int btn1H = 22;
        if (mouseX >= btn1X && mouseX <= btn1X + btn1W && mouseY >= btn1Y && mouseY <= btn1Y + btn1H) {
            HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
            if (hud != null && mc != null) {
                hud.resetDefaultPositions(new ScaledResolution(mc));
                GuiConfig.save();
            }
            return;
        }

        // Button 2: [完成]
        int btn2X = barX + barW - 8 - 80;
        int btn2Y = barY + 4;
        int btn2W = 80;
        int btn2H = 22;
        if (mouseX >= btn2X && mouseX <= btn2X + btn2W && mouseY >= btn2Y && mouseY <= btn2Y + btn2H) {
            this.mc.displayGuiScreen(null);
            return;
        }

        if (activeMenuElement != null) {
            int menuWidth = 140;
            int itemHeight = 18;
            int menuHeight = activeMenuElement.properties.size() * itemHeight + 6;

            int renderX = menuX;
            int renderY = menuY;
            if (renderX + menuWidth > this.width - SAFETY_MARGIN) renderX = this.width - menuWidth - SAFETY_MARGIN;
            if (renderY + menuHeight > this.height - SAFETY_MARGIN) renderY = this.height - menuHeight - SAFETY_MARGIN;
            if (renderX < SAFETY_MARGIN) renderX = SAFETY_MARGIN;
            if (renderY < SAFETY_MARGIN) renderY = SAFETY_MARGIN;

            if (mouseX >= renderX && mouseX <= renderX + menuWidth && mouseY >= renderY && mouseY <= renderY + menuHeight) {
                if (mouseButton == 0) { // Left click toggles property
                    int currentY = renderY + 4;
                    for (BooleanProperty prop : activeMenuElement.properties) {
                        if (mouseY >= currentY && mouseY < currentY + itemHeight) {
                            prop.setValue(!prop.getValue());
                            return;
                        }
                        currentY += itemHeight;
                    }
                }
                return;
            } else {
                activeMenuElement = null;
            }
        }

        for (DraggableElement el : elements) {
            if (el.mouseClicked(mouseX, mouseY, mouseButton)) {
                if (mouseButton == 1) { // Right click opens menu
                    if (el.properties != null && !el.properties.isEmpty()) {
                        activeMenuElement = el;
                        menuX = mouseX;
                        menuY = mouseY;
                    }
                }
                break;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        for (DraggableElement el : elements) {
            el.mouseReleased(mouseX, mouseY, state);
        }
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        GuiConfig.save();
    }

    public static class DraggableElement {
        public String name;
        public IntProperty xProp;
        public IntProperty yProp;
        public Supplier<Integer> widthSupplier;
        public Supplier<Integer> heightSupplier;
        public Runnable renderCallback;
        public List<BooleanProperty> properties;

        public boolean isDragging = false;
        public boolean isSnappedCenterX = false;
        public boolean isSnappedCenterY = false;

        private int dragOffsetX = 0;
        private int dragOffsetY = 0;

        public DraggableElement(String name, IntProperty xProp, IntProperty yProp, Supplier<Integer> widthSupplier, Supplier<Integer> heightSupplier, Runnable renderCallback, List<BooleanProperty> properties) {
            this.name = name;
            this.xProp = xProp;
            this.yProp = yProp;
            this.widthSupplier = widthSupplier;
            this.heightSupplier = heightSupplier;
            this.renderCallback = renderCallback;
            this.properties = properties;
        }

        public void update(int mouseX, int mouseY, int screenWidth, int screenHeight) {
            int elWidth = widthSupplier.get();
            int elHeight = heightSupplier.get();

            int minX = SAFETY_MARGIN;
            int maxX = Math.max(minX, screenWidth - elWidth - SAFETY_MARGIN);
            int minY = SAFETY_MARGIN;
            int maxY = Math.max(minY, screenHeight - elHeight - SAFETY_MARGIN);

            if (isDragging) {
                int rawX = mouseX - dragOffsetX;
                int rawY = mouseY - dragOffsetY;

                float elCenterX = rawX + elWidth / 2.0f;
                float elCenterY = rawY + elHeight / 2.0f;
                float screenCenterX = screenWidth / 2.0f;
                float screenCenterY = screenHeight / 2.0f;

                this.isSnappedCenterX = false;
                this.isSnappedCenterY = false;

                // 1. X 轴磁吸 (屏幕中心线 / 左右安全边界)
                if (Math.abs(elCenterX - screenCenterX) <= SNAP_THRESHOLD) {
                    rawX = Math.round(screenCenterX - elWidth / 2.0f);
                    this.isSnappedCenterX = true;
                } else if (Math.abs(rawX - minX) <= SNAP_THRESHOLD) {
                    rawX = minX;
                } else if (Math.abs(rawX - maxX) <= SNAP_THRESHOLD) {
                    rawX = maxX;
                }

                // 2. Y 轴磁吸 (屏幕中心线 / 上下安全边界)
                if (Math.abs(elCenterY - screenCenterY) <= SNAP_THRESHOLD) {
                    rawY = Math.round(screenCenterY - elHeight / 2.0f);
                    this.isSnappedCenterY = true;
                } else if (Math.abs(rawY - minY) <= SNAP_THRESHOLD) {
                    rawY = minY;
                } else if (Math.abs(rawY - maxY) <= SNAP_THRESHOLD) {
                    rawY = maxY;
                }

                int clampedX = Math.max(minX, Math.min(rawX, maxX));
                int clampedY = Math.max(minY, Math.min(rawY, maxY));

                xProp.setValue(clampedX);
                yProp.setValue(clampedY);
            } else {
                this.isSnappedCenterX = false;
                this.isSnappedCenterY = false;

                // 如果当前位置因外部参数超出安全区，自动吸附回安全区内
                int curX = xProp.getValue();
                int curY = yProp.getValue();
                if (curX < minX || curX > maxX) {
                    xProp.setValue(Math.max(minX, Math.min(curX, maxX)));
                }
                if (curY < minY || curY > maxY) {
                    yProp.setValue(Math.max(minY, Math.min(curY, maxY)));
                }
            }
        }

        public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
            int x = xProp.getValue();
            int y = yProp.getValue();
            int width = widthSupplier.get();
            int height = heightSupplier.get();

            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                if (mouseButton == 0) {
                    isDragging = true;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                    return true;
                } else if (mouseButton == 1) {
                    return true; // Context menu
                }
            }
            return false;
        }

        public void mouseReleased(int mouseX, int mouseY, int state) {
            if (state == 0) {
                isDragging = false;
                isSnappedCenterX = false;
                isSnappedCenterY = false;
            }
        }
    }
}

