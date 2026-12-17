package com.astralrpg.client.gui;

import com.astralrpg.client.input.AstralKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class GuideBookScreen extends Screen {
    private static final int TOTAL_TABS = 4;

    private final long openedAtMs;
    private boolean closing = false;
    private long closeStartedAtMs = 0L;

    private int activeTab = 0;
    private float dragOffsetX = 0.0f;
    private float dragOffsetY = 0.0f;
    private double lastMouseX;
    private double lastMouseY;
    private boolean draggingBg = false;

    private final AstralButton[] tabButtons = new AstralButton[TOTAL_TABS];
    private AstralButton prevTabBtn;
    private AstralButton nextTabBtn;
    private AstralButton closeBtn;

    public GuideBookScreen() {
        super(Component.translatable("screen.astralrpg.guide"));
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        String[] tabKeys = {
            "ui.astralrpg.guide.tab.stats",
            "ui.astralrpg.guide.tab.skills",
            "ui.astralrpg.guide.tab.crater",
            "ui.astralrpg.guide.tab.stages"
        };
        int[] tabColors = {
            AstralThemeRenderer.GOLD_ACCENT,
            AstralThemeRenderer.NAGA_COLOR,
            AstralThemeRenderer.PAUS_COLOR,
            AstralThemeRenderer.SERIGALA_COLOR
        };

        int startX = 18;
        int tabY = 38;
        int tabW = Math.max(54, Math.min(82, (this.width - 56) / TOTAL_TABS));

        for (int i = 0; i < TOTAL_TABS; i++) {
            final int idx = i;
            tabButtons[i] = new AstralButton(
                startX + i * (tabW + 4),
                tabY,
                tabW,
                20,
                Component.translatable(tabKeys[i]),
                tabColors[i],
                () -> activeTab = idx
            );
        }

        int navY = this.height - 34;
        prevTabBtn = new AstralButton(
            18,
            navY,
            64,
            22,
            Component.translatable("ui.astralrpg.guide.prev"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> activeTab = (activeTab - 1 + TOTAL_TABS) % TOTAL_TABS
        );

        nextTabBtn = new AstralButton(
            88,
            navY,
            64,
            22,
            Component.translatable("ui.astralrpg.guide.next"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> activeTab = (activeTab + 1) % TOTAL_TABS
        );

        closeBtn = new AstralButton(
            this.width - 78,
            14,
            64,
            20,
            Component.translatable("ui.astralrpg.close"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> {
                closing = true;
                closeStartedAtMs = System.currentTimeMillis();
            }
        );
    }

    @Override
    public void tick() {
        if (closing && System.currentTimeMillis() - closeStartedAtMs >= AstralThemeRenderer.TRANSITION_MS) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || AstralKeybinds.RADIAL_MENU.matches(keyCode, scanCode)) {
            closing = true;
            closeStartedAtMs = System.currentTimeMillis();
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
        if (prevTabBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (nextTabBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        for (AstralButton btn : tabButtons) {
            if (btn.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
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
        if (prevTabBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (nextTabBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        for (AstralButton btn : tabButtons) {
            if (btn.mouseReleased(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        float t = closing
            ? 1.0f - AstralThemeRenderer.easeOutCubic((now - closeStartedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS)
            : AstralThemeRenderer.easeOutCubic((now - openedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS);

        AstralThemeRenderer.renderNightSkyParallax(graphics, this.width, this.height, now - openedAtMs, dragOffsetX, dragOffsetY);

        graphics.pose().pushPose();
        float scale = 0.94f + (0.06f * t);
        graphics.pose().translate(this.width / 2.0f, this.height / 2.0f, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-this.width / 2.0f, -this.height / 2.0f, 0.0f);

        graphics.drawString(this.font, this.title, 18, 16, AstralThemeRenderer.GOLD_ACCENT, false);

        int tabW = Math.max(54, Math.min(82, (this.width - 56) / TOTAL_TABS));
        for (int i = 0; i < TOTAL_TABS; i++) {
            tabButtons[i].setBounds(18 + i * (tabW + 4), 38, tabW, 20);
            tabButtons[i].render(graphics, this.font, mouseX, mouseY);
        }

        int boxX = 18;
        int boxY = 64;
        int boxW = Math.max(160, this.width - 36);
        int boxH = Math.max(90, this.height - 108);
        AstralThemeRenderer.drawPanel(graphics, boxX, boxY, boxW, boxH, AstralThemeRenderer.PANEL_BORDER);

        String bodyKey = switch (activeTab) {
            case 0 -> "ui.astralrpg.guide.body.stats";
            case 1 -> "ui.astralrpg.guide.body.skills";
            case 2 -> "ui.astralrpg.guide.body.crater";
            default -> "ui.astralrpg.guide.body.stages";
        };
        graphics.drawWordWrap(this.font, Component.translatable(bodyKey), boxX + 10, boxY + 10, boxW - 20, AstralThemeRenderer.TEXT_PRIMARY);

        prevTabBtn.setBounds(18, this.height - 34, 64, 22);
        nextTabBtn.setBounds(88, this.height - 34, 64, 22);
        prevTabBtn.render(graphics, this.font, mouseX, mouseY);
        nextTabBtn.render(graphics, this.font, mouseX, mouseY);

        closeBtn.setBounds(this.width - 78, 14, 64, 20);
        closeBtn.render(graphics, this.font, mouseX, mouseY);

        graphics.pose().popPose();
    }
}
