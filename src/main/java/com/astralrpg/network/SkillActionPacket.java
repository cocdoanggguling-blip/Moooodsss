package com.astralrpg.network;

import com.astralrpg.skill.SkillService;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class SkillActionPacket {
    public enum ActionType {
        UNLOCK_OR_UPGRADE,
        EQUIP_SLOT
    }

    private final ActionType actionType;
    private final String skillId;
    private final int slotIndex;

    public SkillActionPacket(ActionType actionType, String skillId, int slotIndex) {
        this.actionType = actionType;
        this.skillId = skillId == null ? "" : skillId;
        this.slotIndex = slotIndex;
    }

    public static void encode(SkillActionPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.actionType);
        buf.writeUtf(packet.skillId);
        buf.writeInt(packet.slotIndex);
    }

    public static SkillActionPacket decode(FriendlyByteBuf buf) {
        return new SkillActionPacket(buf.readEnum(ActionType.class), buf.readUtf(64), buf.readInt());
    }

    public static void handle(SkillActionPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isServer()) {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                ctx.enqueueWork(() -> {
                    if (packet.actionType == ActionType.UNLOCK_OR_UPGRADE) {
                        SkillService.unlockOrUpgrade(sender, packet.skillId, true);
                    } else if (packet.actionType == ActionType.EQUIP_SLOT) {
                        SkillService.equipSkill(sender, packet.slotIndex, packet.skillId);
                    }
                });
            }
        }
        ctx.setPacketHandled(true);
    }
}
