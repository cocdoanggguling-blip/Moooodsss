package com.astralrpg.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class AstralButton {
    private int x;
    private int y;
    private int width;
    private int height;
    private Component label;
    private int accentColor;
    private boolean enabled = true;
    private boolean pressed = false;
    private final Runnable onPress;

    public AstralButton(int x, int y, int width, int height, Component label, int accentColor, Runnable onPress) {
        this.x = x;
        this.y = y;
        this.width = Math.max(20, width);
        this.height = Math.max(20, height);
        this.label = label;
        this.accentColor = accentColor;
        this.onPress = onPress;
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = Math.max(20, width);
        this.height = Math.max(20, height);
    }

    public void setLabel(Component label) {
        this.label = label;
    }

    public void setAccentColor(int accentColor) {
        this.accentColor = accentColor;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            this.pressed = false;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isInside(double mx, double my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !enabled) {
            return false;
        }
        if (isInside(mx, my)) {
            pressed = true;
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        if (button != 0) {
            return false;
        }
        boolean wasPressed = pressed;
        pressed = false;
        if (wasPressed && enabled && isInside(mx, my)) {
            onPress.run();
            return true;
        }
        return false;
    }

    public void render(GuiGraphics graphics, Font font, double mx, double my) {
        boolean hovered = enabled && isInside(mx, my);
        int fill = !enabled
            ? 0x66161B2E
            : (pressed ? 0xEE243056 : (hovered ? 0xDD1C2542 : 0xCC12172B));
        int border = !enabled
            ? 0x556E7A99
            : ((hovered || pressed) ? AstralThemeRenderer.GOLD_ACCENT : accentColor);

        graphics.fill(x, y, x + width, y + height, fill);
        graphics.hLine(x, x + width - 1, y, border);
        graphics.hLine(x, x + width - 1, y + height - 1, border);
        graphics.vLine(x, y, y + height - 1, border);
        graphics.vLine(x + width - 1, y, y + height - 1, border);

        int textColor = !enabled ? AstralThemeRenderer.TEXT_MUTED : AstralThemeRenderer.TEXT_PRIMARY;
        int textX = x + (width - font.width(label)) / 2;
        int textY = y + (height - font.lineHeight) / 2 + 1;
        graphics.drawString(font, label, textX, textY, textColor, false);
    }
}
