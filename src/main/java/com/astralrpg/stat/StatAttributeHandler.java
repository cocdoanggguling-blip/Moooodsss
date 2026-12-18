package com.astralrpg.stat;

import com.astralrpg.capability.PlayerAstralData;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class StatAttributeHandler {
    private static final UUID HP_MOD_UUID = UUID.fromString("a11b22c3-44d5-46e7-88f9-001122334401");
    private static final UUID DMG_MOD_UUID = UUID.fromString("a11b22c3-44d5-46e7-88f9-001122334402");
    private static final UUID SPD_MOD_UUID = UUID.fromString("a11b22c3-44d5-46e7-88f9-001122334403");

    private StatAttributeHandler() {
    }

    public static void applyModifiers(Player player, PlayerAstralData data) {
        if (player == null || data == null) {
            return;
        }

        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            if (maxHp.getModifier(HP_MOD_UUID) != null) {
                maxHp.removeModifier(HP_MOD_UUID);
            }
            double bonusHp = Math.max(0, data.getVitality() - 1) * 2.0;
            if (bonusHp > 0.0) {
                maxHp.addTransientModifier(new AttributeModifier(
                    HP_MOD_UUID,
                    "astralrpg_vitality_hp",
                    bonusHp,
                    AttributeModifier.Operation.ADDITION
                ));
            }
        }

        AttributeInstance atkDmg = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkDmg != null) {
            if (atkDmg.getModifier(DMG_MOD_UUID) != null) {
                atkDmg.removeModifier(DMG_MOD_UUID);
            }
            double bonusDmg = Math.max(0, data.getStrength() - 1) * 0.5;
            if (bonusDmg > 0.0) {
                atkDmg.addTransientModifier(new AttributeModifier(
                    DMG_MOD_UUID,
                    "astralrpg_strength_dmg",
                    bonusDmg,
                    AttributeModifier.Operation.ADDITION
                ));
            }
        }

        AttributeInstance moveSpd = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveSpd != null) {
            if (moveSpd.getModifier(SPD_MOD_UUID) != null) {
                moveSpd.removeModifier(SPD_MOD_UUID);
            }
            double bonusSpd = Math.min(0.25, Math.max(0, data.getAgility() - 1) * 0.005);
            if (bonusSpd > 0.0) {
                moveSpd.addTransientModifier(new AttributeModifier(
                    SPD_MOD_UUID,
                    "astralrpg_agility_spd",
                    bonusSpd,
                    AttributeModifier.Operation.MULTIPLY_BASE
                ));
            }
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void tickManaRegen(ServerPlayer player, PlayerAstralData data) {
        if (player == null || data == null) {
            return;
        }
        double maxMana = StatCalculator.getMaxMana(data);
        if (data.getMana() < maxMana) {
            double regenPerTick = StatCalculator.getManaRegenPerSecond(data) / 20.0;
            data.addMana(regenPerTick);
        }
    }
}
