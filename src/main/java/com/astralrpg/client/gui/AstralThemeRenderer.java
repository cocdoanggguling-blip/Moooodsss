package com.astralrpg.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public final class AstralThemeRenderer {
    public static final int BG_NIGHT_ALPHA_85 = 0xD90B0E1A;
    public static final int STAR_COLOR = 0xFFE8EEFF;
    public static final int GOLD_ACCENT = 0xFFFFD36E;
    public static final int NAGA_COLOR = 0xFFFF7A45;
    public static final int SERIGALA_COLOR = 0xFFC7D2E8;
    public static final int PAUS_COLOR = 0xFF3FB8FF;
    public static final int TEXT_PRIMARY = 0xFFE8EEFF;
    public static final int TEXT_MUTED = 0xFF9AA7C7;
    public static final int PANEL_FILL = 0xCC12172B;
    public static final int PANEL_BORDER = 0x99FFD36E;

    public static final long TRANSITION_MS = 250L;

    private AstralThemeRenderer() {
    }

    public static float easeOutCubic(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        float inv = 1.0f - clamped;
        return 1.0f - (inv * inv * inv);
    }

    public static void renderNightSkyParallax(GuiGraphics graphics, int width, int height, long elapsedMs, float dragOffsetX, float dragOffsetY) {
        graphics.fill(0, 0, width, height, BG_NIGHT_ALPHA_85);

        float timeSec = elapsedMs / 1000.0f;

        int layer1Count = 28;
        for (int i = 0; i < layer1Count; i++) {
            int seedX = ((i * 197 + 53) % 997);
            int seedY = ((i * 313 + 97) % 991);
            float baseX = (seedX / 997.0f) * width;
            float baseY = (seedY / 991.0f) * height;
            float driftX = (timeSec * 4.5f + dragOffsetX * 0.15f) % Math.max(1, width);
            float driftY = (timeSec * 1.8f + dragOffsetY * 0.15f) % Math.max(1, height);
            int x = (int) ((baseX + driftX) % Math.max(1, width));
            int y = (int) ((baseY + driftY) % Math.max(1, height));
            graphics.fill(x, y, x + 1, y + 1, 0x88E8EEFF);
        }

        int layer2Count = 18;
        for (int i = 0; i < layer2Count; i++) {
            int seedX = ((i * 439 + 131) % 983);
            int seedY = ((i * 577 + 211) % 977);
            float baseX = (seedX / 983.0f) * width;
            float baseY = (seedY / 977.0f) * height;
            float driftX = (timeSec * 11.0f + dragOffsetX * 0.35f) % Math.max(1, width);
            float driftY = (timeSec * 4.2f + dragOffsetY * 0.35f) % Math.max(1, height);
            int x = (int) ((baseX + driftX) % Math.max(1, width));
            int y = (int) ((baseY + driftY) % Math.max(1, height));
            graphics.fill(x, y, x + 2, y + 2, STAR_COLOR);
        }

        int margin = 12;
        graphics.hLine(margin, width - margin - 1, margin, 0x55FFD36E);
        graphics.hLine(margin, width - margin - 1, height - margin - 1, 0x55FFD36E);
        graphics.vLine(margin, margin, height - margin - 1, 0x55FFD36E);
        graphics.vLine(width - margin - 1, margin, height - margin - 1, 0x55FFD36E);
    }

    public static void drawLine(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int steps = Math.max(dx, dy);
        if (steps <= 0) {
            graphics.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            int px = Math.round(x0 + (x1 - x0) * t);
            int py = Math.round(y0 + (y1 - y0) * t);
            graphics.fill(px, py, px + 1, py + 1, color);
        }
    }

    public static void drawPanel(GuiGraphics graphics, int x, int y, int w, int h, int borderColor) {
        graphics.fill(x, y, x + w, y + h, PANEL_FILL);
        graphics.hLine(x, x + w - 1, y, borderColor);
        graphics.hLine(x, x + w - 1, y + h - 1, borderColor);
        graphics.vLine(x, y, y + h - 1, borderColor);
        graphics.vLine(x + w - 1, y, y + h - 1, borderColor);
    }
}
