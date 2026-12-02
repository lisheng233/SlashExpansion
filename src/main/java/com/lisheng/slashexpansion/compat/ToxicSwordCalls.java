package com.lisheng.slashexpansion.compat;

import net.mcreator.toxicsword.api.ToxicSwordAPI;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 唯一允许 import Toxic Sword 的类（提案要求）。
 *
 * <p>只在 {@link ToxicSwordCompat#isLoaded()} 为 true 后才会被触及，
 * 未安装 Toxic Sword 时本类不会被类加载。</p>
 */
final class ToxicSwordCalls {

    private ToxicSwordCalls() {
    }

    static int harvest(Player player, double radius) {
        return ToxicSwordAPI.harvest(player, player.position(), radius);
    }
}