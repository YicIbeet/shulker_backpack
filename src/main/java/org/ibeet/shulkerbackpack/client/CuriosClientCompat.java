package org.ibeet.shulkerbackpack.client;

import net.p3pp3rf1y.sophisticatedbackpacks.compat.curios.BackpackCurioRenderer;
import org.ibeet.shulkerbackpack.ModContent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

/**
 * Registers the on-back Curios renderer for both custom backpacks.
 *
 * <p>Sophisticated Backpacks only registers its six native items. This class is
 * loaded only when Curios is present; {@code CuriosRendererRegistry.load()} runs
 * later during {@code EntityRenderersEvent.AddLayers}.</p>
 */
public final class CuriosClientCompat {

    private CuriosClientCompat() {
    }

    public static void registerRenderers() {
        CuriosRendererRegistry.register(ModContent.SHULKER_BACKPACK.get(), BackpackCurioRenderer::new);
        CuriosRendererRegistry.register(ModContent.LARGE_SHULKER_BACKPACK.get(), BackpackCurioRenderer::new);
    }
}
