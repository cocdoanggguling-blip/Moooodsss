package com.astralrpg.network;

import com.astralrpg.Balance;
import com.astralrpg.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SkillCooldownSyncPacket {
    private final int[] cooldownTicks;

    public SkillCooldownSyncPacket(int[] cooldownTicks) {
        this.cooldownTicks = new int[Balance.ACTIVE_SKILL_SLOTS];
        if (cooldownTicks != null) {
            for (int i = 0; i < Math.min(Balance.ACTIVE_SKILL_SLOTS, cooldownTicks.length); i++) {
                this.cooldownTicks[i] = Math.max(0, cooldownTicks[i]);
            }
        }
    }

    public static void encode(SkillCooldownSyncPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.cooldownTicks.length);
        for (int v : packet.cooldownTicks) {
            buf.writeInt(v);
        }
    }

    public static SkillCooldownSyncPacket decode(FriendlyByteBuf buf) {
        int len = buf.readInt();
        int[] arr = new int[Math.max(0, Math.min(Balance.ACTIVE_SKILL_SLOTS, len))];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = buf.readInt();
        }
        return new SkillCooldownSyncPacket(arr);
    }

    public static void handle(SkillCooldownSyncPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isClient()) {
            ctx.enqueueWork(() -> ClientPacketHandler.handleSkillCooldownSync(packet.cooldownTicks));
        }
        ctx.setPacketHandled(true);
    }
}
