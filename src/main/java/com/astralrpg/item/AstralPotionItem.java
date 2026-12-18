package com.astralrpg.item;

import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.stat.StatAttributeHandler;
import com.astralrpg.stat.StatCalculator;
import com.astralrpg.stat.XpLevelSystem;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class AstralPotionItem extends Item {
    public enum EffectKind {
        NONE,
        STAR_BLOOD,
        MANA_DEW,
        OBLIVION_DEW
    }

    private final EffectKind effectKind;
    @Nullable
    private final Supplier<MobEffectInstance> effectSupplier;

    public AstralPotionItem(Properties properties, EffectKind effectKind, @Nullable Supplier<MobEffectInstance> effectSupplier) {
        super(properties);
        this.effectKind = effectKind;
        this.effectSupplier = effectSupplier;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide() && livingEntity instanceof ServerPlayer serverPlayer) {
            if (effectSupplier != null) {
                serverPlayer.addEffect(effectSupplier.get());
            }

            serverPlayer.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).ifPresent(data -> {
                switch (effectKind) {
                    case STAR_BLOOD -> serverPlayer.heal(8.0f);
                    case MANA_DEW -> {
                        data.addMana(StatCalculator.getMaxMana(data) * 0.5);
                        XpLevelSystem.syncFullData(serverPlayer, data);
                    }
                    case OBLIVION_DEW -> {
                        data.resetProgress();
                        StatAttributeHandler.applyModifiers(serverPlayer, data);
                        XpLevelSystem.syncFullData(serverPlayer, data);
                    }
                    case NONE -> {
                    }
                }
            });

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}
