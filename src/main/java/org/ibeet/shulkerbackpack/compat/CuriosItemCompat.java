package org.ibeet.shulkerbackpack.compat;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.ibeet.shulkerbackpack.ModContent;
import org.ibeet.shulkerbackpack.ShulkerBackpackAddon;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.type.capability.ICurio;

/**
 * Optional Curios item capability for the two custom backpacks.
 *
 * <p>Loaded only when Curios is installed. The renderer registration lives in
 * {@code client.CuriosClientCompat}; this part is common-side.</p>
 */
public final class CuriosItemCompat {

    private CuriosItemCompat() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, CuriosItemCompat::onAttachCapabilities);
    }

    private static void onAttachCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        final ItemStack stack = event.getObject();
        Item item = stack.getItem();
        if (!ModContent.isShulkerBackpack(item)) {
            return;
        }
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        if (itemId == null) {
            return;
        }

        event.addCapability(new ResourceLocation(ShulkerBackpackAddon.MOD_ID, itemId.getPath() + "_curios"),
                new ICapabilityProvider() {
                    @Nonnull
                    @Override
                    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
                        return CuriosCapability.ITEM.orEmpty(cap,
                                LazyOptional.of(() -> (ICurio) () -> stack));
                    }
                });
    }
}
