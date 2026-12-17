package com.astralrpg.advancement;

import com.astralrpg.AstralRPG;
import com.astralrpg.capability.PlayerAstralData;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class AstralAdvancements {
    public static final ResourceLocation ROOT = new ResourceLocation(AstralRPG.MOD_ID, "root");
    public static final ResourceLocation FIRST_LEVEL = new ResourceLocation(AstralRPG.MOD_ID, "first_level");
    public static final ResourceLocation STAT_APPRENTICE = new ResourceLocation(AstralRPG.MOD_ID, "stat_apprentice");
    public static final ResourceLocation FIRST_SKILL = new ResourceLocation(AstralRPG.MOD_ID, "first_skill");
    public static final ResourceLocation CRATER_ALCHEMIST = new ResourceLocation(AstralRPG.MOD_ID, "crater_alchemist");
    public static final ResourceLocation STAGE_TWO = new ResourceLocation(AstralRPG.MOD_ID, "stage_two");
    public static final ResourceLocation LEVEL_TWENTY = new ResourceLocation(AstralRPG.MOD_ID, "level_twenty");

    private AstralAdvancements() {
    }

    public static void grant(ServerPlayer player, ResourceLocation advancementId) {
        if (player == null || advancementId == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Advancement adv = server.getAdvancements().getAdvancement(advancementId);
        if (adv == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(adv, criterion);
            }
        }
    }

    public static void evaluateProgress(ServerPlayer player, PlayerAstralData data) {
        if (player == null || data == null) {
            return;
        }
        if (data.hasReceivedStarterBook()) {
            grant(player, ROOT);
        }
        if (data.getLevel() >= 2) {
            grant(player, FIRST_LEVEL);
        }
        if (data.getLevel() >= 20) {
            grant(player, LEVEL_TWENTY);
        }
        int totalStats = data.getStrength() + data.getAgility() + data.getVitality() + data.getArcana() + data.getLuck();
        if (totalStats >= 10) {
            grant(player, STAT_APPRENTICE);
        }
        if (data.getHighestDifficultyStage() >= 2) {
            grant(player, STAGE_TWO);
        }
    }
}
