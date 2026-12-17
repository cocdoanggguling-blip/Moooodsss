package com.astralrpg.client.input;

import com.astralrpg.AstralRPG;
import com.astralrpg.client.gui.RadialMenuScreen;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.UseSkillSlotPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class AstralKeybinds {
    public static final String CATEGORY = "key.categories.astralrpg";

    public static final KeyMapping RADIAL_MENU = new KeyMapping(
        "key.astralrpg.radial_menu",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_R,
        CATEGORY
    );

    public static final KeyMapping SKILL_SLOT_1 = new KeyMapping(
        "key.astralrpg.skill_slot_1",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_Z,
        CATEGORY
    );

    public static final KeyMapping SKILL_SLOT_2 = new KeyMapping(
        "key.astralrpg.skill_slot_2",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_X,
        CATEGORY
    );

    public static final KeyMapping SKILL_SLOT_3 = new KeyMapping(
        "key.astralrpg.skill_slot_3",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_C,
        CATEGORY
    );

    private AstralKeybinds() {
    }

    @Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(RADIAL_MENU);
            event.register(SKILL_SLOT_1);
            event.register(SKILL_SLOT_2);
            event.register(SKILL_SLOT_3);
        }
    }

    @Mod.EventBusSubscriber(modid = AstralRPG.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeClientEvents {
        private ForgeClientEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) {
                return;
            }

            while (RADIAL_MENU.consumeClick()) {
                mc.setScreen(new RadialMenuScreen());
            }
            while (SKILL_SLOT_1.consumeClick()) {
                AstralNetwork.sendToServer(new UseSkillSlotPacket(0));
            }
            while (SKILL_SLOT_2.consumeClick()) {
                AstralNetwork.sendToServer(new UseSkillSlotPacket(1));
            }
            while (SKILL_SLOT_3.consumeClick()) {
                AstralNetwork.sendToServer(new UseSkillSlotPacket(2));
            }
        }
    }
}
