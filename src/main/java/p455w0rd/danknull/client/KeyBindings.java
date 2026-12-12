package p455w0rd.danknull.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;
import p455w0rd.danknull.client.gui.GuiDankNull;

public final class KeyBindings {

    private static final int MIDDLE_MOUSE_BUTTON = -98;
    private static final IKeyConflictContext SORT_CONTEXT = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            final GuiScreen screen = Minecraft.getMinecraft().currentScreen;
            return screen instanceof GuiDankNull && ((GuiDankNull) screen).isMouseInDankArea();
        }

        @Override
        public boolean conflicts(final IKeyConflictContext other) {
            return other == this || other == KeyConflictContext.GUI;
        }
    };

    public static final KeyBinding EXTRACTION = new KeyBinding("key.dankVoid.extractAction", KeyConflictContext.GUI,
            Keyboard.KEY_X, "key.categories.dankVoid");
    public static final KeyBinding PLACEMENT = new KeyBinding("key.dankVoid.placeAction", KeyConflictContext.GUI,
            Keyboard.KEY_P, "key.categories.dankVoid");
    public static final KeyBinding ORE_DICT = new KeyBinding("key.dankVoid.oreDictAction", KeyConflictContext.GUI,
            Keyboard.KEY_O, "key.categories.dankVoid");
    public static final KeyBinding SELECTION = new KeyBinding(
            "key.dankVoid.selectAction", KeyConflictContext.GUI, Keyboard.KEY_C, "key.categories.dankVoid");
    public static final KeyBinding OPEN_DANK = new KeyBinding("key.dankVoid.openDank", KeyConflictContext.IN_GAME,
            Keyboard.KEY_NONE, "key.categories.dankVoid");
    public static final KeyBinding NEXT_ITEM = new KeyBinding("key.dankVoid.nextItem", KeyConflictContext.IN_GAME,
            Keyboard.KEY_NONE, "key.categories.dankVoid");
    public static final KeyBinding PREVIOUS_ITEM = new KeyBinding("key.dankVoid.previousItem",
            KeyConflictContext.IN_GAME,
            Keyboard.KEY_NONE, "key.categories.dankVoid");
    public static final KeyBinding TOGGLE_HUD = new KeyBinding("key.dankVoid.toggleHud", KeyConflictContext.IN_GAME,
            Keyboard.KEY_NONE, "key.categories.dankVoid");
    public static final KeyBinding TOGGLE_SNEAK_CLICK_OPENING = new KeyBinding("key.dankVoid.toggleSneakClickOpening",
            KeyConflictContext.IN_GAME, Keyboard.KEY_NONE, "key.categories.dankVoid");
    public static final KeyBinding SORT = new KeyBinding("key.dankVoid.sort", SORT_CONTEXT,
            MIDDLE_MOUSE_BUTTON,
            "key.categories.dankVoid");
    public static final KeyBinding SORT_ACTION = new KeyBinding("key.dankVoid.sortAction", KeyConflictContext.GUI,
            Keyboard.KEY_S, "key.categories.dankVoid");
    public static final KeyBinding REORDER = new KeyBinding("key.dankVoid.reorder", KeyConflictContext.GUI,
            Keyboard.KEY_M, "key.categories.dankVoid");
    public static final KeyBinding DELETE_SLOT = new KeyBinding("key.dankVoid.deleteSlot", KeyConflictContext.GUI,
            Keyboard.KEY_DELETE, "key.categories.dankVoid");

    public static void register() {
        ClientRegistry.registerKeyBinding(EXTRACTION);
        ClientRegistry.registerKeyBinding(PLACEMENT);
        ClientRegistry.registerKeyBinding(ORE_DICT);
        ClientRegistry.registerKeyBinding(SELECTION);
        ClientRegistry.registerKeyBinding(OPEN_DANK);
        ClientRegistry.registerKeyBinding(NEXT_ITEM);
        ClientRegistry.registerKeyBinding(PREVIOUS_ITEM);
        ClientRegistry.registerKeyBinding(TOGGLE_HUD);
        ClientRegistry.registerKeyBinding(TOGGLE_SNEAK_CLICK_OPENING);
        ClientRegistry.registerKeyBinding(SORT);
        ClientRegistry.registerKeyBinding(SORT_ACTION);
        ClientRegistry.registerKeyBinding(REORDER);
        ClientRegistry.registerKeyBinding(DELETE_SLOT);
    }

    public static boolean isExtractionHeld() {
        return isActionHeld(EXTRACTION);
    }

    public static boolean isPlacementHeld() {
        return isActionHeld(PLACEMENT);
    }

    public static boolean isOreDictHeld() {
        return isActionHeld(ORE_DICT);
    }

    public static boolean isSelectionHeld() {
        return isActionHeld(SELECTION);
    }

    public static boolean isSorttActionHeld() {
        return isActionHeld(SORT_ACTION);
    }

    public static boolean isReorderHeld() {
        return isActionHeld(REORDER);
    }

    public static boolean isDeleteSlotHeld() {
        return isActionHeld(DELETE_SLOT);
    }

    private static boolean isActionHeld(final KeyBinding binding) {
        final KeyModifier modifier = binding.getKeyModifier();
        return GameSettings.isKeyDown(binding)
                && (modifier == KeyModifier.NONE || modifier.isActive(binding.getKeyConflictContext()));
    }
}
