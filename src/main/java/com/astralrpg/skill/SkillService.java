package com.astralrpg.skill;

import com.astralrpg.Balance;
import com.astralrpg.advancement.AstralAdvancements;
import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.SkillCooldownSyncPacket;
import com.astralrpg.stat.StatAttributeHandler;
import com.astralrpg.stat.StatCalculator;
import com.astralrpg.stat.XpLevelSystem;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SkillService {
    private SkillService() {
    }

    public static int getRank(PlayerAstralData data, String skillId) {
        if (data == null || skillId == null || skillId.isEmpty()) {
            return 0;
        }
        CompoundTag unlocked = data.getUnlockedSkills();
        return Math.max(0, Math.min(Balance.MAX_SKILL_RANK, unlocked.getInt(skillId)));
    }

    public static boolean unlockOrUpgrade(ServerPlayer player, String skillId, boolean notifyPlayer) {
        SkillDefinition def = SkillRegistry.byId(skillId);
        if (def == null) {
            if (notifyPlayer) {
                player.sendSystemMessage(Component.translatable("command.astralrpg.skill.unknown", skillId));
            }
            return false;
        }

        final boolean[] success = {false};
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            int currentRank = getRank(data, skillId);
            if (currentRank >= Balance.MAX_SKILL_RANK) {
                return;
            }
            if (def.prerequisiteId() != null && getRank(data, def.prerequisiteId()) < 1) {
                return;
            }
            if (data.getSkillPoints() <= 0) {
                return;
            }

            int nextRank = currentRank + 1;
            data.addSkillPoints(-1);
            data.getUnlockedSkills().putInt(skillId, nextRank);
            StatAttributeHandler.applyModifiers(player, data);
            XpLevelSystem.syncFullData(player, data);
            AstralAdvancements.grant(player, AstralAdvancements.FIRST_SKILL);
            AstralAdvancements.evaluateProgress(player, data);

            if (notifyPlayer) {
                player.sendSystemMessage(Component.translatable(
                    "command.astralrpg.unlock.success",
                    player.getName().getString(),
                    skillId,
                    nextRank
                ));
            }
            success[0] = true;
        });
        return success[0];
    }

    public static boolean equipSkill(ServerPlayer player, int slotIndex, String skillId) {
        if (slotIndex < 0 || slotIndex >= Balance.ACTIVE_SKILL_SLOTS) {
            return false;
        }
        final boolean[] success = {false};
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            if (skillId == null || skillId.isEmpty()) {
                String[] slots = data.getEquippedSkills();
                slots[slotIndex] = "";
                data.setEquippedSkills(slots);
                XpLevelSystem.syncFullData(player, data);
                success[0] = true;
                return;
            }

            SkillDefinition def = SkillRegistry.byId(skillId);
            if (def == null || !def.active() || getRank(data, skillId) < 1) {
                return;
            }

            String[] slots = data.getEquippedSkills();
            for (int i = 0; i < slots.length; i++) {
                if (i != slotIndex && skillId.equals(slots[i])) {
                    slots[i] = "";
                }
            }
            slots[slotIndex] = skillId;
            data.setEquippedSkills(slots);
            XpLevelSystem.syncFullData(player, data);
            success[0] = true;
        });
        return success[0];
    }

    public static void tickCooldowns(ServerPlayer player, PlayerAstralData data) {
        int[] cds = data.getSkillCooldownTicks();
        boolean changed = false;
        for (int i = 0; i < cds.length; i++) {
            if (cds[i] > 0) {
                cds[i] = Math.max(0, cds[i] - 1);
                changed = true;
            }
        }
        if (changed) {
            data.setSkillCooldownTicks(cds);
            if (player.level().getGameTime() % 10L == 0L) {
                syncCooldowns(player, data);
            }
        }
    }

    public static void syncCooldowns(ServerPlayer player, PlayerAstralData data) {
        AstralNetwork.sendToPlayer(new SkillCooldownSyncPacket(data.getSkillCooldownTicks()), player);
    }

    public static void activateSlot(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= Balance.ACTIVE_SKILL_SLOTS) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            String[] slots = data.getEquippedSkills();
            String skillId = slots[slotIndex];
            if (skillId == null || skillId.isEmpty()) {
                return;
            }
            SkillDefinition def = SkillRegistry.byId(skillId);
            int rank = getRank(data, skillId);
            if (def == null || !def.active() || rank < 1) {
                return;
            }

            int[] cds = data.getSkillCooldownTicks();
            if (cds[slotIndex] > 0) {
                int secLeft = Math.max(1, (cds[slotIndex] + 19) / 20);
                player.displayClientMessage(Component.translatable("message.astralrpg.skill_cooldown", secLeft), true);
                return;
            }

            if (data.getMana() < def.manaCost()) {
                player.displayClientMessage(Component.translatable("message.astralrpg.mana_insufficient"), true);
                return;
            }

            data.addMana(-def.manaCost());
            int cdSec = rank < def.cooldownSeconds().length ? def.cooldownSeconds()[rank] : def.cooldownSeconds()[1];
            cds[slotIndex] = Math.max(0, cdSec * 20);
            data.setSkillCooldownTicks(cds);

            executeActiveEffect(player, data, def, rank);

            XpLevelSystem.syncFullData(player, data);
            syncCooldowns(player, data);
        });
    }

    private static void executeActiveEffect(ServerPlayer player, PlayerAstralData data, SkillDefinition def, int rank) {
        double magicDmg = StatCalculator.getMagicDamage(data, def.baseMagicDamage(), def.arcanaScaling(), rank);
        switch (def.id()) {
            case "naga_3" -> {
                AABB box = player.getBoundingBox().inflate(3.5);
                List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().playerAttack(player), (float) (4.0 + rank * 2.0));
                    target.knockback(0.7, player.getX() - target.getX(), player.getZ() - target.getZ());
                }
            }
            case "naga_5" -> {
                AABB box = player.getBoundingBox().inflate(4.5);
                List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && e instanceof Enemy);
                for (LivingEntity target : targets) {
                    target.setSecondsOnFire(3 + rank);
                    target.hurt(player.damageSources().magic(), (float) magicDmg);
                }
            }
            case "serigala_3" -> {
                Vec3 look = player.getLookAngle().normalize();
                player.push(look.x * (1.2 + rank * 0.2), 0.45, look.z * (1.2 + rank * 0.2));
                player.hurtMarked = true;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40 + rank * 20, 1));
            }
            case "serigala_5" -> {
                AABB box = player.getBoundingBox().inflate(3.5);
                List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && e instanceof Enemy);
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().playerAttack(player), (float) (3.0 + rank * 2.5 + magicDmg * 0.5));
                }
            }
            case "paus_3" -> {
                float healAmt = (float) (4.0 + rank * 2.5 + data.getArcana() * 0.25);
                player.heal(healAmt);
            }
            case "paus_5" -> {
                AABB box = player.getBoundingBox().inflate(5.0);
                List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && e instanceof Enemy);
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().magic(), (float) magicDmg);
                }
            }
            default -> {
            }
        }
    }
}
