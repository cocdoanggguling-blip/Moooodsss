package com.astralrpg.client.gui;

import com.astralrpg.client.input.AstralKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class RadialMenuScreen extends Screen {
    private final long openedAtMs;
    private boolean closing = false;
    private long closeStartedAtMs = 0L;
    private Runnable pendingNextScreen = null;

    private float dragOffsetX = 0.0f;
    private float dragOffsetY = 0.0f;
    private double lastMouseX;
    private double lastMouseY;
    private boolean draggingBg = false;

    private AstralButton statusBtn;
    private AstralButton skillTreeBtn;
    private AstralButton guideBtn;
    private AstralButton closeBtn;

    public RadialMenuScreen() {
        super(Component.translatable("screen.astralrpg.radial_menu"));
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int btnW = Math.max(96, Math.min(128, this.width / 4));
        int btnH = 24;

        statusBtn = new AstralButton(
            cx - btnW / 2,
            cy - 44,
            btnW,
            btnH,
            Component.translatable("ui.astralrpg.radial.status"),
            AstralThemeRenderer.PAUS_COLOR,
            () -> requestClose(() -> Minecraft.getInstance().setScreen(new StatusScreen()))
        );

        skillTreeBtn = new AstralButton(
            cx - btnW - 14,
            cy + 14,
            btnW,
            btnH,
            Component.translatable("ui.astralrpg.radial.skill_tree"),
            AstralThemeRenderer.NAGA_COLOR,
            () -> requestClose(() -> Minecraft.getInstance().setScreen(new ConstellationTreeScreen()))
        );

        guideBtn = new AstralButton(
            cx + 14,
            cy + 14,
            btnW,
            btnH,
            Component.translatable("ui.astralrpg.radial.guide"),
            AstralThemeRenderer.SERIGALA_COLOR,
            () -> requestClose(() -> Minecraft.getInstance().setScreen(new GuideBookScreen()))
        );

        closeBtn = new AstralButton(
            cx - 40,
            this.height - 34,
            80,
            22,
            Component.translatable("ui.astralrpg.close"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> requestClose(null)
        );
    }

    private void requestClose(Runnable afterClose) {
        if (!closing) {
            closing = true;
            closeStartedAtMs = System.currentTimeMillis();
            pendingNextScreen = afterClose;
        }
    }

    private float getTransitionProgress() {
        long now = System.currentTimeMillis();
        if (closing) {
            float t = (now - closeStartedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS;
            return 1.0f - AstralThemeRenderer.easeOutCubic(t);
        }
        float t = (now - openedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS;
        return AstralThemeRenderer.easeOutCubic(t);
    }

    @Override
    public void tick() {
        if (closing) {
            long elapsed = System.currentTimeMillis() - closeStartedAtMs;
            if (elapsed >= AstralThemeRenderer.TRANSITION_MS) {
                Runnable action = pendingNextScreen;
                pendingNextScreen = null;
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(null);
                if (action != null) {
                    action.run();
                }
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || AstralKeybinds.RADIAL_MENU.matches(keyCode, scanCode)) {
            requestClose(null);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        if (closeBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (statusBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (skillTreeBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (guideBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        draggingBg = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && draggingBg) {
            dragOffsetX = Mth.clamp(dragOffsetX + (float) (mouseX - lastMouseX), -40.0f, 40.0f);
            dragOffsetY = Mth.clamp(dragOffsetY + (float) (mouseY - lastMouseY), -40.0f, 40.0f);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        draggingBg = false;
        if (closeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (statusBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (skillTreeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (guideBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float progress = getTransitionProgress();
        long elapsed = System.currentTimeMillis() - openedAtMs;
        AstralThemeRenderer.renderNightSkyParallax(graphics, this.width, this.height, elapsed, dragOffsetX, dragOffsetY);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int radius = Math.max(36, Math.min(this.width, this.height) / 5);

        graphics.pose().pushPose();
        float scale = 0.92f + (0.08f * progress);
        graphics.pose().translate(cx, cy, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-cx, -cy, 0.0f);

        int ringSegments = 36;
        for (int i = 0; i < ringSegments; i++) {
            double a0 = (2.0 * Math.PI * i) / ringSegments;
            double a1 = (2.0 * Math.PI * (i + 1)) / ringSegments;
            int x0 = cx + (int) Math.round(Math.cos(a0) * radius);
            int y0 = cy + (int) Math.round(Math.sin(a0) * radius);
            int x1 = cx + (int) Math.round(Math.cos(a1) * radius);
            int y1 = cy + (int) Math.round(Math.sin(a1) * radius);
            AstralThemeRenderer.drawLine(graphics, x0, y0, x1, y1, 0x66FFD36E);
        }

        graphics.drawCenteredString(this.font, this.title, cx, 20, AstralThemeRenderer.GOLD_ACCENT);

        statusBtn.render(graphics, this.font, mouseX, mouseY);
        skillTreeBtn.render(graphics, this.font, mouseX, mouseY);
        guideBtn.render(graphics, this.font, mouseX, mouseY);
        closeBtn.render(graphics, this.font, mouseX, mouseY);

        graphics.pose().popPose();
    }
}
