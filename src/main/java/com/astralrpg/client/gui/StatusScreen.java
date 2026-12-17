package com.astralrpg.client.gui;

import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.client.input.AstralKeybinds;
import com.astralrpg.moblevel.DifficultyStageSystem;
import com.astralrpg.network.AllocateStatsPacket;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.stat.XpLevelSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class StatusScreen extends Screen {
    private static final String[] STAT_KEYS = {
        "stat.astralrpg.strength",
        "stat.astralrpg.agility",
        "stat.astralrpg.vitality",
        "stat.astralrpg.arcana",
        "stat.astralrpg.luck"
    };

    private final long openedAtMs;
    private boolean closing = false;
    private long closeStartedAtMs = 0L;

    private final int[] pendingAdd = new int[5];
    private int availablePointsCache = 0;

    private float modelYaw = 25.0f;
    private boolean draggingModel = false;
    private double lastMouseX;
    private double lastMouseY;

    private float bgDragX = 0.0f;
    private float bgDragY = 0.0f;
    private boolean draggingBg = false;

    private final AstralButton[] plusButtons = new AstralButton[5];
    private AstralButton confirmBtn;
    private AstralButton cancelBtn;
    private AstralButton closeBtn;

    public StatusScreen() {
        super(Component.translatable("screen.astralrpg.status"));
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int[] getCurrentStats() {
        int[] stats = new int[5];
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                stats[0] = data.getStrength();
                stats[1] = data.getAgility();
                stats[2] = data.getVitality();
                stats[3] = data.getArcana();
                stats[4] = data.getLuck();
                availablePointsCache = data.getStatPoints();
            });
        }
        return stats;
    }

    private int getRemainingPendingPoints() {
        int used = pendingAdd[0] + pendingAdd[1] + pendingAdd[2] + pendingAdd[3] + pendingAdd[4];
        return Math.max(0, availablePointsCache - used);
    }

    @Override
    protected void init() {
        getCurrentStats();

        int rightX = Math.max(this.width / 2 + 12, this.width - Math.min(230, this.width / 2 - 16) - 16);
        int startY = 48;
        int rowHeight = Math.max(24, Math.min(28, (this.height - 110) / 5));

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            int by = startY + (i * rowHeight);
            plusButtons[i] = new AstralButton(
                rightX + 178,
                by,
                22,
                20,
                Component.literal("+"),
                AstralThemeRenderer.GOLD_ACCENT,
                () -> {
                    int[] cur = getCurrentStats();
                    if (getRemainingPendingPoints() > 0 && cur[idx] + pendingAdd[idx] < Balance.MAX_STAT_POINTS) {
                        pendingAdd[idx]++;
                    }
                }
            );
        }

        int actionY = this.height - 34;
        confirmBtn = new AstralButton(
            rightX,
            actionY,
            78,
            22,
            Component.translatable("ui.astralrpg.confirm"),
            AstralThemeRenderer.PAUS_COLOR,
            () -> {
                if (pendingAdd[0] + pendingAdd[1] + pendingAdd[2] + pendingAdd[3] + pendingAdd[4] > 0) {
                    AstralNetwork.sendToServer(new AllocateStatsPacket(
                        pendingAdd[0], pendingAdd[1], pendingAdd[2], pendingAdd[3], pendingAdd[4]
                    ));
                    for (int i = 0; i < 5; i++) {
                        pendingAdd[i] = 0;
                    }
                }
            }
        );

        cancelBtn = new AstralButton(
            rightX + 84,
            actionY,
            66,
            22,
            Component.translatable("ui.astralrpg.cancel"),
            AstralThemeRenderer.NAGA_COLOR,
            () -> {
                for (int i = 0; i < 5; i++) {
                    pendingAdd[i] = 0;
                }
            }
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
        if (confirmBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (cancelBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        for (AstralButton plus : plusButtons) {
            if (plus.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }

        int modelCenterX = this.width / 4 + 16;
        int modelCenterY = this.height / 2 + 8;
        if (Math.abs(mouseX - modelCenterX) <= 45 && Math.abs(mouseY - modelCenterY) <= 65) {
            draggingModel = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }

        draggingBg = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button != 0) {
            return false;
        }
        if (draggingModel) {
            modelYaw += (float) ((mouseX - lastMouseX) * 1.6);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        if (draggingBg) {
            bgDragX = Mth.clamp(bgDragX + (float) (mouseX - lastMouseX), -40.0f, 40.0f);
            bgDragY = Mth.clamp(bgDragY + (float) (mouseY - lastMouseY), -40.0f, 40.0f);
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
        draggingModel = false;
        draggingBg = false;

        if (closeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (confirmBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (cancelBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        for (AstralButton plus : plusButtons) {
            if (plus.mouseReleased(mouseX, mouseY, button)) {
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
        float rawT = closing
            ? 1.0f - AstralThemeRenderer.easeOutCubic((now - closeStartedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS)
            : AstralThemeRenderer.easeOutCubic((now - openedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS);

        AstralThemeRenderer.renderNightSkyParallax(graphics, this.width, this.height, now - openedAtMs, bgDragX, bgDragY);

        PlayerAstralData data = null;
        if (this.minecraft != null && this.minecraft.player != null) {
            data = this.minecraft.player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).orElse(null);
        }

        int level = data != null ? data.getLevel() : Balance.MIN_LEVEL;
        long xp = data != null ? data.getXp() : 0L;
        long neededXp = XpLevelSystem.xpToNextLevel(level);
        int[] baseStats = getCurrentStats();
        int remPoints = getRemainingPendingPoints();
        int totalPending = pendingAdd[0] + pendingAdd[1] + pendingAdd[2] + pendingAdd[3] + pendingAdd[4];

        long dayTime = (this.minecraft != null && this.minecraft.level != null) ? this.minecraft.level.getDayTime() : 0L;
        long curDay = DifficultyStageSystem.getCurrentDay(dayTime);
        DifficultyStageSystem.StageInfo stageInfo = DifficultyStageSystem.getStageInfoForDay(curDay);
        float stageProg = stageInfo.progressOnDay(curDay);

        graphics.pose().pushPose();
        float scale = 0.94f + (0.06f * rawT);
        graphics.pose().translate(this.width / 2.0f, this.height / 2.0f, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-this.width / 2.0f, -this.height / 2.0f, 0.0f);

        graphics.drawString(this.font, this.title, 18, 18, AstralThemeRenderer.GOLD_ACCENT, false);
        Component lvlText = Component.translatable("ui.astralrpg.status.level", level);
        graphics.drawString(this.font, lvlText, 18, 32, AstralThemeRenderer.TEXT_PRIMARY, false);

        int barX = 18;
        int barY = 44;
        int barW = Math.min(170, this.width / 3);
        int barH = 8;
        AstralThemeRenderer.drawPanel(graphics, barX, barY, barW, barH, AstralThemeRenderer.PANEL_BORDER);
        if (neededXp > 0L) {
            float ratio = Math.max(0.0f, Math.min(1.0f, (float) xp / (float) neededXp));
            int fillW = Math.round((barW - 2) * ratio);
            graphics.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1, AstralThemeRenderer.PAUS_COLOR);
        } else {
            graphics.fill(barX + 1, barY + 1, barX + barW - 1, barY + barH - 1, AstralThemeRenderer.GOLD_ACCENT);
        }
        graphics.drawString(this.font, Component.literal("XP: " + xp + "/" + (neededXp > 0L ? neededXp : "MAX")), barX, barY + 11, AstralThemeRenderer.TEXT_MUTED, false);

        int stageY = barY + 23;
        graphics.drawString(this.font, Component.translatable("ui.astralrpg.stage.label", stageInfo.stage(), curDay), barX, stageY, AstralThemeRenderer.GOLD_ACCENT, false);
        int stageBarY = stageY + 11;
        AstralThemeRenderer.drawPanel(graphics, barX, stageBarY, barW, 7, AstralThemeRenderer.PANEL_BORDER);
        int stageFillW = Math.round((barW - 2) * stageProg);
        if (stageFillW > 0) {
            graphics.fill(barX + 1, stageBarY + 1, barX + 1 + stageFillW, stageBarY + 6, AstralThemeRenderer.NAGA_COLOR);
        }

        int pentCenterX = Math.max(92, this.width / 4 + 12);
        int pentCenterY = Math.min(this.height - 56, this.height / 2 + 34);
        int pentRadius = Math.max(24, Math.min(42, Math.min(this.width, this.height) / 7));
        renderPentagonRadar(graphics, pentCenterX, pentCenterY, pentRadius, baseStats, pendingAdd);

        if (this.minecraft != null && this.minecraft.player != null) {
            int modelX = pentCenterX;
            int modelY = pentCenterY - pentRadius - 8;
            int modelScale = Math.max(16, Math.min(24, this.height / 11));
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics,
                modelX,
                modelY,
                modelScale,
                modelX - (int) (Math.sin(Math.toRadians(modelYaw)) * 40.0),
                modelY - 20,
                this.minecraft.player
            );
        }

        int rightX = Math.max(this.width / 2 + 12, this.width - Math.min(230, this.width / 2 - 16) - 16);
        graphics.drawString(
            this.font,
            Component.translatable("ui.astralrpg.status.points", remPoints),
            rightX,
            32,
            AstralThemeRenderer.GOLD_ACCENT,
            false
        );

        int startY = 48;
        int rowHeight = Math.max(24, Math.min(28, (this.height - 110) / 5));
        for (int i = 0; i < 5; i++) {
            int ry = startY + (i * rowHeight);
            int oldVal = baseStats[i];
            int newVal = oldVal + pendingAdd[i];
            Component statName = Component.translatable(STAT_KEYS[i]);
            Component valPreview = pendingAdd[i] > 0
                ? Component.literal(oldVal + " -> " + newVal)
                : Component.literal(String.valueOf(oldVal));

            graphics.drawString(this.font, statName, rightX, ry + 6, AstralThemeRenderer.TEXT_PRIMARY, false);
            graphics.drawString(
                this.font,
                valPreview,
                rightX + 106,
                ry + 6,
                pendingAdd[i] > 0 ? AstralThemeRenderer.GOLD_ACCENT : AstralThemeRenderer.TEXT_MUTED,
                false
            );

            plusButtons[i].setBounds(rightX + 178, ry, 22, 20);
            plusButtons[i].setEnabled(remPoints > 0 && newVal < Balance.MAX_STAT_POINTS);
            plusButtons[i].render(graphics, this.font, mouseX, mouseY);
        }

        int actionY = this.height - 34;
        confirmBtn.setBounds(rightX, actionY, 78, 22);
        cancelBtn.setBounds(rightX + 84, actionY, 66, 22);
        confirmBtn.setEnabled(totalPending > 0);
        cancelBtn.setEnabled(totalPending > 0);
        confirmBtn.render(graphics, this.font, mouseX, mouseY);
        cancelBtn.render(graphics, this.font, mouseX, mouseY);

        closeBtn.setBounds(this.width - 78, 14, 64, 20);
        closeBtn.render(graphics, this.font, mouseX, mouseY);

        graphics.pose().popPose();
    }

    private void renderPentagonRadar(GuiGraphics graphics, int cx, int cy, int radius, int[] baseStats, int[] pending) {
        int[] pxOuter = new int[5];
        int[] pyOuter = new int[5];
        int[] pxVal = new int[5];
        int[] pyVal = new int[5];

        for (int i = 0; i < 5; i++) {
            double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i) / 5.0;
            pxOuter[i] = cx + (int) Math.round(Math.cos(angle) * radius);
            pyOuter[i] = cy + (int) Math.round(Math.sin(angle) * radius);
            AstralThemeRenderer.drawLine(graphics, cx, cy, pxOuter[i], pyOuter[i], 0x44E8EEFF);

            float ratio = Math.max(0.12f, Math.min(1.0f, (baseStats[i] + pending[i]) / (float) Balance.MAX_STAT_POINTS));
            pxVal[i] = cx + (int) Math.round(Math.cos(angle) * radius * ratio);
            pyVal[i] = cy + (int) Math.round(Math.sin(angle) * radius * ratio);
        }

        for (int i = 0; i < 5; i++) {
            int next = (i + 1) % 5;
            AstralThemeRenderer.drawLine(graphics, pxOuter[i], pyOuter[i], pxOuter[next], pyOuter[next], 0x77FFD36E);
            AstralThemeRenderer.drawLine(graphics, pxVal[i], pyVal[i], pxVal[next], pyVal[next], AstralThemeRenderer.PAUS_COLOR);
        }
    }
}
