package com.astralrpg.network;

import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class LevelUpNotifyPacket {
    private final int newLevel;

    public LevelUpNotifyPacket(int newLevel) {
        this.newLevel = newLevel;
    }

    public static void encode(LevelUpNotifyPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.newLevel);
    }

    public static LevelUpNotifyPacket decode(FriendlyByteBuf buf) {
        return new LevelUpNotifyPacket(buf.readInt());
    }

    public static void handle(LevelUpNotifyPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ctx.enqueueWork(() -> ClientPacketHandler.handleLevelUp(packet.newLevel));
        }
        ctx.setPacketHandled(true);
    }
}
