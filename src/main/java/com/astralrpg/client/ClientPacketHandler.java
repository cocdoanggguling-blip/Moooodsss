package com.astralrpg.client;

import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.moblevel.MobLevelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void handleSyncPlayerData(CompoundTag tag) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> data.loadNBT(tag));
    }

    public static void handleSyncMana(double mana) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> data.setMana(mana));
    }

    public static void handleSkillCooldownSync(int[] cooldownTicks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> data.setSkillCooldownTicks(cooldownTicks));
    }

    public static void handleSyncMobLevel(int entityId, int mobLevel) {
        MobLevelHandler.setClientMobLevel(entityId, mobLevel);
    }

    public static void handleStageUp(int newStage) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> data.setHighestDifficultyStage(newStage));
        mc.gui.setOverlayMessage(Component.translatable("message.astralrpg.stage_up", newStage), false);
        player.level().playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
            SoundSource.PLAYERS,
            0.8f,
            1.1f,
            false
        );
    }

    public static void handleLevelUp(int newLevel) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
            data.setLevel(newLevel);
            data.setMana(data.getMaxMana());
        });

        mc.gui.setOverlayMessage(Component.translatable("message.astralrpg.level_up", newLevel), false);
        player.level().playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.PLAYERS,
            1.0f,
            1.15f,
            false
        );

        int points = 24;
        double radius = 1.25;
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            double px = player.getX() + Math.cos(angle) * radius;
            double pz = player.getZ() + Math.sin(angle) * radius;
            player.level().addParticle(ParticleTypes.ENCHANT, px, player.getY() + 0.2, pz, 0.0, 0.12, 0.0);
        }
    }
}
