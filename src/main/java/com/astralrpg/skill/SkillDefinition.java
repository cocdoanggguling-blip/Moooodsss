package com.astralrpg.skill;

public record SkillDefinition(
    String id,
    SkillConstellation constellation,
    int tier,
    String prerequisiteId,
    boolean active,
    double manaCost,
    int[] cooldownSeconds,
    double baseMagicDamage,
    double arcanaScaling
) {
}
