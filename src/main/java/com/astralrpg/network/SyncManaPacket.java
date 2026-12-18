package com.astralrpg.network;

import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SyncManaPacket {
    private final double mana;

    public SyncManaPacket(double mana) {
        this.mana = mana;
    }

    public static void encode(SyncManaPacket packet, FriendlyByteBuf buf) {
        buf.writeDouble(packet.mana);
    }

    public static SyncManaPacket decode(FriendlyByteBuf buf) {
        return new SyncManaPacket(buf.readDouble());
    }

    public static void handle(SyncManaPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ctx.enqueueWork(() -> ClientPacketHandler.handleSyncMana(packet.mana));
        }
        ctx.setPacketHandled(true);
    }
}
