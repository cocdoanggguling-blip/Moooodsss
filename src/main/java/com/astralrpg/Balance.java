package com.astralrpg;

public final class Balance {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 100;

    public static final int BASE_STAT = 1;
    public static final int MIN_STAT_POINTS = 1;
    public static final int MAX_STAT_POINTS = 999;

    public static final int STAT_POINTS_PER_LEVEL = 3;
    public static final int SKILL_POINTS_PER_EVEN_LEVEL = 1;

    public static final double BASE_MANA = 100.0;
    public static final double MANA_PER_ARCANA = 10.0;
    public static final double BASE_MANA_REGEN_PER_SEC = 2.0;
    public static final double MANA_REGEN_PER_ARCANA_PER_SEC = 0.25;
    public static final long MANA_SYNC_INTERVAL_TICKS = 20L;

    public static final int ACTIVE_SKILL_SLOTS = 3;
    public static final int MAX_SKILL_RANK = 5;

    public static final double HOSTILE_XP_MULTIPLIER = 1.5;
    public static final double SPAWNER_XP_MULTIPLIER = 0.25;
    public static final long MAX_MOB_XP = 10000L;

    public static final int MIN_MOB_LEVEL = 1;
    public static final int MAX_MOB_LEVEL = 30;
    public static final double DEFAULT_MOB_LEVEL_MULTIPLIER = 1.0;
    public static final double MOB_XP_PER_LEVEL = 0.1;
    public static final double MOB_HP_PER_LEVEL = 0.1;
    public static final double MOB_DAMAGE_PER_LEVEL = 0.05;
    public static final double NAMETAG_RANGE = 24.0;

    public static final double CRATER_MAX_DISTANCE = 6.0;
    public static final float CRATER_BREW_SECONDS = 1.5f;

    private Balance() {
    }
}
