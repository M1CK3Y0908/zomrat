package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.dataset.impl.*;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseIcons;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import zomrat.clientvisual.render.Animation;
import zomrat.clientother.util.text.I18n;

import java.awt.Color;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class ModuleComponent implements Component {
    public Module mod;
    public CategoryComponent category;
    public int offsetY;
    public final ArrayList<Component> settings;
    public boolean panelExpand;
    public boolean hideHeader = false;

    private final Animation hoverAnim = new Animation(0, 0, 0.2f);

    private final NeverloseAnim nlHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlToggle = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlExpand = new NeverloseAnim(0.0F);
    private boolean hovered = false;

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

    public boolean isNeverlose() {
        ClientTheme theme = ClientTheme.getInstance();
        return theme != null && theme.isNeverloseClickGui();
    }

    /** Height of the module's own row (without its settings). */
    public int headerHeight() {
        return isNeverlose() ? NeverloseTheme.MODULE_H : 50;
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
        int currentY = this.offsetY + (hideHeader ? 0 : headerHeight());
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
        int header = headerHeight();
        if (!panelExpand) return header;
        int h = header;
        for (Component c : settings) {
            if (c.isVisible()) h += c.getHeight();
        }
        return h;
    }

    public void draw(AtomicInteger offset) {
        if (isNeverlose()) {
            drawNeverlose(offset);
            return;
        }
        drawClassic(offset);
    }

    // ==================================================================
    // Neverlose V4 card
    // ==================================================================

    private void drawNeverlose(AtomicInteger offset) {
        int x = category.getX() + 10;
        int y = category.getY() + offsetY + 10;
        int width = category.getWidth() - 20;
        int header = NeverloseTheme.MODULE_H;

        if (hideHeader) {
            for (Component c : settings) {
                if (c.isVisible()) {
                    c.draw(offset);
                    offset.incrementAndGet();
                }
            }
            return;
        }

        nlHover.update();
        nlHover.set(hovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlToggle.update();
        nlToggle.set(mod.isEnabled() ? 1.0F : 0.0F, NeverloseTheme.ANIM_TOGGLE);
        nlExpand.update();
        nlExpand.set(panelExpand ? 1.0F : 0.0F, NeverloseTheme.ANIM_CONTENT);

        float hover = nlHover.get();
        float toggle = nlToggle.get();
        int accent = NeverloseTheme.accent(offsetY * 5L);

        int bottom = y + getHeight();

        // expanded body plate — drawn first so the header can sit on top of it
        if (panelExpand) {
            int plate = NeverloseTheme.withAlpha(
                    NeverloseTheme.mix(NeverloseTheme.CARD, NeverloseTheme.FRAME, 0.55F), 0xE6);
            NeverloseRender.smoothRect(x, y + header - 8, x + width, bottom, NeverloseTheme.RADIUS_CARD, plate);
            NeverloseRender.outline(x, y + header - 8, x + width, bottom, NeverloseTheme.RADIUS_CARD,
                    NeverloseTheme.withAlpha(NeverloseTheme.CARD_BORDER, 0x66));
        }

        int cardColor = NeverloseTheme.mix(NeverloseTheme.CARD,
                NeverloseTheme.mix(NeverloseTheme.CARD, accent, 0.18F), toggle);
        NeverloseRender.smoothRect(x, y, x + width, y + header, NeverloseTheme.RADIUS_CARD, cardColor);
        if (hover > 0.01F) {
            NeverloseRender.smoothRect(x, y, x + width, y + header, NeverloseTheme.RADIUS_CARD,
                    NeverloseTheme.alpha(NeverloseTheme.HOVER, hover * 0.9F));
        }
        NeverloseRender.outline(x, y, x + width, y + header, NeverloseTheme.RADIUS_CARD,
                NeverloseTheme.mix(NeverloseTheme.CARD_BORDER,
                        NeverloseTheme.withAlpha(accent, 0x66), toggle));

        // accent marker while the module is on
        if (toggle > 0.02F) {
            NeverloseRender.smoothRect(x + 1, y + 9, x + 4, y + header - 9, 1.5F,
                    NeverloseTheme.alpha(accent, toggle));
        }

        UFontRenderer font = NeverloseTheme.bodyFont();
        boolean hasSettings = !settings.isEmpty();
        float toggleX = x + width - 12.0F - NeverloseTheme.TOGGLE_W;
        float textRight = hasSettings ? toggleX - 16.0F : toggleX - 6.0F;
        String label = NeverloseRender.trim(font, I18n.get(mod.getName()), textRight - (x + 12.0F));
        int labelColor = NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT,
                Math.max(toggle * 0.65F, hover));
        NeverloseRender.textCenteredY(font, label, x + 12.0F, y, y + header, labelColor);

        // chevron for expandable modules
        if (hasSettings) {
            String glyph = panelExpand ? NeverloseIcons.ANGLE_DOWN : NeverloseIcons.ANGLE_RIGHT;
            NeverloseRender.iconCentered(glyph, toggleX - 15.0F, y, header,
                    NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, hover), 9);
        }

        drawToggle(toggleX, y + (header - NeverloseTheme.TOGGLE_H) / 2.0F, toggle, accent);
        if (!panelExpand) return;

        for (Component c : settings) {
            if (c.isVisible()) {
                c.draw(offset);
                offset.incrementAndGet();
            }
        }
    }

    /** neverlose toggle switch: rounded track + sliding knob. */
    private void drawToggle(float x, float y, float t, int accent) {
        NeverloseRender.toggle(x, y, t, accent);
    }

    // ==================================================================
    // Classic card
    // ==================================================================

    private void drawClassic(AtomicInteger offset) {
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

        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(30, 30, 30, 255).getRGB());
        if (mod.isEnabled()) {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(clientColor).darker().darker().getRGB());
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 3, y + height, clientColor);
        }

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        font.drawString(I18n.get(mod.getName()), x + 10, y + 12, mod.isEnabled() ? -1 : new Color(170, 170, 170).getRGB());

        if (panelExpand) {
            net.minecraft.client.gui.Gui.drawRect(x, y + 50, x + width, y + getHeight(), new Color(25, 25, 25, 255).getRGB());
            for (Component c : settings) {
                if (c.isVisible()) {
                    c.draw(offset);
                    offset.incrementAndGet();
                }
            }
        }
    }

    // ==================================================================
    // Interaction
    // ==================================================================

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

        hovered = mousePosX >= x && mousePosX <= x + width
                && mousePosY >= y && mousePosY <= y + headerHeight();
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
        boolean hoveredRow = mousePosX >= x && mousePosX <= x + width
                && mousePosY >= y && mousePosY <= y + headerHeight();

        if (hoveredRow) {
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
