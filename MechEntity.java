package com.example.mechmod;

import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MechEntity extends PathfinderMob {
    private static final byte PUNCH_EVENT = 70;
    public int punchTicks;      // анимация удара
    private int punchCooldown;  // перезарядка (сервер)

    public MechEntity(EntityType<? extends MechEntity> type, Level level) {
        super(type, level);
        setMaxUpStep(1.5F);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isVehicle() && !player.isShiftKeyDown()) {
            if (!level().isClientSide) player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (hasPassenger(passenger)) {
            move.accept(passenger, getX(), getY() + 7.6D, getZ());
        }
    }

    @Override
    protected void tickRidden(Player player, Vec3 travel) {
        super.tickRidden(player, travel);
        setRot(player.getYRot(), player.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        float forward = player.zza > 0 ? player.zza : player.zza * 0.5F;
        return new Vec3(player.xxa * 0.5F, 0.0D, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    /** Удар по всем существам перед мехом. Вызывается на сервере. */
    public void punch(Player pilot) {
        if (punchCooldown > 0) return;
        punchCooldown = 20;
        level().broadcastEntityEvent(this, PUNCH_EVENT);

        Vec3 dir = Vec3.directionFromRotation(0.0F, getYRot());
        Vec3 center = position().add(dir.scale(3.5D));
        AABB area = new AABB(center.x - 2.5D, getY() - 1.0D, center.z - 2.5D,
                             center.x + 2.5D, getY() + 8.0D, center.z + 2.5D);

        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && e != pilot && e.isAlive())) {
            float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
            if (target.hurt(damageSources().playerAttack(pilot), damage)) {
                target.knockback(1.5D, -dir.x, -dir.z);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (punchTicks > 0) punchTicks--;
        if (punchCooldown > 0) punchCooldown--;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PUNCH_EVENT) punchTicks = 10;
        else super.handleEntityEvent(id);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() != null && hasPassenger(source.getEntity())) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 back = Vec3.directionFromRotation(0.0F, getYRot()).scale(-2.5D);
        Vec3 spot = position().add(back);
        AABB box = passenger.getBoundingBox().move(spot.subtract(passenger.position()));
        return level().noCollision(passenger, box) ? spot : position();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(MechMod.MECH_ITEM.get());
    }
}
