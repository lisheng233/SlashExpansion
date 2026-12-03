package com.lisheng.slashexpansion.specialattack;

import com.lisheng.slashexpansion.compat.ToxicSwordCompat;
import com.lisheng.slashexpansion.config.SlashExpansionConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 毒性收割（Toxic Harvest）—— Toxic Sword 联动专属 SA。
 *
 * <p>提案来自 MCdestined：发动时调用 Toxic Sword API，收割施法者周围的
 * 动物与水生生物。设计约束（与其它 12 个 SA 不同）：</p>
 * <ul>
 *   <li><b>无索敌要求</b>：没有锁定敌人也能释放（空放也会收割周围动物）；</li>
 *   <li><b>合成获取</b>：对应的耀魂宝珠只能合成，不进入结构宝箱战利品池；</li>
 *   <li>伤害结算完全交给 Toxic Sword API（每目标 252 点玩家攻击伤害），
 *       未安装 Toxic Sword 时本 SA 无伤害效果。</li>
 * </ul>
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