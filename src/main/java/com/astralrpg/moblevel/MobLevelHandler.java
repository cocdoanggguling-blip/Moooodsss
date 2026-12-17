package com.astralrpg.moblevel;

import com.astralrpg.AstralRPG;
import com.astralrpg.Balance;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.SyncMobLevelPacket;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobLevelHandler {
    public static final String MOB_LEVEL_NBT_KEY = "AstralMobLevel";
    private static final UUID MOB_HP_UUID = UUID.fromString("8e4d12a0-5b2c-4f91-a3d7-11c2b4e60001");
    private static final Map<Integer, Integer> CLIENT_MOB_LEVELS = new ConcurrentHashMap<>();

    private MobLevelHandler() {
    }

    public static boolean isEligibleHostileMob(LivingEntity entity) {
        if (!(entity instanceof Mob)) {
            return false;
        }
        if (entity.getType().getCategory() != MobCategory.MONSTER) {
            return false;
        }
        if (entity instanceof EnderDragon || entity instanceof WitherBoss || entity instanceof Warden) {
            return false;
        }
        return true;
    }

    public static int getMobLevel(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return CLIENT_MOB_LEVELS.getOrDefault(entity.getId(), Balance.MIN_MOB_LEVEL);
        }
        CompoundTag pdata = entity.getPersistentData();
        if (pdata.contains(MOB_LEVEL_NBT_KEY)) {
            return Math.max(Balance.MIN_MOB_LEVEL, Math.min(Balance.MAX_MOB_LEVEL, pdata.getInt(MOB_LEVEL_NBT_KEY)));
        }
        return Balance.MIN_MOB_LEVEL;
    }

    public static void setClientMobLevel(int entityId, int level) {
        if (level <= Balance.MIN_MOB_LEVEL) {
            CLIENT_MOB_LEVELS.remove(entityId);
        } else {
            CLIENT_MOB_LEVELS.put(entityId, Math.max(Balance.MIN_MOB_LEVEL, Math.min(Balance.MAX_MOB_LEVEL, level)));
        }
    }

    public static double getXpMultiplier(LivingEntity entity) {
        if (!isEligibleHostileMob(entity)) {
            return Balance.DEFAULT_MOB_LEVEL_MULTIPLIER;
        }
        int lvl = getMobLevel(entity);
        return 1.0 + Balance.MOB_XP_PER_LEVEL * Math.max(0, lvl - 1);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity living) || !isEligibleHostileMob(living)) {
            return;
        }

        CompoundTag pdata = living.getPersistentData();
        int level;
        if (pdata.contains(MOB_LEVEL_NBT_KEY)) {
            level = Math.max(Balance.MIN_MOB_LEVEL, Math.min(Balance.MAX_MOB_LEVEL, pdata.getInt(MOB_LEVEL_NBT_KEY)));
        } else {
            long day = DifficultyStageSystem.getCurrentDay(event.getLevel().getDayTime());
            level = DifficultyStageSystem.rollMobLevel(day, living.getRandom());
            pdata.putInt(MOB_LEVEL_NBT_KEY, level);
        }

        applyMobHealthBonus(living, level);

        if (event.getLevel() instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(living) <= 128.0 * 128.0) {
                    AstralNetwork.sendToPlayer(new SyncMobLevelPacket(living.getId(), level), player);
                }
            }
        }
    }

    private static void applyMobHealthBonus(LivingEntity living, int level) {
        AttributeInstance maxHpAttr = living.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr == null) {
            return;
        }
        if (maxHpAttr.getModifier(MOB_HP_UUID) != null) {
            maxHpAttr.removeModifier(MOB_HP_UUID);
        }
        int extraLevels = Math.max(0, level - 1);
        double bonus = extraLevels * Balance.MOB_HP_PER_LEVEL;
        if (bonus > 0.0) {
            maxHpAttr.addTransientModifier(new AttributeModifier(
                MOB_HP_UUID,
                "astralrpg_mob_level_hp",
                bonus,
                AttributeModifier.Operation.MULTIPLY_BASE
            ));
            living.setHealth(living.getMaxHealth());
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (event.getTarget() instanceof LivingEntity living && isEligibleHostileMob(living)) {
            int level = getMobLevel(living);
            AstralNetwork.sendToPlayer(new SyncMobLevelPacket(living.getId(), level), serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onMobAttackHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && isEligibleHostileMob(attacker)) {
            int level = getMobLevel(attacker);
            int extraLevels = Math.max(0, level - 1);
            if (extraLevels > 0) {
                double mult = 1.0 + (extraLevels * Balance.MOB_DAMAGE_PER_LEVEL);
                event.setAmount((float) (event.getAmount() * mult));
            }
        }
    }
}
