package com.astralrpg.client.gui;

import com.astralrpg.Balance;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.BrewCraterPotionPacket;
import com.astralrpg.potion.CraterBrewingService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class AstralCraterScreen extends Screen {
    private static final int[] POTION_LIQUID_COLORS = {
        0xFFFF526E,
        0xFF3FB8FF,
        0xFFEB4034,
        0xFF8CA5EB,
        0xFFC378FF
    };

    private final BlockPos craterPos;
    private final long openedAtMs;
    private boolean closing = false;
    private long closeStartedAtMs = 0L;

    private int selectedRecipeIndex = 0;
    private boolean holdingBrew = false;
    private long holdStartMs = 0L;
    private boolean sentBrewPacket = false;

    private AstralButton brewBtn;
    private AstralButton closeBtn;

    public AstralCraterScreen(BlockPos craterPos) {
        super(Component.translatable("screen.astralrpg.crater"));
        this.craterPos = craterPos;
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        int brewX = this.width / 2 - 48;
        int brewY = this.height - 62;
        brewBtn = new AstralButton(
            brewX,
            brewY,
            96,
            24,
            Component.translatable("ui.astralrpg.crater.brew_hold"),
            AstralThemeRenderer.PAUS_COLOR,
            () -> {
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

    private float getBrewProgress() {
        if (!holdingBrew) {
            return 0.0f;
        }
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - holdStartMs);
        long neededMs = Math.round(Balance.CRATER_BREW_SECONDS * 1000.0f);
        return Math.max(0.0f, Math.min(1.0f, elapsedMs / (float) neededMs));
    }

    @Override
    public void tick() {
        if (closing && System.currentTimeMillis() - closeStartedAtMs >= AstralThemeRenderer.TRANSITION_MS) {
            Minecraft.getInstance().setScreen(null);
            return;
        }

        if (holdingBrew && !sentBrewPacket) {
            float progress = getBrewProgress();
            if (progress >= 1.0f) {
                sentBrewPacket = true;
                holdingBrew = false;
                CraterBrewingService.PotionRecipe recipe = CraterBrewingService.RECIPES.get(selectedRecipeIndex);
                AstralNetwork.sendToServer(new BrewCraterPotionPacket(craterPos, recipe.id()));
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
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

        int brewX = this.width / 2 - 48;
        int brewY = this.height - 62;
        if (mouseX >= brewX && mouseX <= brewX + 96 && mouseY >= brewY && mouseY <= brewY + 24) {
            if (hasAllIngredientsClient(CraterBrewingService.RECIPES.get(selectedRecipeIndex))) {
                holdingBrew = true;
                holdStartMs = System.currentTimeMillis();
                sentBrewPacket = false;
            }
            return true;
        }

        int cx = this.width / 2;
        int cy = this.height / 2 - 8;
        int orbitR = Math.max(44, Math.min(68, Math.min(this.width, this.height) / 4));
        int count = CraterBrewingService.RECIPES.size();
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i) / count;
            int ox = cx + (int) Math.round(Math.cos(angle) * orbitR);
            int oy = cy + (int) Math.round(Math.sin(angle) * orbitR);
            if (Math.abs(mouseX - ox) <= 13 && Math.abs(mouseY - oy) <= 13) {
                selectedRecipeIndex = i;
                holdingBrew = false;
                sentBrewPacket = false;
                return true;
            }
        }

        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        if (closeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (holdingBrew && !sentBrewPacket) {
            holdingBrew = false;
            holdStartMs = 0L;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return false;
    }

    private int countItemClient(Item item) {
        Player player = this.minecraft != null ? this.minecraft.player : null;
        if (player == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private boolean hasAllIngredientsClient(CraterBrewingService.PotionRecipe recipe) {
        for (CraterBrewingService.IngredientReq req : recipe.ingredients()) {
            if (countItemClient(req.item()) < req.count()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        float t = closing
            ? 1.0f - AstralThemeRenderer.easeOutCubic((now - closeStartedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS)
            : AstralThemeRenderer.easeOutCubic((now - openedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS);

        AstralThemeRenderer.renderNightSkyParallax(graphics, this.width, this.height, now - openedAtMs, 0.0f, 0.0f);

        int cx = this.width / 2;
        int cy = this.height / 2 - 10;
        int bottleW = 28;
        int bottleH = 42;
        int bx = cx - bottleW / 2;
        int by = cy - bottleH / 2;

        CraterBrewingService.PotionRecipe recipe = CraterBrewingService.RECIPES.get(selectedRecipeIndex);
        boolean ready = hasAllIngredientsClient(recipe);
        float brewProgress = getBrewProgress();
        int liquidCol = (POTION_LIQUID_COLORS[selectedRecipeIndex % POTION_LIQUID_COLORS.length] & 0x00FFFFFF) | 0xCC000000;

        graphics.pose().pushPose();
        float scale = 0.94f + (0.06f * t);
        graphics.pose().translate(cx, cy, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-cx, -cy, 0.0f);

        graphics.drawCenteredString(this.font, this.title, cx, 16, AstralThemeRenderer.GOLD_ACCENT);

        AstralThemeRenderer.drawPanel(graphics, bx, by, bottleW, bottleH, AstralThemeRenderer.STAR_COLOR);
        float fillRatio = holdingBrew ? brewProgress : (ready ? 0.35f : 0.0f);
        int fillH = Math.round((bottleH - 4) * Math.max(0.0f, Math.min(1.0f, fillRatio)));
        if (fillH > 0) {
            graphics.fill(bx + 2, by + bottleH - 2 - fillH, bx + bottleW - 2, by + bottleH - 2, liquidCol);
        }

        int orbitR = Math.max(44, Math.min(68, Math.min(this.width, this.height) / 4));
        int count = CraterBrewingService.RECIPES.size();
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i) / count;
            int ox = cx + (int) Math.round(Math.cos(angle) * orbitR);
            int oy = cy + (int) Math.round(Math.sin(angle) * orbitR);
            boolean active = i == selectedRecipeIndex;
            int col = active ? AstralThemeRenderer.GOLD_ACCENT : AstralThemeRenderer.PAUS_COLOR;
            AstralThemeRenderer.drawPanel(graphics, ox - 11, oy - 11, 22, 22, col);
            String tag = String.valueOf(i + 1);
            graphics.drawString(this.font, tag, ox - 2, oy - 4, AstralThemeRenderer.TEXT_PRIMARY, false);
        }

        int ingX = 16;
        int ingY = 42;
        AstralThemeRenderer.drawPanel(graphics, ingX, ingY, Math.min(150, this.width / 3), 76, AstralThemeRenderer.PANEL_BORDER);
        graphics.drawString(this.font, Component.translatable("item.astralrpg." + recipe.id()), ingX + 6, ingY + 6, AstralThemeRenderer.GOLD_ACCENT, false);

        int lineY = ingY + 20;
        for (CraterBrewingService.IngredientReq req : recipe.ingredients()) {
            int have = countItemClient(req.item());
            boolean ok = have >= req.count();
            Component line = Component.literal(have + "/" + req.count() + " ").append(req.item().getDescription());
            graphics.drawString(this.font, line, ingX + 6, lineY, ok ? AstralThemeRenderer.PAUS_COLOR : AstralThemeRenderer.NAGA_COLOR, false);
            lineY += 12;
        }

        int brewX = cx - 48;
        int brewY = this.height - 62;
        brewBtn.setBounds(brewX, brewY, 96, 24);
        brewBtn.setEnabled(ready);
        brewBtn.render(graphics, this.font, mouseX, mouseY);

        if (holdingBrew) {
            int progW = Math.round(96 * brewProgress);
            graphics.fill(brewX, brewY + 26, brewX + progW, brewY + 30, AstralThemeRenderer.GOLD_ACCENT);
        }

        closeBtn.setBounds(this.width - 78, 14, 64, 20);
        closeBtn.render(graphics, this.font, mouseX, mouseY);

        graphics.pose().popPose();
    }
}
