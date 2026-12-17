package com.astralrpg.client.hud;

import com.astralrpg.AstralRPG;
import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.client.gui.AstralThemeRenderer;
import com.astralrpg.skill.SkillDefinition;
import com.astralrpg.skill.SkillRegistry;
import com.astralrpg.stat.StatCalculator;
import com.astralrpg.stat.XpLevelSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class AstralHudOverlay {
    public static final IGuiOverlay HUD_OVERLAY = AstralHudOverlay::renderHud;

    private AstralHudOverlay() {
    }

    public static void renderHud(net.minecraftforge.client.gui.overlay.ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !(mc.getCameraEntity() instanceof Player player)) {
            return;
        }

        boolean isCreativeOrSpec = player.isCreative() || player.isSpectator();
        PlayerAstralData data = player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).orElse(null);

        int cx = screenWidth / 2;
        int bottomY = screenHeight - 40;

        if (!isCreativeOrSpec) {
            float hp = player.getHealth();
            float maxHp = Math.max(1.0f, player.getMaxHealth());
            float absorb = player.getAbsorptionAmount();
            int food = player.getFoodData().getFoodLevel();
            int armor = player.getArmorValue();

            int hpColor = player.hasEffect(MobEffects.POISON)
                ? 0xFF78C850
                : (player.hasEffect(MobEffects.WITHER)
                    ? 0xFF4B3B5A
                    : (player.getTicksFrozen() > 0 ? 0xFF7CE8FF : AstralThemeRenderer.NAGA_COLOR));

            drawArcGauge(graphics, cx - 56, bottomY - 4, 16, Math.min(1.0f, hp / maxHp), hpColor);
            if (absorb > 0.0f) {
                drawArcGauge(graphics, cx - 56, bottomY - 4, 19, Math.min(1.0f, absorb / maxHp), AstralThemeRenderer.GOLD_ACCENT);
            }

            drawArcGauge(graphics, cx + 56, bottomY - 4, 16, Math.min(1.0f, food / 20.0f), 0xFFE69A45);
            drawArcGauge(graphics, cx + 78, bottomY - 4, 13, Math.min(1.0f, armor / 20.0f), AstralThemeRenderer.SERIGALA_COLOR);

            if (player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && player.getAirSupply() < player.getMaxAirSupply()) {
                float airRatio = Math.max(0.0f, player.getAirSupply() / (float) Math.max(1, player.getMaxAirSupply()));
                drawArcGauge(graphics, cx + 98, bottomY - 4, 11, airRatio, 0xFF9EE8FF);
            }

            if (player.getVehicle() instanceof LivingEntity mount) {
                float mountRatio = Math.max(0.0f, Math.min(1.0f, mount.getHealth() / Math.max(1.0f, mount.getMaxHealth())));
                drawArcGauge(graphics, cx - 78, bottomY - 4, 13, mountRatio, 0xFF9AD66B);
            }
        }

        double curMana = data != null ? data.getMana() : Balance.BASE_MANA;
        double maxMana = data != null ? Math.max(1.0, StatCalculator.getMaxMana(data)) : Balance.BASE_MANA;
        drawArcGauge(graphics, cx - 34, bottomY - 4, 13, (float) Math.max(0.0, Math.min(1.0, curMana / maxMana)), AstralThemeRenderer.PAUS_COLOR);

        int rpgLevel = data != null ? data.getLevel() : Balance.MIN_LEVEL;
        long rpgXp = data != null ? data.getXp() : 0L;
        long neededXp = XpLevelSystem.xpToNextLevel(rpgLevel);
        float xpRatio = neededXp > 0L ? Math.max(0.0f, Math.min(1.0f, (float) rpgXp / (float) neededXp)) : 1.0f;
        drawArcGauge(graphics, cx, bottomY - 6, 15, xpRatio, AstralThemeRenderer.GOLD_ACCENT);

        String lvlStr = String.valueOf(rpgLevel);
        graphics.drawString(mc.font, lvlStr, cx - mc.font.width(lvlStr) / 2, bottomY - 10, AstralThemeRenderer.TEXT_PRIMARY, true);

        if (player.experienceLevel > 0) {
            Component enchantLvl = Component.literal(String.valueOf(player.experienceLevel));
            graphics.drawString(mc.font, enchantLvl, cx - mc.font.width(enchantLvl) / 2, bottomY - 28, 0xFF80FF20, true);
        }

        String[] slots = data != null ? data.getEquippedSkills() : new String[Balance.ACTIVE_SKILL_SLOTS];
        int[] cdTicks = data != null ? data.getSkillCooldownTicks() : new int[Balance.ACTIVE_SKILL_SLOTS];
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            int sx = screenWidth - 82 + (i * 25);
            int sy = screenHeight - 28;
            String sid = i < slots.length ? slots[i] : "";
            SkillDefinition def = SkillRegistry.byId(sid);
            int cd = i < cdTicks.length ? cdTicks[i] : 0;
            boolean lowMana = def != null && curMana < def.manaCost();

            int boxFill = (cd > 0 || lowMana) ? 0xAA101320 : 0xCC161E38;
            int borderCol = def != null ? def.constellation().getColorRgb() | 0xFF000000 : 0x669AA7C7;
            graphics.fill(sx, sy, sx + 20, sy + 20, boxFill);
            graphics.hLine(sx, sx + 19, sy, borderCol);
            graphics.hLine(sx, sx + 19, sy + 19, borderCol);
            graphics.vLine(sx, sy, sy + 19, borderCol);
            graphics.vLine(sx + 19, sy, sy + 19, borderCol);

            String tag = def != null ? def.id().substring(0, 1).toUpperCase() : "-";
            graphics.drawString(mc.font, tag, sx + 7, sy + 6, AstralThemeRenderer.TEXT_PRIMARY, false);

            if (cd > 0) {
                String cdLabel = String.valueOf(Math.max(1, (cd + 19) / 20));
                graphics.drawString(mc.font, cdLabel, sx + 6, sy + 6, AstralThemeRenderer.GOLD_ACCENT, true);
            }
        }
    }

    private static void drawArcGauge(GuiGraphics graphics, int cx, int cy, int radius, float ratio, int color) {
        int totalSegments = 20;
        int activeSegments = Math.round(totalSegments * Math.max(0.0f, Math.min(1.0f, ratio)));
        double startAngle = Math.PI * 0.75;
        double sweep = Math.PI * 1.5;

        for (int i = 0; i < totalSegments; i++) {
            double t0 = (double) i / totalSegments;
            double t1 = (double) (i + 1) / totalSegments;
            double a0 = startAngle + sweep * t0;
            double a1 = startAngle + sweep * t1;
            int x0 = cx + (int) Math.round(Math.cos(a0) * radius);
            int y0 = cy + (int) Math.round(Math.sin(a0) * radius);
            int x1 = cx + (int) Math.round(Math.cos(a1) * radius);
            int y1 = cy + (int) Math.round(Math.sin(a1) * radius);
            int col = i < activeSegments ? color : 0x336E7A99;
            AstralThemeRenderer.drawLine(graphics, x0, y0, x1, y1, col);
        }
    }

    @Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModOverlayEvents {
        private ModOverlayEvents() {
        }

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "astral_hud", HUD_OVERLAY);
        }
    }

    @Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeOverlayEvents {
        private ForgeOverlayEvents() {
        }

        @SubscribeEvent
        public static void onRenderOverlayPre(RenderGuiOverlayEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui) {
                return;
            }
            if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()
                || event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type()
                || event.getOverlay() == VanillaGuiOverlay.ARMOR_LEVEL.type()
                || event.getOverlay() == VanillaGuiOverlay.EXPERIENCE_BAR.type()) {
                event.setCanceled(true);
            }
        }
    }
}
