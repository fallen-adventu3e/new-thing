package godshard;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

public class GodShard implements ModInitializer {
    private static final double CHANCE = 0.0001; // 0.01%
    private static final String TESTER = "Adventu3e";
    private static Item shard;

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("godshard", "god_shard"));
        shard = Registry.register(BuiltInRegistries.ITEM, key, new ShardItem(new Item.Properties()
                .setId(key)
                .rarity(Rarity.EPIC)
                .fireResistant()
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

        Pickaxes.register();

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof Mob) || !(source.getEntity() instanceof ServerPlayer player)) return;

            double chance = isTesting(player) ? 1.0 : CHANCE;
            if (entity.getRandom().nextDouble() >= chance) return;

            ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5,
                    entity.getZ(), new ItemStack(shard));
            drop.setGlowingTag(true);
            entity.level().addFreshEntity(drop);
            Effects.dropped(player, drop);

            Component message = Component.literal(player.getName().getString() + " получил осколок бога с (")
                    .append(entity.getType().getDescription())
                    .append(") (0.01%)")
                    .withColor(0x800020);
            player.level().getServer().getPlayerList().broadcastSystemMessage(message, false);
        });

        ServerTickEvents.END_SERVER_TICK.register(Effects::tick);
    }

    private static boolean isTesting(Player player) {
        if (!player.getName().getString().equalsIgnoreCase(TESTER)) return false;
        return isTestBook(player.getMainHandItem()) || isTestBook(player.getOffhandItem());
    }

    /** Подписанная книга «тест» или обычная книга, переименованная в «тест». */
    private static boolean isTestBook(ItemStack stack) {
        var written = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) return written.title().raw().trim().equalsIgnoreCase("тест");
        return stack.is(Items.BOOK) && stack.getHoverName().getString().trim().equalsIgnoreCase("тест");
    }
}
