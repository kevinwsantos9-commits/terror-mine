package com.pavor;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * O Observador: só se move quando você NÃO está olhando para ele.
 * Se você o encarar por ~2 segundos, ele some. Se chegar perto sem você ver, ataca.
 */
public class StalkerEntity extends HostileEntity {
    private int stareTicks = 0;

    public StalkerEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setSilent(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createStalkerAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 64.0f));
    }

    @Override
    public void tick() {
        super.tick();
        World w = this.getWorld();
        if (w.isClient) return;

        if (this.age > 20 * 120) { this.discard(); return; }

        PlayerEntity p = w.getClosestPlayer(this, 64.0);
        if (p == null) return;

        Vec3d look = p.getRotationVec(1.0f).normalize();
        Vec3d toMe = this.getEyePos().subtract(p.getEyePos()).normalize();
        boolean looking = look.dotProduct(toMe) > 0.97 && p.canSee(this);
        double dist = this.distanceTo(p);

        if (looking) {
            this.getNavigation().stop();
            stareTicks++;
            if (stareTicks == 1) {
                w.playSound(null, p.getX(), p.getY(), p.getZ(),
                        SoundEvents.ENTITY_WARDEN_HEARTBEAT, SoundCategory.HOSTILE, 1.5f, 0.6f);
            }
            if (stareTicks > 45) vanish(p);
        } else {
            stareTicks = 0;
            this.getNavigation().startMovingTo(p, 1.3);
            if (dist < 2.5) {
                p.damage(this.getDamageSources().mobAttack(this), 4.0f);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
                w.playSound(null, p.getX(), p.getY(), p.getZ(),
                        SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.HOSTILE, 1.2f, 0.5f);
                this.discard();
            }
        }
    }

    private void vanish(PlayerEntity p) {
        this.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.ENTITY_ENDERMAN_STARE, SoundCategory.HOSTILE, 1.0f, 0.5f);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0));
        this.discard();
    }
}
