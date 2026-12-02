package com.lisheng.slashexpansion.util;

import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 幻影剑并发预算：限制同一时刻存活的召唤剑实体总数。
 *
 * <p>SlashBlade 的召唤剑基类每 tick 对每把剑做「方块射线检测 + 实体射线检测」，
 * 数量一多（万剑归宗最高 256 把、配置上限曾到 4096）就会把 TPS 吃光，
 * 玩家表现为服务器卡死。生成前检查这个计数，超限就跳过该把剑。</p>
 *
 * <p>计数规则：实体构造时 +1（含区块重载），从世界移除时 -1，
 * 存档/卸载/重载循环净变化为零；下限钳在 0 防止极端情况下漂移成负数。</p>
 */
public final class PhantomSwordTracker {

    private static final AtomicInteger LIVE = new AtomicInteger();

    public static int live() {
        return LIVE.get();
    }

    public static boolean overCap(int cap) {
        return LIVE.get() >= cap;
    }

    public static void onCreated(Level level) {
        if (level != null && !level.isClientSide) {
            LIVE.incrementAndGet();
        }
    }

    public static void onRemoved(Level level) {
        if (level != null && !level.isClientSide) {
            LIVE.updateAndGet(current -> Math.max(0, current - 1));
        }
    }

    private PhantomSwordTracker() {
    }
}