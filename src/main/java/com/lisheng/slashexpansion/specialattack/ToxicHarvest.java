package com.lisheng.slashexpansion.specialattack;

import com.lisheng.slashexpansion.compat.ToxicSwordCompat;
import com.lisheng.slashexpansion.config.SlashExpansionConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 毒性收割（Toxic Harvest）—— Toxic Sword 联动专属 SA。
 *
 * <p>无索敌要求（空放也生效）、合成获取（不进宝箱池）、
 * 伤害结算完全交给 Toxic Sword API。</p>
 */
public final class ToxicHarvest {

    private ToxicHarvest() {
    }

    public static void doSlash(LivingEntity entity, boolean critical, double damage) {
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Player player)) return;
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        double radius = SlashExpansionConfig.Sa.ToxicHarvest.radius();

        // 收割（Toxic Sword API：动物与水生生物，每目标 252 点玩家攻击伤害）
        ToxicSwordCompat.harvest(player, radius);

        // 结算特效
        com.lisheng.slashexpansion.vfx.SaVfx.toxicHarvest(serverLevel, player, (int) radius);
    }
}