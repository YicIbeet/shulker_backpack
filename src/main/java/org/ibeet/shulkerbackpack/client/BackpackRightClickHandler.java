package org.ibeet.shulkerbackpack.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.SBPPacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import org.ibeet.shulkerbackpack.ShulkerBackpackAddon;

/**
 * Opens Sophisticated Backpacks backpack items with a right click inside container screens.
 *
 * <p>Covered slots: the player's main inventory / hotbar, offhand and chestplate slots;
 * functional Curios slots (when Curios is installed); and nested backpacks in a backpack
 * storage grid. The actual open is still performed by Sophisticated Backpacks' server-side
 * {@code BackpackOpenMessage} handling; this class only sends the existing message from the
 * client, so no server-side code is added.</p>
 *
 * <p>The action is intentionally skipped when the cursor carries an item (to keep vanilla
 * right-click placement / SB's right-click stash) and when Shift is held (to keep vanilla
 * quick-move).</p>
 */
@Mod.EventBusSubscriber(
        modid = ShulkerBackpackAddon.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT)
public final class BackpackRightClickHandler {

    private static final int RIGHT_BUTTON = 1;
    private static final int CHESTPLATE_INVENTORY_SLOT = 38;
    private static final int OFFHAND_INVENTORY_SLOT = 40;
    private static final int MAIN_INVENTORY_SLOT_END = 36;

    private BackpackRightClickHandler() {
    }

    @SubscribeEvent
    public static void onMouseClicked(ScreenEvent.MouseClickedEvent.Pre event) {
        if (event.getButton() != RIGHT_BUTTON) {
            return;
        }
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        if (screen.hasShiftDown() || !screen.getMenu().getCarried().isEmpty()) {
            return;
        }

        Slot slot = screen.getSlotUnderMouse();
        if (slot == null) {
            return;
        }
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof BackpackItem)) {
            return;
        }

        if (slot.container instanceof Inventory) {
            String handlerName = playerInventoryHandlerName(slot.getSlotIndex());
            if (handlerName != null) {
                open(new BackpackOpenMessage(slot.getSlotIndex(), "", handlerName));
                event.setCanceled(true);
                return;
            }
        }

        if (screen instanceof BackpackScreen
                && screen.getMenu() instanceof BackpackContainer container
                && container.isStorageInventorySlot(slot.getSlotIndex())
                && stack.getCount() == 1) {
            open(new BackpackOpenMessage(slot.getSlotIndex()));
            event.setCanceled(true);
            return;
        }

        if (ModList.get().isLoaded("curios") && CuriosClientCompat.tryOpenFromCurioSlot(slot)) {
            event.setCanceled(true);
        }
    }

    private static String playerInventoryHandlerName(int slotIndex) {
        if (slotIndex == CHESTPLATE_INVENTORY_SLOT) {
            return PlayerInventoryProvider.ARMOR_INVENTORY;
        }
        if (slotIndex == OFFHAND_INVENTORY_SLOT) {
            return PlayerInventoryProvider.OFFHAND_INVENTORY;
        }
        if (slotIndex >= 0 && slotIndex < MAIN_INVENTORY_SLOT_END) {
            return PlayerInventoryProvider.MAIN_INVENTORY;
        }
        return null;
    }

    private static void open(BackpackOpenMessage message) {
        SBPPacketHandler.INSTANCE.sendToServer(message);
    }
}
