package p455w0rd.danknull.client;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import p455w0rd.danknull.DankNull;
import p455w0rd.danknull.core.CommonProxy;
import p455w0rd.danknull.core.config.Config;
import p455w0rd.danknull.core.integration.ModIntegration;
import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.items.ItemDankNull;
import p455w0rd.danknull.network.PacketHandler;
import p455w0rd.danknull.network.PacketHeldSelection;
import p455w0rd.danknull.network.PacketHeldSelection.Action;
import p455w0rd.danknull.network.PacketOpenGui;

@Mod.EventBusSubscriber(modid = DankNull.MOD_ID, value = Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(final FMLPreInitializationEvent e) {
        super.preInit(e);
        KeyBindings.register();
    }

    @Override
    public void postInit(final FMLPostInitializationEvent e) {
        super.postInit(e);
        ModIntegration.postInit();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRawMouseInput(final MouseEvent event) {
        final Minecraft mc = Minecraft.getMinecraft();
        if (event.getButton() >= 0 && event.isButtonstate() && tryPickDankBlock(mc, event.getButton() - 100)) {
            event.setCanceled(true);
            return;
        }

        final EntityPlayerSP player = mc.player;
        final int wheel = event.getDwheel();
        if (wheel == 0 || mc.currentScreen != null || player == null || !player.isSneaking() || player.isSpectator()) {
            return;
        }

        if (cycleSelection(player, wheel < 0)) {
            event.setCanceled(true);
        }
    }

    private static boolean cycleSelection(final EntityPlayerSP player, final boolean forward) {
        final int slot = getHeldDankSlot(player);
        final DankNullHandler handler = ItemDankNull.getHandler(player.inventory.getStackInSlot(slot));
        final boolean onlyCycleBlocks = Config.Legacy.onlyCycleBlocks;
        if (handler == null || handler.getNextSelectedSlot(forward, onlyCycleBlocks) < 0) {
            return false;
        }
        PacketHandler.sendToServer(new PacketHeldSelection(slot, forward ? Action.NEXT : Action.PREVIOUS,
                onlyCycleBlocks));
        return true;
    }

    @SubscribeEvent
    public static void onMouseInput(final InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButton() >= 0 && Mouse.getEventButtonState()) {
            handleInput(Mouse.getEventButton() - 100);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyInput(final InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState()) {
            final int key = Keyboard.getEventKey();
            final int keyCode = key == 0 ? Keyboard.getEventCharacter() + 256 : key;
            final Minecraft mc = Minecraft.getMinecraft();
            if (tryPickDankBlock(mc, keyCode)) {
                mc.gameSettings.keyBindPickBlock.isPressed();
            } else {
                handleInput(keyCode);
            }
        }
    }

    private static void handleInput(final int keyCode) {
        if (KeyBindings.TOGGLE_HUD.isActiveAndMatches(keyCode) && KeyBindings.TOGGLE_HUD.isPressed()) {
            Config.Hud.setShow(!Config.Hud.show);
            return;
        }

        final boolean next = KeyBindings.NEXT_ITEM.isActiveAndMatches(keyCode)
                && KeyBindings.NEXT_ITEM.isPressed();
        if (next || (KeyBindings.PREVIOUS_ITEM.isActiveAndMatches(keyCode)
                && KeyBindings.PREVIOUS_ITEM.isPressed())) {
            final EntityPlayerSP player = Minecraft.getMinecraft().player;
            if (player != null && !player.isSpectator()) {
                cycleSelection(player, next);
            }
            return;
        }

        if (KeyBindings.OPEN_DANK.isActiveAndMatches(keyCode) && KeyBindings.OPEN_DANK.isPressed()) {
            final Minecraft mc = Minecraft.getMinecraft();
            final EntityPlayerSP player = mc.player;
            if (player != null && mc.currentScreen == null && mc.inGameHasFocus) {
                final int slot = getOpenDankSlot(player);
                if (slot >= 0) {
                    PacketHandler.sendToServer(new PacketOpenGui(slot, player.inventoryContainer.windowId));
                }
            }
            return;
        }

        if (KeyBindings.TOGGLE_SNEAK_CLICK_OPENING.isActiveAndMatches(keyCode)
                && KeyBindings.TOGGLE_SNEAK_CLICK_OPENING.isPressed()) {
            final EntityPlayerSP player = Minecraft.getMinecraft().player;
            if (player != null) {
                final boolean enabled = !Config.Misc.sneakClickOpening;
                Config.Misc.setSneakClickOpening(enabled);
                player.sendStatusMessage(new TextComponentTranslation("message.dankVoid.sneakClickOpening",
                        new TextComponentTranslation(enabled ? "tooltip.dankVoid.value.enabled"
                                : "tooltip.dankVoid.value.disabled")),
                        true);
            }
        }
    }

    private static boolean tryPickDankBlock(final Minecraft mc, final int keyCode) {
        final EntityPlayerSP player = mc.player;
        final RayTraceResult target = mc.objectMouseOver;
        if (!mc.gameSettings.keyBindPickBlock.isActiveAndMatches(keyCode) || mc.currentScreen != null
                || !mc.inGameHasFocus
                || player == null || player.isSpectator() || player.isHandActive()
                || target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return false;
        }

        final int heldSlot = getHeldDankSlot(player);
        final DankNullHandler handler = ItemDankNull.getHandler(player.inventory.getStackInSlot(heldSlot));
        if (handler == null) {
            return false;
        }

        final BlockPos pos = target.getBlockPos();
        final IBlockState state = player.world.getBlockState(pos);
        final ItemStack stack = state.getBlock().getPickBlock(state, target, player.world, pos, player);
        final int slot = handler.findSlot(stack);
        if (slot < 0) {
            return false;
        }

        PacketHandler.sendToServer(new PacketHeldSelection(heldSlot, Action.PICK_BLOCK, slot));
        return true;
    }

    private static int getOpenDankSlot(final EntityPlayerSP player) {
        final int heldSlot = getHeldDankSlot(player);
        if (player.inventory.getStackInSlot(heldSlot).getItem() instanceof ItemDankNull) {
            return heldSlot;
        }
        for (int slot = 0; slot < player.inventory.mainInventory.size(); slot++) {
            if (player.inventory.getStackInSlot(slot).getItem() instanceof ItemDankNull) {
                return slot;
            }
        }
        return -1;
    }

    private static int getHeldDankSlot(final EntityPlayerSP player) {
        return player.getHeldItemMainhand().getItem() instanceof ItemDankNull
                ? player.inventory.currentItem
                : ItemDankNull.OFFHAND_SLOT;
    }

    @SubscribeEvent
    public static void onClientDisconnect(final FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(() -> Config.Client.clearServerSettings(event.getManager()));
    }
}
