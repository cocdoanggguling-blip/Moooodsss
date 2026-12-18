package com.astralrpg.registry;

import com.astralrpg.AstralRPG;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, AstralRPG.MOD_ID);

    public static final RegistryObject<MobEffect> CRIMSON_FURY = MOB_EFFECTS.register("crimson_fury",
        () -> new CustomAttributeEffect(MobEffectCategory.BENEFICIAL, 0xEB4034)
            .addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                "6c1b3a10-4f2d-4c8a-9b11-223344556601",
                0.25,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            ));

    public static final RegistryObject<MobEffect> SILENT_STEP = MOB_EFFECTS.register("silent_step",
        () -> new CustomAttributeEffect(MobEffectCategory.BENEFICIAL, 0x8CA5EB)
            .addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "6c1b3a10-4f2d-4c8a-9b11-223344556602",
                0.20,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            ));

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }

    private static final class CustomAttributeEffect extends MobEffect {
        private CustomAttributeEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
