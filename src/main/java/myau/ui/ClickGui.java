package myau.ui;

import myau.Myau;
import myau.font.UFontRenderer;
import myau.module.Module;
import myau.module.modules.*;
import myau.ui.components.CategoryComponent;
import myau.ui.components.RageBotCategoryComponent;
import myau.ui.components.ArsenalCategoryComponent;
import myau.util.Animation;
import myau.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.io.File;
import java.util.*;

public class ClickGui extends GuiScreen {
    private static ClickGui instance;
    private final File configFile = new File("./config/Myau/", "clickgui.txt");
    private final ArrayList<CategoryComponent> categoryList;

    private int windowX = 100;
    private int windowY = 100;
    private final int windowWidth = 450;
    private final int windowHeight = 320;
    private boolean dragging = false;
    private int dragX, dragY;
    private int selectedCategory = 0;
    private final Animation openAnimation = new Animation(0, 0, 0.15f);

    public ClickGui() {
        instance = this;

        List<Module> combatModules = new ArrayList<>();
        combatModules.add(Myau.moduleManager.getModule(RageBot.class));

        List<Module> movementModules = new ArrayList<>();

        List<Module> renderModules = new ArrayList<>();
        renderModules.add(Myau.moduleManager.getModule(ESP.class));
        renderModules.add(Myau.moduleManager.getModule(TeamESP.class));
        renderModules.add(Myau.moduleManager.getModule(DownedESP.class));
        renderModules.add(Myau.moduleManager.getModule(ItemESP.class));
        renderModules.add(Myau.moduleManager.getModule(Chams.class));
        renderModules.add(Myau.moduleManager.getModule(FullBright.class));
        renderModules.add(Myau.moduleManager.getModule(Tracers.class));
        renderModules.add(Myau.moduleManager.getModule(BulletTrails.class));
        renderModules.add(Myau.moduleManager.getModule(NameTags.class));
        renderModules.add(Myau.moduleManager.getModule(ViewClip.class));
        renderModules.add(Myau.moduleManager.getModule(NoHurtCam.class));
        renderModules.add(Myau.moduleManager.getModule(HUD.class));
        renderModules.add(Myau.moduleManager.getModule(GuiModule.class));
        renderModules.add(Myau.moduleManager.getModule(Radar.class));
        renderModules.add(Myau.moduleManager.getModule(BabyZombieWarning.class));

        List<Module> playerModules = new ArrayList<>();
        playerModules.add(Myau.moduleManager.getModule(AutoRevive.class));

        List<Module> themeModules = new ArrayList<>();
        themeModules.add(Myau.moduleManager.getModule(ClientTheme.class));

        Comparator<Module> comparator = Comparator.comparing(m -> m.getName().toLowerCase());
        combatModules.sort(comparator);
        movementModules.sort(comparator);
        renderModules.sort(comparator);
        playerModules.sort(comparator);

        this.categoryList = new ArrayList<>();
        categoryList.add(new RageBotCategoryComponent("RageBot", combatModules));
        categoryList.add(new ArsenalCategoryComponent("Arsenal", movementModules));
        categoryList.add(new CategoryComponent("Render", renderModules));
        categoryList.add(new CategoryComponent("Player", playerModules));
        categoryList.add(new CategoryComponent("Theme", themeModules));
    }

    public static ClickGui getInstance() {
        return instance;
    }

    @Override
    public void initGui() {
        super.initGui();
        openAnimation.setValue(0);
        openAnimation.setTarget(1);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        openAnimation.update();
        float anim = openAnimation.getValue();
        
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, (int)(100 * anim)).getRGB());

        if (dragging) {
            windowX = mouseX - dragX;
            windowY = mouseY - dragY;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(windowX + windowWidth / 2f, windowY + windowHeight / 2f, 0);
        GL11.glScalef(anim, anim, 1);
        GL11.glTranslatef(-(windowX + windowWidth / 2f), -(windowY + windowHeight / 2f), 0);

        int sidebarWidth = 100;

        // Main Window Background (Square)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(20, 20, 20, 240).getRGB());
        
        // Sidebar Background (Square)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + sidebarWidth, windowY + windowHeight, new Color(15, 15, 15, 255).getRGB());
        
        // Top edge highlight
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 2, ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0));

        UFontRenderer font24 = Myau.fontManager.getFont(24);
        UFontRenderer font18 = Myau.fontManager.getFont(18);

        font24.drawString("Arcadium", windowX + 15, windowY + 15, ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0));
        
        int catY = windowY + 50;
        for (int i = 0; i < categoryList.size(); i++) {
            CategoryComponent cat = categoryList.get(i);
            boolean selected = (i == selectedCategory);
            
            if (selected) {
                int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), i * 30L);
                net.minecraft.client.gui.Gui.drawRect(windowX + 5, catY, windowX + sidebarWidth - 5, catY + 25, new Color(40, 40, 40, 200).getRGB());
                net.minecraft.client.gui.Gui.drawRect(windowX + 5, catY + 5, windowX + 7, catY + 20, catColor);
            }
            
            font18.drawString(cat.getName(), windowX + 15, catY + 5, selected ? -1 : new Color(170, 170, 170).getRGB());
            catY += 30;
        }

        // Draw Edit HUD Button
        int btnWidth = 100;
        int btnHeight = 25;
        int btnX = windowX;
        int btnY = windowY + windowHeight - btnHeight;
        
        boolean btnHovered = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(30, 30, 30, 255).getRGB());
        if (btnHovered) {
            net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(50, 50, 50, 255).getRGB());
        }
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + 1, new Color(15, 15, 15, 255).getRGB()); // Separator
        font18.drawString("Edit HUD", btnX + 25, btnY + 7, -1);

        // Draw Content
        CategoryComponent current = categoryList.get(selectedCategory);
        current.setLocation(windowX + sidebarWidth, windowY);
        current.setSize(windowWidth - sidebarWidth, windowHeight);
        
        current.update(mouseX, mouseY);
        current.render(mouseX, mouseY);

        GL11.glPopMatrix();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && mouseX >= windowX && mouseX <= windowX + windowWidth && mouseY >= windowY && mouseY <= windowY + 20) {
            dragging = true;
            dragX = mouseX - windowX;
            dragY = mouseY - windowY;
        }

        int btnWidth = 100;
        int btnHeight = 25;
        int btnX = windowX;
        int btnY = windowY + windowHeight - btnHeight;
        if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
            if (mouseButton == 0) {
                this.mc.displayGuiScreen(new GuiEditHUD());
                return;
            }
        }

        int catY = windowY + 50;
        for (int i = 0; i < categoryList.size(); i++) {
            if (mouseX >= windowX && mouseX <= windowX + 100 && mouseY >= catY && mouseY <= catY + 25) {
                selectedCategory = i;
                return;
            }
            catY += 30;
        }

        CategoryComponent current = categoryList.get(selectedCategory);
        current.mousePressed(mouseX, mouseY, mouseButton);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            dragging = false;
        }
        categoryList.get(selectedCategory).mouseReleased(mouseX, mouseY, mouseButton);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1) {
            openAnimation.setTarget(0);
            this.mc.displayGuiScreen(null);
        } else {
            categoryList.get(selectedCategory).keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
