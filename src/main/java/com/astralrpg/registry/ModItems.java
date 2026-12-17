package com.astralrpg.registry;

import com.astralrpg.AstralRPG;
import com.astralrpg.item.AstralCodexItem;
import com.astralrpg.item.AstralPotionItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, AstralRPG.MOD_ID);

    public static final RegistryObject<Item> ASTRAL_CRATER = ITEMS.register("astral_crater",
        () -> new BlockItem(ModBlocks.ASTRAL_CRATER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ASTRAL_CODEX = ITEMS.register("astral_codex",
        () -> new AstralCodexItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> STAR_SHARD = ITEMS.register("star_shard",
        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> STAR_BLOOD = ITEMS.register("star_blood",
        () -> new AstralPotionItem(new Item.Properties().stacksTo(16), AstralPotionItem.EffectKind.STAR_BLOOD, null));

    public static final RegistryObject<Item> MANA_DEW = ITEMS.register("mana_dew",
        () -> new AstralPotionItem(new Item.Properties().stacksTo(16), AstralPotionItem.EffectKind.MANA_DEW, null));

    public static final RegistryObject<Item> CRIMSON_FURY = ITEMS.register("crimson_fury",
        () -> new AstralPotionItem(
            new Item.Properties().stacksTo(16),
            AstralPotionItem.EffectKind.NONE,
            () -> new MobEffectInstance(ModEffects.CRIMSON_FURY.get(), 20 * 45, 0)
        ));

    public static final RegistryObject<Item> SILENT_STEP = ITEMS.register("silent_step",
        () -> new AstralPotionItem(
            new Item.Properties().stacksTo(16),
            AstralPotionItem.EffectKind.NONE,
            () -> new MobEffectInstance(ModEffects.SILENT_STEP.get(), 20 * 60, 0)
        ));

    public static final RegistryObject<Item> OBLIVION_DEW = ITEMS.register("oblivion_dew",
        () -> new AstralPotionItem(
            new Item.Properties().stacksTo(16),
            AstralPotionItem.EffectKind.OBLIVION_DEW,
            () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 5, 0)
        ));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
