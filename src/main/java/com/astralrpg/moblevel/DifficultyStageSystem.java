package com.astralrpg.moblevel;

import com.astralrpg.Balance;
import net.minecraft.util.RandomSource;

public final class DifficultyStageSystem {
    public record StageInfo(int stage, long startDay, Long nextStageDay) {
        public float progressOnDay(long currentDay) {
            if (nextStageDay == null || nextStageDay <= startDay) {
                return 1.0f;
            }
            long span = nextStageDay - startDay;
            long into = Math.max(0L, currentDay - startDay);
            return Math.max(0.0f, Math.min(1.0f, into / (float) span));
        }
    }

    private DifficultyStageSystem() {
    }

    public static long getCurrentDay(long dayTime) {
        return Math.max(0L, dayTime / 24000L);
    }

    public static StageInfo getStageInfoForDay(long day) {
        if (day < 10L) {
            return new StageInfo(1, 0L, 10L);
        } else if (day < 25L) {
            return new StageInfo(2, 10L, 25L);
        } else if (day < 50L) {
            return new StageInfo(3, 25L, 50L);
        } else {
            return new StageInfo(4, 50L, null);
        }
    }

    public static int getStageForDay(long day) {
        return getStageInfoForDay(day).stage();
    }

    public static int rollMobLevel(long day, RandomSource random) {
        int stage = getStageForDay(day);
        double r = random.nextDouble();

        return switch (stage) {
            case 1 -> {
                if (r < 0.70) yield randomRange(random, 1, 5);
                if (r < 0.95) yield randomRange(random, 6, 10);
                yield randomRange(random, 11, 15);
            }
            case 2 -> {
                if (r < 0.45) yield randomRange(random, 1, 5);
                if (r < 0.75) yield randomRange(random, 6, 10);
                if (r < 0.95) yield randomRange(random, 11, 15);
                yield randomRange(random, 16, 20);
            }
            case 3 -> {
                if (r < 0.25) yield randomRange(random, 1, 5);
                if (r < 0.50) yield randomRange(random, 6, 10);
                if (r < 0.75) yield randomRange(random, 11, 15);
                if (r < 0.95) yield randomRange(random, 16, 20);
                yield randomRange(random, 21, 30);
            }
            default -> {
                if (r < 0.15) yield randomRange(random, 1, 5);
                if (r < 0.35) yield randomRange(random, 6, 10);
                if (r < 0.55) yield randomRange(random, 11, 15);
                if (r < 0.80) yield randomRange(random, 16, 20);
                yield randomRange(random, 21, 30);
            }
        };
    }

    private static int randomRange(RandomSource random, int min, int max) {
        int clampedMin = Math.max(Balance.MIN_MOB_LEVEL, min);
        int clampedMax = Math.min(Balance.MAX_MOB_LEVEL, max);
        if (clampedMax <= clampedMin) {
            return clampedMin;
        }
        return clampedMin + random.nextInt(clampedMax - clampedMin + 1);
    }
}
