package com.astralrpg.network;

import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class StageUpNotifyPacket {
    private final int newStage;

    public StageUpNotifyPacket(int newStage) {
        this.newStage = newStage;
    }

    public static void encode(StageUpNotifyPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.newStage);
    }

    public static StageUpNotifyPacket decode(FriendlyByteBuf buf) {
        return new StageUpNotifyPacket(buf.readInt());
    }

    public static void handle(StageUpNotifyPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ClientPacketHandler.handleStageUp(packet.newStage);
        }
        ctx.setPacketHandled(true);
    }
}
