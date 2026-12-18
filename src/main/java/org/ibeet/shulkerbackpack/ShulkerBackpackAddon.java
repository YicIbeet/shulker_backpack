package org.ibeet.shulkerbackpack;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.ibeet.shulkerbackpack.compat.CuriosItemCompat;
import org.slf4j.Logger;

/**
 * 精妙背包：潜影背包附属（Sophisticated Backpacks: Shulker Backpack Addon）。
 *
 * <p>1.18.2 / Forge 40.3.11。复用精妙背包的 {@code BackpackItem} / {@code BackpackBlock}
 * 注册自定义大小的 {@code shulker_backpack:shulker_backpack}；方块实体类型和客户端模型表
 * 由 mixin 接入精妙背包内部。</p>
 */
@Mod(ShulkerBackpackAddon.MOD_ID)
public final class ShulkerBackpackAddon {

    public static final String MOD_ID = "shulker_backpack";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ShulkerBackpackAddon() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContent.BLOCKS.register(modBus);
        ModContent.ITEMS.register(modBus);

        if (ModList.get().isLoaded("curios")) {
            CuriosItemCompat.register();
        }

        LOGGER.info("[shulker_backpack] v{} loaded - Sophisticated Backpacks addon",
                ShulkerBackpackMetadata.MOD_VERSION);
    }
}
