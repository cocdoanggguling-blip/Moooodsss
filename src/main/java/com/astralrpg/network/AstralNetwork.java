package com.astralrpg.network;

import com.astralrpg.AstralRPG;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class AstralNetwork {
    public static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(AstralRPG.MOD_ID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    private AstralNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(SyncPlayerDataPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncPlayerDataPacket::encode)
            .decoder(SyncPlayerDataPacket::decode)
            .consumerMainThread(SyncPlayerDataPacket::handle)
            .add();

        CHANNEL.messageBuilder(SyncManaPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncManaPacket::encode)
            .decoder(SyncManaPacket::decode)
            .consumerMainThread(SyncManaPacket::handle)
            .add();

        CHANNEL.messageBuilder(LevelUpNotifyPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(LevelUpNotifyPacket::encode)
            .decoder(LevelUpNotifyPacket::decode)
            .consumerMainThread(LevelUpNotifyPacket::handle)
            .add();

        CHANNEL.messageBuilder(UseSkillSlotPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(UseSkillSlotPacket::encode)
            .decoder(UseSkillSlotPacket::decode)
            .consumerMainThread(UseSkillSlotPacket::handle)
            .add();

        CHANNEL.messageBuilder(SkillCooldownSyncPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SkillCooldownSyncPacket::encode)
            .decoder(SkillCooldownSyncPacket::decode)
            .consumerMainThread(SkillCooldownSyncPacket::handle)
            .add();

        CHANNEL.messageBuilder(BrewCraterPotionPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(BrewCraterPotionPacket::encode)
            .decoder(BrewCraterPotionPacket::decode)
            .consumerMainThread(BrewCraterPotionPacket::handle)
            .add();

        CHANNEL.messageBuilder(AllocateStatsPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(AllocateStatsPacket::encode)
            .decoder(AllocateStatsPacket::decode)
            .consumerMainThread(AllocateStatsPacket::handle)
            .add();

        CHANNEL.messageBuilder(SkillActionPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SkillActionPacket::encode)
            .decoder(SkillActionPacket::decode)
            .consumerMainThread(SkillActionPacket::handle)
            .add();

        CHANNEL.messageBuilder(SyncMobLevelPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncMobLevelPacket::encode)
            .decoder(SyncMobLevelPacket::decode)
            .consumerMainThread(SyncMobLevelPacket::handle)
            .add();

        CHANNEL.messageBuilder(StageUpNotifyPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(StageUpNotifyPacket::encode)
            .decoder(StageUpNotifyPacket::decode)
            .consumerMainThread(StageUpNotifyPacket::handle)
            .add();
    }

    public static <MSG> void sendToPlayer(MSG packet, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static <MSG> void sendToServer(MSG packet) {
        CHANNEL.sendToServer(packet);
    }
}
