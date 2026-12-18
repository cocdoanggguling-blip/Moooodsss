package com.astralrpg.network;

import com.astralrpg.skill.SkillService;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class UseSkillSlotPacket {
    private final int slotIndex;

    public UseSkillSlotPacket(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public static void encode(UseSkillSlotPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.slotIndex);
    }

    public static UseSkillSlotPacket decode(FriendlyByteBuf buf) {
        return new UseSkillSlotPacket(buf.readInt());
    }

    public static void handle(UseSkillSlotPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isServer()) {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                ctx.enqueueWork(() -> SkillService.activateSlot(sender, packet.slotIndex));
            }
        }
        ctx.setPacketHandled(true);
    }
}
