package com.astralrpg.client;

import com.astralrpg.client.gui.AstralCraterScreen;
import com.astralrpg.client.gui.GuideBookScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientScreenOpener {
    private ClientScreenOpener() {
    }

    public static void openCraterScreen(BlockPos pos) {
        Minecraft.getInstance().setScreen(new AstralCraterScreen(pos));
    }

    public static void openGuideBookScreen() {
        Minecraft.getInstance().setScreen(new GuideBookScreen());
    }
}
