package com.lisheng.slashexpansion.entity;

import com.lisheng.slashexpansion.registry.SlashExpansionEntities;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class WanJianGuiZongSwordEntity extends EntityAbstractSummonedSword {

    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(
            WanJianGuiZongSwordEntity.class, EntityDataSerializers.FLOAT
    );
    
    private static final EntityDataAccessor<Vector3f> TARGET_OFFSET = SynchedEntityData.defineId(
            WanJianGuiZongSwordEntity.class, EntityDataSerializers.VECTOR3
    );

    public WanJianGuiZongSwordEntity(EntityType<? extends Projectile> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.setPierce((byte) 0);
        this.setNoGravity(true);
    }

    /** 幻影剑并发预算：直接数当前存活的召唤剑（5 tick 缓存），超限则跳过生成。 */
    private static int cachedLive = -1;
    private static long cachedTick = Long.MIN_VALUE;
    private static Level cachedLevel;

    public static boolean overCap(Level level, int cap) {
        if (level == null || level.isClientSide) return false;
        long now = level.getGameTime();
        if (cachedLevel != level || cachedLive < 0 || now - cachedTick >= 5) {
            int n = 0;
            if (level instanceof ServerLevel serverLevel) {
                n = serverLevel.getEntities(EntityTypeTest.forClass(WanJianGuiZongSwordEntity.class), e -> e.isAlive()).size()
                        + serverLevel.getEntities(EntityTypeTest.forClass(SenbonzakuraSwordEntity.class), e -> e.isAlive()).size();
            }
            cachedLive = n;
            cachedTick = now;
            cachedLevel = level;
        }
        return cachedLive >= cap;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPEED, 1.5f);
        builder.define(TARGET_OFFSET, new Vector3f(0, 0, 0));
    }

    public void setSpeed(float speed) {
        this.entityData.set(SPEED, speed);
    }

    public float getSpeed() {
        return this.entityData.get(SPEED);
    }

    public void setTargetOffset(Vec3 offset) {
        this.entityData.set(TARGET_OFFSET, new Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
    }

    public Vec3 getTargetOffset() {
        Vector3f v = this.entityData.get(TARGET_OFFSET);
        return new Vec3(v.x, v.y, v.z);
    }

    public void fireAt(LivingEntity target) {
        Vec3 targetPos = target.getEyePosition();
        Vec3 startPos = this.position();
        Vec3 direction = targetPos.subtract(startPos).normalize();
        this.shoot(direction.x, direction.y, direction.z, getSpeed(), 0.5f);
        this.setIsCritical(true);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (target instanceof LivingEntity) {
            KnockBacks.cancel.action.accept((LivingEntity) target);
        }
        super.onHitEntity(result);
    }
}