package com.astralrpg.network;

import com.astralrpg.potion.CraterBrewingService;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class BrewCraterPotionPacket {
    private final BlockPos craterPos;
    private final String recipeId;

    public BrewCraterPotionPacket(BlockPos craterPos, String recipeId) {
        this.craterPos = craterPos;
        this.recipeId = recipeId == null ? "" : recipeId;
    }

    public static void encode(BrewCraterPotionPacket packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.craterPos);
        buf.writeUtf(packet.recipeId);
    }

    public static BrewCraterPotionPacket decode(FriendlyByteBuf buf) {
        return new BrewCraterPotionPacket(buf.readBlockPos(), buf.readUtf(64));
    }

    public static void handle(BrewCraterPotionPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection().getReceptionSide().isServer()) {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                ctx.enqueueWork(() -> CraterBrewingService.tryBrew(sender, packet.craterPos, packet.recipeId));
            }
        }
        ctx.setPacketHandled(true);
    }
}
