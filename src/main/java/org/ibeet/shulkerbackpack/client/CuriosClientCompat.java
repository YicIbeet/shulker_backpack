package org.ibeet.shulkerbackpack.client;

import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.curios.BackpackCurioRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.SBPPacketHandler;
import org.ibeet.shulkerbackpack.ModContent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/**
 * Curios-only client integration: the on-back renderers and the right-click open path.
 *
 * <p>Sophisticated Backpacks only registers its six native items. This class is
 * loaded only when Curios is present; {@code CuriosRendererRegistry.load()} runs
 * later during {@code EntityRenderersEvent.AddLayers}.</p>
 */
public final class CuriosClientCompat {

    private static final String CURIOS_HANDLER = "curios";

    private CuriosClientCompat() {
    }

    public static void registerRenderers() {
        CuriosRendererRegistry.register(ModContent.SHULKER_BACKPACK.get(), BackpackCurioRenderer::new);
        CuriosRendererRegistry.register(ModContent.LARGE_SHULKER_BACKPACK.get(), BackpackCurioRenderer::new);
    }

    public static boolean tryOpenFromCurioSlot(Slot slot) {
        if (!(slot instanceof CurioSlot curioSlot) || slot instanceof CosmeticCurioSlot) {
            return false;
        }
        SBPPacketHandler.INSTANCE.sendToServer(
                new BackpackOpenMessage(curioSlot.getSlotIndex(), curioSlot.getIdentifier(), CURIOS_HANDLER));
        return true;
    }
}
