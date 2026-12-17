package com.astralrpg.network;

import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.stat.StatAttributeHandler;
import com.astralrpg.stat.XpLevelSystem;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class AllocateStatsPacket {
    private final int addStr;
    private final int addAgi;
    private final int addVit;
    private final int addArc;
    private final int addLck;

    public AllocateStatsPacket(int addStr, int addAgi, int addVit, int addArc, int addLck) {
        this.addStr = Math.max(0, addStr);
        this.addAgi = Math.max(0, addAgi);
        this.addVit = Math.max(0, addVit);
        this.addArc = Math.max(0, addArc);
        this.addLck = Math.max(0, addLck);
    }

    public static void encode(AllocateStatsPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.addStr);
        buf.writeInt(packet.addAgi);
        buf.writeInt(packet.addVit);
        buf.writeInt(packet.addArc);
        buf.writeInt(packet.addLck);
    }

    public static AllocateStatsPacket decode(FriendlyByteBuf buf) {
        return new AllocateStatsPacket(
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt()
        );
    }

    public static void handle(AllocateStatsPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isServer()) {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                ctx.enqueueWork(() -> sender.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                    int totalReq = packet.addStr + packet.addAgi + packet.addVit + packet.addArc + packet.addLck;
                    if (totalReq <= 0 || totalReq > data.getStatPoints()) {
                        return;
                    }
                    if (data.getStrength() + packet.addStr > Balance.MAX_STAT_POINTS
                        || data.getAgility() + packet.addAgi > Balance.MAX_STAT_POINTS
                        || data.getVitality() + packet.addVit > Balance.MAX_STAT_POINTS
                        || data.getArcana() + packet.addArc > Balance.MAX_STAT_POINTS
                        || data.getLuck() + packet.addLck > Balance.MAX_STAT_POINTS) {
                        return;
                    }

                    data.addStatPoints(-totalReq);
                    data.setStrength(data.getStrength() + packet.addStr);
                    data.setAgility(data.getAgility() + packet.addAgi);
                    data.setVitality(data.getVitality() + packet.addVit);
                    data.setArcana(data.getArcana() + packet.addArc);
                    data.setLuck(data.getLuck() + packet.addLck);

                    StatAttributeHandler.applyModifiers(sender, data);
                    XpLevelSystem.syncFullData(sender, data);
                }));
            }
        }
        ctx.setPacketHandled(true);
    }
}
