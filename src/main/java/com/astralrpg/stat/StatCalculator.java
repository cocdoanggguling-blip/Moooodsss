package com.astralrpg.stat;

import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralData;

public final class StatCalculator {
    private StatCalculator() {
    }

    public static double getMaxMana(PlayerAstralData data) {
        if (data == null) {
            return Balance.BASE_MANA;
        }
        return Balance.BASE_MANA + (data.getArcana() * Balance.MANA_PER_ARCANA);
    }

    public static double getMagicDamage(PlayerAstralData data, double baseMagicDamage, double arcanaScaling, int rank) {
        int arcana = data != null ? data.getArcana() : Balance.BASE_STAT;
        int safeRank = Math.max(1, rank);
        return baseMagicDamage + (safeRank - 1) * (baseMagicDamage * 0.25) + (arcana * arcanaScaling);
    }

    public static double getManaRegenPerSecond(PlayerAstralData data) {
        if (data == null) {
            return Balance.BASE_MANA_REGEN_PER_SEC;
        }
        return Balance.BASE_MANA_REGEN_PER_SEC + (data.getArcana() * Balance.MANA_REGEN_PER_ARCANA_PER_SEC);
    }
}
