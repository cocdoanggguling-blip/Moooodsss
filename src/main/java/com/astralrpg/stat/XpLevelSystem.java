package com.astralrpg.stat;

import com.astralrpg.Balance;
import com.astralrpg.advancement.AstralAdvancements;
import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.moblevel.MobLevelHandler;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.LevelUpNotifyPacket;
import com.astralrpg.network.SyncManaPacket;
import com.astralrpg.network.SyncPlayerDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

public final class XpLevelSystem {
    private XpLevelSystem() {
    }

    public static long xpToNextLevel(int currentLevel) {
        if (currentLevel >= Balance.MAX_LEVEL) {
            return 0L;
        }
        int safeLevel = Math.max(Balance.MIN_LEVEL, currentLevel);
        return Math.max(1L, Math.round(50.0 * Math.pow(safeLevel, 1.5)));
    }

    public static long calculateMobXp(LivingEntity victim, boolean fromSpawner) {
        if (victim == null || victim instanceof ArmorStand || victim instanceof Player) {
            return 0L;
        }
        double baseMaxHealth = Math.max(1.0, victim.getMaxHealth());
        double xp = baseMaxHealth;
        if (victim.getType().getCategory() == MobCategory.MONSTER) {
            xp *= Balance.HOSTILE_XP_MULTIPLIER;
        }
        xp *= MobLevelHandler.getXpMultiplier(victim);
        if (fromSpawner) {
            xp *= Balance.SPAWNER_XP_MULTIPLIER;
        }
        long rounded = Math.round(xp);
        return Math.max(1L, Math.min(Balance.MAX_MOB_XP, rounded));
    }

    public static void awardXp(ServerPlayer player, long amount) {
        if (player == null || amount <= 0L) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            if (data.getLevel() >= Balance.MAX_LEVEL) {
                data.setLevel(Balance.MAX_LEVEL);
                data.setXp(0L);
                StatAttributeHandler.applyModifiers(player, data);
                syncFullData(player, data);
                AstralAdvancements.evaluateProgress(player, data);
                return;
            }

            long totalXp = data.getXp() + amount;
            int leveledUpCount = 0;

            while (data.getLevel() < Balance.MAX_LEVEL) {
                long needed = xpToNextLevel(data.getLevel());
                if (totalXp < needed) {
                    break;
                }
                totalXp -= needed;
                int nextLevel = data.getLevel() + 1;
                data.setLevel(nextLevel);
                data.addStatPoints(Balance.STAT_POINTS_PER_LEVEL);
                if (nextLevel % 2 == 0) {
                    data.addSkillPoints(Balance.SKILL_POINTS_PER_EVEN_LEVEL);
                }
                leveledUpCount++;
            }

            if (data.getLevel() >= Balance.MAX_LEVEL) {
                data.setLevel(Balance.MAX_LEVEL);
                totalXp = 0L;
            }

            data.setXp(totalXp);
            StatAttributeHandler.applyModifiers(player, data);

            if (leveledUpCount > 0) {
                applyLevelUpEffects(player, data);
            }

            syncFullData(player, data);
            AstralAdvancements.evaluateProgress(player, data);
        });
    }

    public static void setLevel(ServerPlayer player, int targetLevel) {
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            int clamped = Math.max(Balance.MIN_LEVEL, Math.min(Balance.MAX_LEVEL, targetLevel));
            data.setLevel(clamped);
            data.setXp(0L);
            StatAttributeHandler.applyModifiers(player, data);
            applyLevelUpEffects(player, data);
            syncFullData(player, data);
            AstralAdvancements.evaluateProgress(player, data);
        });
    }

    private static void applyLevelUpEffects(ServerPlayer player, PlayerAstralData data) {
        data.setMana(StatCalculator.getMaxMana(data));
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        AstralNetwork.sendToPlayer(new LevelUpNotifyPacket(data.getLevel()), player);
        AstralNetwork.sendToPlayer(new SyncManaPacket(data.getMana()), player);
        data.markManaSynced(player.level().getGameTime());
    }

    public static void syncFullData(ServerPlayer player, PlayerAstralData data) {
        AstralNetwork.sendToPlayer(new SyncPlayerDataPacket(data.saveNBT()), player);
        AstralNetwork.sendToPlayer(new SyncManaPacket(data.getMana()), player);
        data.markManaSynced(player.level().getGameTime());
    }
}
