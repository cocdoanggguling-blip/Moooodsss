package com.astralrpg.network;

import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SyncMobLevelPacket {
    private final int entityId;
    private final int mobLevel;

    public SyncMobLevelPacket(int entityId, int mobLevel) {
        this.entityId = entityId;
        this.mobLevel = mobLevel;
    }

    public static void encode(SyncMobLevelPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.entityId);
        buf.writeInt(packet.mobLevel);
    }

    public static SyncMobLevelPacket decode(FriendlyByteBuf buf) {
        return new SyncMobLevelPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(SyncMobLevelPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ClientPacketHandler.handleSyncMobLevel(packet.entityId, packet.mobLevel);
        }
        ctx.setPacketHandled(true);
    }
}
