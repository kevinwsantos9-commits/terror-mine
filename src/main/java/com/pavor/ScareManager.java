package com.pavor;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class ScareManager {
    private static final SoundEvent[] SCARY_SOUNDS = {
            SoundEvents.ENTITY_WARDEN_HEARTBEAT,
            SoundEvents.ENTITY_ENDERMAN_STARE,
            SoundEvents.ENTITY_ZOMBIE_AMBIENT,
            SoundEvents.BLOCK_GRAVEL_STEP,
            SoundEvents.BLOCK_WOODEN_DOOR_OPEN,
            SoundEvents.BLOCK_CHEST_OPEN,
            SoundEvents.ENTITY_GHAST_AMBIENT,
            SoundEvents.ENTITY_PHANTOM_AMBIENT,
            SoundEvents.ENTITY_SKELETON_AMBIENT
    };

    public static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;
        if (world.getTime() % 20 != 0) return; // 1x por segundo

        Random r = world.getRandom();
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (p.isSpectator() || p.isCreative()) continue;

            boolean dark = world.getLightLevel(p.getBlockPos()) < 7;
            boolean night = world.isNight();

            // Sons falsos atrás/perto do jogador
            if (dark && r.nextInt(100) < 7) {
                double ang = r.nextDouble() * Math.PI * 2;
                double d = 5 + r.nextDouble() * 10;
                SoundEvent s = SCARY_SOUNDS[r.nextInt(SCARY_SOUNDS.length)];
                world.playSound(null, p.getX() + Math.cos(ang) * d, p.getY(), p.getZ() + Math.sin(ang) * d,
                        s, SoundCategory.AMBIENT, 1.2f, 0.5f + r.nextFloat() * 0.4f);
            }

            // Escuridão súbita
            if ((dark || night) && r.nextInt(100) < 2) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 140, 0));
            }

            // Aparição do Observador
            boolean none = world.getEntitiesByClass(StalkerEntity.class,
                    p.getBoundingBox().expand(80), e -> true).isEmpty();
            if (none && (night || dark) && r.nextInt(100) < 2) {
                double ang = r.nextDouble() * Math.PI * 2;
                double d = 22 + r.nextDouble() * 8;
                int x = (int) (p.getX() + Math.cos(ang) * d);
                int z = (int) (p.getZ() + Math.sin(ang) * d);
                if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                StalkerEntity s = PavorMod.STALKER.create(world);
                if (s != null) {
                    s.refreshPositionAndAngles(x + 0.5, y, z + 0.5, r.nextFloat() * 360f, 0f);
                    world.spawnEntity(s);
                }
            }
        }
    }
}
