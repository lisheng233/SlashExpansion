package com.lisheng.slashexpansion.compat;

import com.lisheng.slashexpansion.config.SlashExpansionConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

/**
 * Toxic Sword 联动入口（可选依赖，提案来自 MCdestined）。
 *
 * <p>SA 发动时调用 {@link #harvest}，收割玩家周围的动物与水生生物。
 * 只有本类允许检查 ModList；真正引用 Toxic Sword 类的代码全部隔离在
 * {@link ToxicSwordCalls} 里，未安装 Toxic Sword 时不会触发类加载。</p>
 */
public final class ToxicSwordCompat {

    /** Toxic Sword 的 Mod ID。 */
    public static final String MOD_ID = "toxicsword";

    private ToxicSwordCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /**
     * 收割玩家周围 radius 格内的动物与水生生物。
     *
     * @return 本次杀死的数量；未安装 Toxic Sword、开关关闭或参数非法时为 0
     */
    public static int harvest(Player player, double radius) {
        if (!SlashExpansionConfig.Compat.toxicSwordHarvest()) return 0;
        double capped = Math.max(0.0D, Math.min(radius, SlashExpansionConfig.Compat.harvestRadius()));
        if (capped <= 0.0D) return 0;
        if (!isLoaded()) return 0;
        return ToxicSwordCalls.harvest(player, capped);
    }
}