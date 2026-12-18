package org.ibeet.shulkerbackpack.mixin;

import java.util.Arrays;

import net.minecraft.world.level.block.Block;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import org.ibeet.shulkerbackpack.ModContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Adds the two custom backpack blocks to Sophisticated Backpacks' block entity type.
 *
 * <p>1.18.2 Forge does not expose an addValidBlock API for BlockEntityType, and
 * BackpackBlockEntity's constructor hardcodes {@code ModBlocks.BACKPACK_TILE_TYPE}.
 * We therefore append our block to the array passed to BlockEntityType.Builder.of.
 * The lambda name is version-specific; both official and SRG method names are listed
 * so the injection works in dev and in the reobfuscated production jar.</p>
 */
@Mixin(ModBlocks.class)
public abstract class BackpackTileTypeMixin {

    private static final String OF_OFFICIAL =
            "Lnet/minecraft/world/level/block/entity/BlockEntityType$Builder;of("
                    + "Lnet/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier;"
                    + "[Lnet/minecraft/world/level/block/Block;)"
                    + "Lnet/minecraft/world/level/block/entity/BlockEntityType$Builder;";
    private static final String OF_SRG =
            "Lnet/minecraft/world/level/block/entity/BlockEntityType$Builder;m_155273_("
                    + "Lnet/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier;"
                    + "[Lnet/minecraft/world/level/block/Block;)"
                    + "Lnet/minecraft/world/level/block/entity/BlockEntityType$Builder;";

    @ModifyArg(
            method = "lambda$static$1",
            at = @At(value = "INVOKE", target = OF_OFFICIAL),
            index = 1,
            remap = false,
            require = 0)
    private static Block[] addShulkerBackpackDev(Block[] blocks) {
        return append(blocks);
    }

    @ModifyArg(
            method = "lambda$static$1",
            at = @At(value = "INVOKE", target = OF_SRG),
            index = 1,
            remap = false,
            require = 0)
    private static Block[] addShulkerBackpackProd(Block[] blocks) {
        return append(blocks);
    }

    private static Block[] append(Block[] blocks) {
        Block[] result = Arrays.copyOf(blocks, blocks.length + 2);
        result[blocks.length] = ModContent.SHULKER_BACKPACK_BLOCK.get();
        result[blocks.length + 1] = ModContent.LARGE_SHULKER_BACKPACK_BLOCK.get();
        return result;
    }
}
