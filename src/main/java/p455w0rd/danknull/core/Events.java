package p455w0rd.danknull.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.RegistryEvent.MissingMappings.Mapping;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import p455w0rd.danknull.DankNull;
import p455w0rd.danknull.client.gui.GuiDankNull;
import p455w0rd.danknull.container.ContainerDankNull;
import p455w0rd.danknull.core.config.Config;
import p455w0rd.danknull.items.ItemDankNull;
import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.items.DankItems;

import java.util.List;

@EventBusSubscriber(modid = DankNull.MOD_ID)
public class Events {

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onModelRegister(final ModelRegistryEvent event) {
        for (final Item item : DankItems.getItems()) {
            if (item != DankItems.DANKNULL_DOCK_ITEM) {
                ModelLoader.setCustomModelResourceLocation(
                        item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
    }

    // TODO: Possibly remove this?
    // Possibly move to a new file, like GuiEvents?
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void renderOverlayEvent(final RenderGameOverlayEvent event) {
        if (Minecraft.getMinecraft().currentScreen instanceof GuiDankNull
                && event.getType() == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(final EntityItemPickupEvent event) {
        final EntityPlayer player = event.getEntityPlayer();
        final EntityItem entity = event.getItem();
        final ItemStack entityStack = entity.getItem();

        if (entityStack.isEmpty() || !(player instanceof EntityPlayerMP)
        // Demagnetize integration
                || entity.getEntityData().hasKey("PreventRemoteMovement")) {
            return;
        }

        // implement vanilla's EntityStack ownership rules for picking up expiring items
        final String owner = entity.getOwner();
        if (owner != null && entity.lifespan - entity.getAge() > 200 && !owner.equals(player.getName())) {
            return;
        }

        ItemStack remaining = entityStack.copy();
        boolean matchedDank = false;

        final InventoryPlayer inventory = player.inventory;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            final DankNullHandler handler = ItemDankNull.getHandler(inventory.getStackInSlot(slot));
            if (handler == null) {
                continue;
            }
            final List<Integer> matchingSlots = handler.findInsertionSlots(remaining);
            if (!matchingSlots.isEmpty()) {
                matchedDank = true;
                remaining = handler.insertIntoMatchingSlots(matchingSlots, remaining);
            }

            if (remaining.isEmpty()) {
                break;
            }
        }

        if (matchedDank) {
            entityStack.setCount(0);
            event.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(final PlayerLoggedOutEvent event) {
        final Container container = event.player.openContainer;
        if (container instanceof ContainerDankNull) {
            ((ContainerDankNull) container).setAutoSortPaused(false);
        }
    }

    @SubscribeEvent
    public static void updateMappings(final RegistryEvent.MissingMappings<Item> event) {
        for (final Mapping<Item> mapping : event.getAllMappings()) {
            final String modId = mapping.key.getNamespace();
            final String regPath = mapping.key.getPath();
            if (modId.equals(DankNull.MOD_ID)) {
                if (regPath.equals("dank_null")) {
                    mapping.remap(DankItems.REDSTONE_DANKNULL);
                } else if (regPath.equals("dank_null_panel")) {
                    mapping.remap(DankItems.REDSTONE_PANEL);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onConfigChange(final ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(DankNull.MOD_ID)) {
            Config.sync();
        }
    }
}
