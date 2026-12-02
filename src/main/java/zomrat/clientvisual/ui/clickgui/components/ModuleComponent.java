package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.dataset.impl.*;
import zomrat.clientvisual.render.Animation;
import zomrat.clientvisual.render.RenderUtil;
import zomrat.clientother.util.text.I18n;
import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class ModuleComponent implements Component {
    public Module mod;
    public CategoryComponent category;
    public int offsetY;
    public final ArrayList<Component> settings;
    public boolean panelExpand;
    private Animation hoverAnim = new Animation(0, 0, 0.2f);
    public boolean hideHeader = false;

    public ModuleComponent(Module mod, CategoryComponent category, int offsetY) {
        this.mod = mod;
        this.category = category;
        this.offsetY = offsetY;
        this.settings = new ArrayList<>();
        this.panelExpand = false;
        
        if (!Zomrat.propertyManager.properties.get(mod.getClass()).isEmpty()) {
            for (Property<?> baseProperty : Zomrat.propertyManager.properties.get(mod.getClass())) {
                if (baseProperty instanceof BooleanProperty) {
                    this.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, this, 0));
                } else if (baseProperty instanceof FloatProperty) {
                    this.settings.add(new SliderComponent(new FloatSlider((FloatProperty) baseProperty), this, 0));
                } else if (baseProperty instanceof IntProperty) {
                    this.settings.add(new SliderComponent(new IntSlider((IntProperty) baseProperty), this, 0));
                } else if (baseProperty instanceof PercentProperty) {
                    this.settings.add(new SliderComponent(new PercentageSlider((PercentProperty) baseProperty), this, 0));
                } else if (baseProperty instanceof ModeProperty) {
                    this.settings.add(new ModeComponent((ModeProperty) baseProperty, this, 0));
                } else if (baseProperty instanceof ColorProperty) {
                    this.settings.add(new ColorSliderComponent((ColorProperty) baseProperty, this, 0));
                } else if (baseProperty instanceof BoundsProperty) {
                    this.settings.add(new BoundsComponent((BoundsProperty) baseProperty, this, 0));
                } else if (baseProperty instanceof TextProperty) {
                    this.settings.add(new TextComponent((TextProperty) baseProperty, this, 0));
                }
            }
        }
        this.settings.add(new BindComponent(this, 0));
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
        int currentY = this.offsetY + (hideHeader ? 0 : 50);
        for (Component c : this.settings) {
            c.setComponentStartAt(currentY);
            if (c.isVisible()) {
                currentY += c.getHeight();
            }
        }
    }

    public int getHeight() {
        if (hideHeader) {
            int h = 0;
            for (Component c : settings) {
                if (c.isVisible()) h += c.getHeight();
            }
            return h;
        }
        if (!panelExpand) return 50;
        int h = 50;
        for (Component c : settings) {
            if (c.isVisible()) h += c.getHeight();
        }
        return h;
    }

    public void draw(AtomicInteger offset) {
        hoverAnim.update();
        
        int x = category.getX() + 10;
        int y = category.getY() + offsetY + 10;
        int width = category.getWidth() - 20;
        int height = 50;

        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) {
                    c.draw(offset);
                    offset.incrementAndGet();
                }
            }
            return;
        }
        
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), offsetY * 5L);
        
        boolean compact = ClientTheme.getInstance().isCompactClickGui();
        if (compact) {
            RenderUtil.drawRoundedRect(x, y, x + width, y + height, 7,
                    mod.isEnabled() ? new Color(31, 38, 52, 255).getRGB() : new Color(24, 27, 35, 255).getRGB());
            if (mod.isEnabled()) {
                RenderUtil.drawRoundedRect(x + 4, y + 8, x + 7, y + height - 8, 1, clientColor);
            }
            if (hoverAnim.getValue() > 0) {
                int alpha = Math.min(32, (int) (hoverAnim.getValue() * 32));
                RenderUtil.drawRoundedRect(x, y, x + width, y + height, 7, new Color(255, 255, 255, alpha).getRGB());
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(30, 30, 30, 255).getRGB());
            if (mod.isEnabled()) {
                net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(clientColor).darker().darker().getRGB());
                net.minecraft.client.gui.Gui.drawRect(x, y, x + 3, y + height, clientColor);
            }
        }

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        font.drawString(I18n.get(mod.getName()), x + (compact ? 16 : 10), y + 12, mod.isEnabled() ? -1 : new Color(170, 170, 170).getRGB());
        
        if (panelExpand) {
            if (compact) {
                RenderUtil.drawRoundedRect(x, y + 46, x + width, y + getHeight(), 7, new Color(20, 23, 30, 255).getRGB());
            } else {
                net.minecraft.client.gui.Gui.drawRect(x, y + 50, x + width, y + getHeight(), new Color(25, 25, 25, 255).getRGB());
            }
            for (Component c : settings) {
                if (c.isVisible()) {
                    c.draw(offset);
                    offset.incrementAndGet();
                }
            }
        }
    }

    public void update(int mousePosX, int mousePosY) {
        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) c.update(mousePosX, mousePosY);
            }
            return;
        }

        int x = category.getX() + 10;
        int y = category.getY() + offsetY + 10;
        int width = category.getWidth() - 20;
        
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + 50;
        hoverAnim.setTarget(hovered ? 1 : 0);
        
        if (hovered) {
            String desc = I18n.getModuleDescription(mod.getName());
            if (desc != null && !desc.isEmpty()) {
                zomrat.clientvisual.ui.ClickGui.currentTooltip = desc;
            }
        }
        
        if (panelExpand) {
            for (Component c : settings) {
                if (c.isVisible()) c.update(mousePosX, mousePosY);
            }
        }
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) c.mouseDown(mousePosX, mousePosY, button);
            }
            return;
        }

        int x = category.getX() + 10;
        int y = category.getY() + offsetY + 10;
        int width = category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + 50;
        
        if (hovered) {
            if (button == 0) mod.toggle();
            else if (button == 1) panelExpand = !panelExpand;
        }
        
        if (panelExpand) {
            for (Component c : settings) {
                if (c.isVisible()) c.mouseDown(mousePosX, mousePosY, button);
            }
        }
    }

    public void mouseReleased(int x, int y, int button) {
        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) c.mouseReleased(x, y, button);
            }
            return;
        }
        if (panelExpand) {
            for (Component c : settings) {
                if (c.isVisible()) c.mouseReleased(x, y, button);
            }
        }
    }

    public void keyTyped(char chatTyped, int keyCode) {
        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) c.keyTyped(chatTyped, keyCode);
            }
            return;
        }
        if (panelExpand) {
            for (Component c : settings) {
                if (c.isVisible()) c.keyTyped(chatTyped, keyCode);
            }
        }
    }

    public boolean isVisible() { return true; }
}
