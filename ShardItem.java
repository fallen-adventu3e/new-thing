package godshard;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ShardItem extends Item {
    private static final int HALF_HOUR = 30 * 60 * 20;

    public ShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.godshard.god_shard").withColor(0x800020);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (level.isClientSide() || !(user instanceof ServerPlayer player)) return InteractionResult.SUCCESS;

        user.getItemInHand(hand).shrink(1);

        // уровень 2 = amplifier 1
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, HALF_HOUR, 1));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, HALF_HOUR, 0));
        player.addEffect(new MobEffectInstance(MobEffects.HASTE, HALF_HOUR, 2));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, HALF_HOUR, 4));

        duplicateHalf(player.getInventory());
        Effects.used(player);
        return InteractionResult.SUCCESS;
    }

    /** +50% к каждой стопке (округление вниз). Сами осколки не копируются. */
    private void duplicateHalf(Inventory inventory) {
        List<ItemStack> bonus = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            int half = stack.getCount() / 2;
            if (half > 0 && !stack.is(this)) bonus.add(stack.copyWithCount(half));
        }
        // что не влезет, выпадет на землю
        for (ItemStack stack : bonus) {
            inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        }
    }
}
