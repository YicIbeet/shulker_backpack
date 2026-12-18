package org.ibeet.shulkerbackpack;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

/**
 * Mod content registration.
 *
 * <p>Both items reuse Sophisticated Backpacks' backpack implementation. Sizes:
 * Shulker Backpack = 45 slots / 4 upgrades;
 * Large Shulker Backpack = 72 slots / 6 upgrades.
 * The GUI uses Sophisticated Backpacks' default layout (9 columns; 45 slots is 5 rows,
 * 72 slots is 8 rows).</p>
 */
public final class ModContent {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ShulkerBackpackAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ShulkerBackpackAddon.MOD_ID);

    public static final RegistryObject<BackpackBlock> SHULKER_BACKPACK_BLOCK =
            BLOCKS.register("shulker_backpack", () -> new ShulkerBackpackBlock(12000.0F,
                    Block.box(4.0D, 0.0D, 5.0D, 12.0D, 10.0D, 12.0D)));
    public static final RegistryObject<BackpackBlock> LARGE_SHULKER_BACKPACK_BLOCK =
            BLOCKS.register("large_shulker_backpack", () -> new ShulkerBackpackBlock(12000.0F,
                    Block.box(3.0D, 0.0D, 4.0D, 13.0D, 13.0D, 12.0D)));

    public static final RegistryObject<BackpackItem> SHULKER_BACKPACK =
            ITEMS.register("shulker_backpack", () -> new BackpackItem(
                    () -> 45,
                    () -> 4,
                    SHULKER_BACKPACK_BLOCK::get,
                    Item.Properties::fireResistant));

    public static final RegistryObject<BackpackItem> LARGE_SHULKER_BACKPACK =
            ITEMS.register("large_shulker_backpack", () -> new BackpackItem(
                    () -> 72,
                    () -> 6,
                    LARGE_SHULKER_BACKPACK_BLOCK::get,
                    Item.Properties::fireResistant));

    private ModContent() {
    }

    public static boolean isShulkerBackpack(Item item) {
        return item == SHULKER_BACKPACK.get() || item == LARGE_SHULKER_BACKPACK.get();
    }

    public static boolean isShulkerBackpack(ItemStack stack) {
        return !stack.isEmpty() && isShulkerBackpack(stack.getItem());
    }
}
