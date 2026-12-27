package godshard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;

/** Все эффекты делает сервер, поэтому их видят все игроки. */
public class Effects {
    private static final int LENGTH = 80; // 4 секунды
    private static final Map<UUID, Integer> ACTIVE = new HashMap<>();

    static void dropped(ServerPlayer player, ItemEntity drop) {
        ServerLevel level = (ServerLevel) drop.level();
        double x = drop.getX(), y = drop.getY(), z = drop.getZ();
        for (int i = 0; i < 40; i++) { // столб света
            level.sendParticles(ParticleTypes.END_ROD, x, y + i * 0.3, z, 3, 0.05, 0.1, 0.05, 0.01);
        }
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 150, 0.5, 0.5, 0.5, 0.6);
        lightning(level, x, y, z);
        level.playSound(null, drop.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2f, 1.5f);
    }

    static void used(ServerPlayer player) {
        ACTIVE.put(player.getUUID(), 0);
        ((ServerLevel) player.level()).playSound(null, player.blockPosition(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.5f, 0.8f);
    }

    static void tick(MinecraftServer server) {
        var iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            int t = entry.getValue();
            if (player == null) {
                iterator.remove();
                continue;
            }
            ServerLevel level = (ServerLevel) player.level();
            double x = player.getX(), y = player.getY(), z = player.getZ();

            double radius = 2.5 - 2.0 * t / LENGTH; // двойная сужающаяся спираль
            for (int side = 0; side < 2; side++) {
                double angle = t * 0.35 + side * Math.PI;
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        x + Math.cos(angle) * radius, y + 3.0 * t / LENGTH,
                        z + Math.sin(angle) * radius, 4, 0.05, 0.05, 0.05, 0);
            }
            level.sendParticles(ParticleTypes.END_ROD, x, y + 1, z, 2, 0.4, 0.8, 0.4, 0.05);

            if (t >= LENGTH) { // финальный взрыв
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, 400, 0.6, 1, 0.6, 0.9);
                lightning(level, x, y, z);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
                        SoundSource.PLAYERS, 1f, 1.4f);
                iterator.remove();
            } else {
                entry.setValue(t + 1);
            }
        }
    }

    private static void lightning(ServerLevel level, double x, double y, double z) {
        var bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.setPos(x, y, z);
        bolt.setVisualOnly(true); // без урона и пожара
        level.addFreshEntity(bolt);
    }
}
