package org.ibeet.shulkerbackpack.mixin;

import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import org.ibeet.shulkerbackpack.ModContent;
import org.ibeet.shulkerbackpack.ShulkerBackpackColors;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives the two shulker backpacks a purple default tint without touching the
 * default colors of any Sophisticated Backpacks native backpack.
 *
 * <p>The fallback only applies to our items and only when the corresponding
 * color tag is absent; an existing {@code clothColor}/{@code borderColor}
 * value always wins. This changes the default appearance without writing NBT.</p>
 */
@Mixin(BackpackWrapper.class)
public abstract class BackpackWrapperColorMixin {

    @Shadow
    @Final
    private ItemStack backpack;

    @Inject(method = "getMainColor", at = @At("HEAD"), cancellable = true, remap = false)
    private void shulkerBackpack$defaultMainColor(CallbackInfoReturnable<Integer> cir) {
        if (ModContent.isShulkerBackpack(this.backpack) && !hasInt(this.backpack, "clothColor")) {
            cir.setReturnValue(ShulkerBackpackColors.DEFAULT_MAIN_COLOR);
        }
    }

    @Inject(method = "getAccentColor", at = @At("HEAD"), cancellable = true, remap = false)
    private void shulkerBackpack$defaultAccentColor(CallbackInfoReturnable<Integer> cir) {
        if (ModContent.isShulkerBackpack(this.backpack) && !hasInt(this.backpack, "borderColor")) {
            cir.setReturnValue(ShulkerBackpackColors.DEFAULT_ACCENT_COLOR);
        }
    }

    private static boolean hasInt(ItemStack stack, String key) {
        return stack.getTag() != null && stack.getTag().contains(key, Tag.TAG_INT);
    }
}
