package com.lisheng.slashexpansion.compat;

import com.lisheng.slashexpansion.config.SlashExpansionConfig;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * Toxic Sword 联动入口（可选依赖，提案来自 MCdestined）。
 *
 * <p>SA 发动时调用 {@link #harvest}，收割玩家周围的动物与水生生物。</p>
 *
 * <p>1.21.1 说明：Toxic Sword 的 NeoForge 1.21.1 构建（1.2.1）尚未携带
 * {@code net.mcreator.toxicsword.api.ToxicSwordAPI}（API 目前只在 1.20.1 线的
 * 1.3.0+ 存在），因此这里用<b>反射</b>调用：兼容层不引用 Toxic Sword 的任何类，
 * 未安装或已安装但 API 尚未提供时静默跳过、模组照常运作；作者发布带 API 的
 * 1.21.1 版后，本联动无需更新 SlashExpansion 即自动生效。</p>
 */
public final class ToxicSwordCompat {

    public static final String MOD_ID = "toxicsword";

    private static final Logger LOGGER = LoggerFactory.getLogger("SlashExpansion/Compat");

    private static volatile boolean apiMissingLogged;

    private ToxicSwordCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /**
     * 收割玩家周围 radius 格内的动物与水生生物。
     *
     * @return 本次杀死的数量；未安装、API 缺失、开关关闭或参数非法时为 0
     */
    public static int harvest(Player player, double radius) {
        if (!SlashExpansionConfig.Compat.toxicSwordHarvest()) return 0;
        double capped = Math.max(0.0D, Math.min(radius, SlashExpansionConfig.Compat.harvestRadius()));
        if (capped <= 0.0D) return 0;
        if (!isLoaded()) return 0;

        try {
            Class<?> api = Class.forName("net.mcreator.toxicsword.api.ToxicSwordAPI");
            Method harvest = api.getMethod("harvest",
                    Player.class, net.minecraft.world.phys.Vec3.class, double.class);
            Object result = harvest.invoke(null, player, player.position(), capped);
            return result instanceof Integer n ? n : 0;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            // 已安装但该构建没有 API（例如 NeoForge 1.2.1）——静默跳过，只记一次
            if (!apiMissingLogged) {
                apiMissingLogged = true;
                LOGGER.info("[SlashExpansion] 已安装 Toxic Sword，但当前版本未提供 ToxicSwordAPI（需要 1.21.1 线的 API 版本），联动暂不生效");
            }
            return 0;
        } catch (Exception e) {
            LOGGER.debug("[SlashExpansion] Toxic Sword 联动调用失败", e);
            return 0;
        }
    }
}