package com.astralrpg.capability;

import com.astralrpg.AstralRPG;
import com.astralrpg.advancement.AstralAdvancements;
import com.astralrpg.moblevel.DifficultyStageSystem;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.StageUpNotifyPacket;
import com.astralrpg.network.SyncManaPacket;
import com.astralrpg.registry.ModItems;
import com.astralrpg.skill.SkillService;
import com.astralrpg.stat.StatAttributeHandler;
import com.astralrpg.stat.XpLevelSystem;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CapabilityEvents {
    private static final String SPAWNER_FLAG_TAG = "AstralFromSpawner";
    private static final Set<UUID> SPAWNER_ENTITIES = new HashSet<>();

    private CapabilityEvents() {
    }

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerAstralProvider provider = new PlayerAstralProvider();
            event.addCapability(PlayerAstralProvider.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player clone = event.getEntity();

        original.reviveCaps();
        try {
            original.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(oldData -> {
                CompoundTag saved = oldData.saveNBT();
                clone.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(newData -> {
                    newData.loadNBT(saved);
                    if (!event.isWasDeath()) {
                        newData.setMana(oldData.getMana());
                    } else {
                        newData.setMana(newData.getMaxMana());
                    }
                    StatAttributeHandler.applyModifiers(clone, newData);
                    if (event.isWasDeath()) {
                        clone.setHealth(clone.getMaxHealth());
                    }
                });
            });
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                if (!data.hasReceivedStarterBook()) {
                    data.setReceivedStarterBook(true);
                    ItemStack codex = new ItemStack(ModItems.ASTRAL_CODEX.get());
                    if (!serverPlayer.getInventory().add(codex)) {
                        serverPlayer.drop(codex, false);
                    }
                }
                long day = DifficultyStageSystem.getCurrentDay(serverPlayer.level().getDayTime());
                data.setHighestDifficultyStage(DifficultyStageSystem.getStageForDay(day));
                StatAttributeHandler.applyModifiers(serverPlayer, data);
                XpLevelSystem.syncFullData(serverPlayer, data);
                SkillService.syncCooldowns(serverPlayer, data);
                AstralAdvancements.evaluateProgress(serverPlayer, data);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                StatAttributeHandler.applyModifiers(serverPlayer, data);
                serverPlayer.setHealth(serverPlayer.getMaxHealth());
                XpLevelSystem.syncFullData(serverPlayer, data);
                SkillService.syncCooldowns(serverPlayer, data);
                AstralAdvancements.evaluateProgress(serverPlayer, data);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                StatAttributeHandler.applyModifiers(serverPlayer, data);
                XpLevelSystem.syncFullData(serverPlayer, data);
                SkillService.syncCooldowns(serverPlayer, data);
                AstralAdvancements.evaluateProgress(serverPlayer, data);
            });
        }
    }

    @SubscribeEvent
    public static void onMobSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() == MobSpawnType.SPAWNER) {
            event.getEntity().getPersistentData().putBoolean(SPAWNER_FLAG_TAG, true);
            SPAWNER_ENTITIES.add(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }

        boolean fromSpawner = victim.getPersistentData().getBoolean(SPAWNER_FLAG_TAG)
            || SPAWNER_ENTITIES.remove(victim.getUUID());

        Entity killerEntity = event.getSource().getEntity();
        if (killerEntity instanceof ServerPlayer killer) {
            long xp = XpLevelSystem.calculateMobXp(victim, fromSpawner);
            if (xp > 0L) {
                XpLevelSystem.awardXp(killer, xp);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        long gameTime = serverPlayer.level().getGameTime();
        serverPlayer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            StatAttributeHandler.tickManaRegen(serverPlayer, data);
            SkillService.tickCooldowns(serverPlayer, data);

            if (gameTime % 20L == 0L) {
                long day = DifficultyStageSystem.getCurrentDay(serverPlayer.level().getDayTime());
                int curStage = DifficultyStageSystem.getStageForDay(day);
                if (curStage > data.getHighestDifficultyStage()) {
                    data.setHighestDifficultyStage(curStage);
                    AstralNetwork.sendToPlayer(new StageUpNotifyPacket(curStage), serverPlayer);
                    XpLevelSystem.syncFullData(serverPlayer, data);
                    AstralAdvancements.evaluateProgress(serverPlayer, data);
                }
            }

            if (data.shouldSyncMana(gameTime)) {
                AstralNetwork.sendToPlayer(new SyncManaPacket(data.getMana()), serverPlayer);
            }
        });
    }
}
