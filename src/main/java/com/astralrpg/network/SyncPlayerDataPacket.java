package com.astralrpg.network;

import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SyncPlayerDataPacket {
    private final CompoundTag tag;

    public SyncPlayerDataPacket(CompoundTag tag) {
        this.tag = tag != null ? tag.copy() : new CompoundTag();
    }

    public static void encode(SyncPlayerDataPacket packet, FriendlyByteBuf buf) {
        buf.writeNbt(packet.tag);
    }

    public static SyncPlayerDataPacket decode(FriendlyByteBuf buf) {
        return new SyncPlayerDataPacket(buf.readNbt());
    }

    public static void handle(SyncPlayerDataPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ctx.enqueueWork(() -> ClientPacketHandler.handleSyncPlayerData(packet.tag));
        }
        ctx.setPacketHandled(true);
    }
}
