package org.ibeet.shulkerbackpack.mixin;

import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackModelManager;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.IBackpackModel;
import org.ibeet.shulkerbackpack.ModContent;
import org.ibeet.shulkerbackpack.client.LargeShulkerBackpackModel;
import org.ibeet.shulkerbackpack.client.ShulkerBackpackModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Returns the custom on-back models for the two shulker backpacks.
 *
 * <p>Injecting at the provider lookup keeps the provider registered by
 * Sophisticated Backpacks (or by an addon such as Sophisticated Backpacks VH)
 * intact for all other backpack items.</p>
 */
@Mixin(BackpackModelManager.class)
public abstract class BackpackModelManagerMixin {

    @Inject(method = "getBackpackModel", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shulkerBackpack$useCustomModel(Item backpackItem, CallbackInfoReturnable<IBackpackModel> cir) {
        if (!ModContent.isShulkerBackpack(backpackItem)) {
            return;
        }
        if (backpackItem == ModContent.SHULKER_BACKPACK.get()) {
            cir.setReturnValue(ShulkerBackpackModel.getInstance());
        } else {
            cir.setReturnValue(LargeShulkerBackpackModel.getInstance());
        }
    }
}
