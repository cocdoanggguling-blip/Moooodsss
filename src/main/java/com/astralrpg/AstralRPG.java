package com.astralrpg;

import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.registry.ModBlocks;
import com.astralrpg.registry.ModEffects;
import com.astralrpg.registry.ModItems;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AstralRPG.MOD_ID)
public class AstralRPG {
    public static final String MOD_ID = "astralrpg";

    public AstralRPG() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModEffects.register(modEventBus);
        modEventBus.addListener(this::onRegisterCapabilities);
        AstralNetwork.register();
    }

    private void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerAstralData.class);
    }
}
