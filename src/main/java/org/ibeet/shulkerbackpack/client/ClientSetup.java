package org.ibeet.shulkerbackpack.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import org.ibeet.shulkerbackpack.ModContent;
import org.ibeet.shulkerbackpack.ShulkerBackpackAddon;
import org.ibeet.shulkerbackpack.ShulkerBackpackColors;

/**
 * Registers item / block colors for the two custom backpacks.
 *
 * <p>Sophisticated Backpacks only registers color handlers for its six native items
 * and blocks, so custom backpacks must provide handlers for their own items and blocks.</p>
 */
@Mod.EventBusSubscriber(
        modid = ShulkerBackpackAddon.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Both custom blocks use alpha-cutout textures. SB only registers its own six
        // blocks, so without these calls the placed model paints transparent pixels black.
        ItemBlockRenderTypes.setRenderLayer(ModContent.SHULKER_BACKPACK_BLOCK.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModContent.LARGE_SHULKER_BACKPACK_BLOCK.get(), RenderType.cutout());
        if (ModList.get().isLoaded("curios")) {
            CuriosClientCompat.registerRenderers();
        }
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().register((stack, tintIndex) -> {
            if (tintIndex > 1 || !(stack.getItem() instanceof BackpackItem)) {
                return -1;
            }
            return stack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance())
                    .map(wrapper -> colorFor(wrapper, tintIndex))
                    .orElse(defaultColor(tintIndex));
        }, ModContent.SHULKER_BACKPACK.get(), ModContent.LARGE_SHULKER_BACKPACK.get());
    }

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().register((state, level, pos, tintIndex) -> {
            if (tintIndex > 1) {
                return -1;
            }
            if (level != null && pos != null) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof BackpackBlockEntity backpack) {
                    return colorFor(backpack.getBackpackWrapper(), tintIndex);
                }
            }
            return defaultColor(tintIndex);
        }, ModContent.SHULKER_BACKPACK_BLOCK.get(), ModContent.LARGE_SHULKER_BACKPACK_BLOCK.get());
    }

    private static int colorFor(IBackpackWrapper wrapper, int tintIndex) {
        if (tintIndex == 0) {
            return wrapper.getMainColor();
        }
        if (tintIndex == 1) {
            return wrapper.getAccentColor();
        }
        return -1;
    }

    private static int defaultColor(int tintIndex) {
        if (tintIndex == 0) {
            return ShulkerBackpackColors.DEFAULT_MAIN_COLOR;
        }
        if (tintIndex == 1) {
            return ShulkerBackpackColors.DEFAULT_ACCENT_COLOR;
        }
        return -1;
    }
}
