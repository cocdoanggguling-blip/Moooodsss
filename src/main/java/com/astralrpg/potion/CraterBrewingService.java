package com.astralrpg.potion;

import com.astralrpg.Balance;
import com.astralrpg.advancement.AstralAdvancements;
import com.astralrpg.registry.ModBlocks;
import com.astralrpg.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CraterBrewingService {
    public record IngredientReq(Item item, int count) {
    }

    public record PotionRecipe(String id, Item resultItem, List<IngredientReq> ingredients) {
    }

    public static final List<PotionRecipe> RECIPES = List.of(
        new PotionRecipe("star_blood", ModItems.STAR_BLOOD.get(), List.of(
            new IngredientReq(ModItems.STAR_SHARD.get(), 1),
            new IngredientReq(Items.GLASS_BOTTLE, 1),
            new IngredientReq(Items.REDSTONE, 1)
        )),
        new PotionRecipe("mana_dew", ModItems.MANA_DEW.get(), List.of(
            new IngredientReq(ModItems.STAR_SHARD.get(), 1),
            new IngredientReq(Items.GLASS_BOTTLE, 1),
            new IngredientReq(Items.LAPIS_LAZULI, 1)
        )),
        new PotionRecipe("crimson_fury", ModItems.CRIMSON_FURY.get(), List.of(
            new IngredientReq(ModItems.STAR_SHARD.get(), 2),
            new IngredientReq(Items.GLASS_BOTTLE, 1),
            new IngredientReq(Items.BLAZE_POWDER, 1)
        )),
        new PotionRecipe("silent_step", ModItems.SILENT_STEP.get(), List.of(
            new IngredientReq(ModItems.STAR_SHARD.get(), 2),
            new IngredientReq(Items.GLASS_BOTTLE, 1),
            new IngredientReq(Items.SUGAR, 1)
        )),
        new PotionRecipe("oblivion_dew", ModItems.OBLIVION_DEW.get(), List.of(
            new IngredientReq(ModItems.STAR_SHARD.get(), 3),
            new IngredientReq(Items.GLASS_BOTTLE, 1),
            new IngredientReq(Items.AMETHYST_SHARD, 1)
        ))
    );

    private CraterBrewingService() {
    }

    public static PotionRecipe findRecipe(String recipeId) {
        if (recipeId == null) {
            return null;
        }
        for (PotionRecipe recipe : RECIPES) {
            if (recipe.id().equals(recipeId)) {
                return recipe;
            }
        }
        return null;
    }

    public static void tryBrew(ServerPlayer player, BlockPos craterPos, String recipeId) {
        if (player == null || craterPos == null) {
            return;
        }
        if (!player.level().getBlockState(craterPos).is(ModBlocks.ASTRAL_CRATER.get())) {
            return;
        }
        double maxDistSq = Balance.CRATER_MAX_DISTANCE * Balance.CRATER_MAX_DISTANCE;
        if (player.distanceToSqr(craterPos.getX() + 0.5, craterPos.getY() + 0.5, craterPos.getZ() + 0.5) > maxDistSq) {
            player.displayClientMessage(Component.translatable("message.astralrpg.crater_too_far"), true);
            return;
        }

        PotionRecipe recipe = findRecipe(recipeId);
        if (recipe == null) {
            return;
        }

        for (IngredientReq req : recipe.ingredients()) {
            if (countItem(player, req.item()) < req.count()) {
                player.displayClientMessage(Component.translatable("message.astralrpg.crater_missing_items"), true);
                return;
            }
        }

        for (IngredientReq req : recipe.ingredients()) {
            consumeItem(player, req.item(), req.count());
        }

        ItemStack result = new ItemStack(recipe.resultItem(), 1);
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        AstralAdvancements.grant(player, AstralAdvancements.CRATER_ALCHEMIST);
        player.displayClientMessage(Component.translatable("message.astralrpg.crater_brewed", result.getHoverName()), true);
    }

    private static int countItem(ServerPlayer player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consumeItem(ServerPlayer player, Item item, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(item)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
    }
}
