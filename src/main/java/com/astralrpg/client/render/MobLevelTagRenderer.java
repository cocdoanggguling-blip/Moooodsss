package com.astralrpg.client.render;

import com.astralrpg.AstralRPG;
import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.moblevel.MobLevelHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MobLevelTagRenderer {
    private MobLevelTagRenderer() {
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof LivingEntity living) || !MobLevelHandler.isEligibleHostileMob(living)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player viewer = mc.player;
        if (viewer == null) {
            return;
        }
        double distSq = viewer.distanceToSqr(living);
        if (distSq > Balance.NAMETAG_RANGE * Balance.NAMETAG_RANGE) {
            return;
        }

        event.setResult(Event.Result.ALLOW);

        int mobLevel = MobLevelHandler.getMobLevel(living);
        int playerLevel = viewer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA)
            .map(d -> d.getLevel())
            .orElse(Balance.MIN_LEVEL);

        int diff = mobLevel - playerLevel;
        int color = diff >= 5
            ? 0xFFFF5555
            : (diff >= 1 ? 0xFFFF7A45 : (diff <= -5 ? 0xFF3FB8FF : 0xFFFFD36E));

        Component tag = Component.literal("Lv " + mobLevel);
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource bufferSource = event.getMultiBufferSource();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        Font font = mc.font;

        poseStack.pushPose();
        poseStack.translate(0.0, living.getBbHeight() + 0.5, 0.0);
        poseStack.mulPose(dispatcher.cameraOrientation());
        poseStack.scale(-0.025f, -0.025f, 0.025f);

        Matrix4f matrix4f = poseStack.last().pose();
        float xOffset = -font.width(tag) / 2.0f;
        int bgColor = (int) (mc.options.getBackgroundOpacity(0.25f) * 255.0f) << 24;

        font.drawInBatch(tag, xOffset, 0.0f, color, false, matrix4f, bufferSource, Font.DisplayMode.NORMAL, bgColor, event.getPackedLight());
        poseStack.popPose();
    }
}
