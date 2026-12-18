package com.astralrpg.registry;

import com.astralrpg.AstralRPG;
import com.astralrpg.block.AstralCraterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, AstralRPG.MOD_ID);

    public static final RegistryObject<Block> ASTRAL_CRATER = BLOCKS.register("astral_crater",
        () -> new AstralCraterBlock(
            BlockBehaviour.Properties.of()
                .strength(3.0f, 6.0f)
                .sound(SoundType.STONE)
                .noOcclusion()
        ));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
