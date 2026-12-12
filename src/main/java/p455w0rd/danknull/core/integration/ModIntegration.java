package p455w0rd.danknull.core.integration;

import net.minecraftforge.fml.common.Loader;
import p455w0rd.danknull.DankNull;
import net.minecraftforge.fml.common.event.FMLInterModComms;
import p455w0rd.danknull.inventory.slot.SlotDankNull;

/**
 * @author p455w0rd
 */
public class ModIntegration {

    public static void preInit() {
        if (Loader.isModLoaded("theoneprobe")) {
            TOP.init();
            DankNull.log.info("The One Probe integration: Enabled");
        }

        // forcefully blacklist dank in cpw's Inventory Sorter to prevent dank
        // corruption
        FMLInterModComms.sendMessage("inventorysorter", "slotblacklist",
                SlotDankNull.class.getName());
    }

    public static void init() {
        if (Loader.isModLoaded("waila")) {
            WAILA.init();
            DankNull.log.info("Waila Integation: Enabled");
        }
    }

    public static void postInit() {
        if (Loader.isModLoaded("mousetweaks")) {
            MouseTweaks.init();
            DankNull.log.info("Mouse Tweaks integration: Enabled");
        }

        if (Loader.isModLoaded("itemscroller")) {
            ItemScroller.blackListSlots();
            DankNull.log.info("Item Scroller integration: Enabled");
        }

        if (Loader.isModLoaded("bogosorter") && Loader.isModLoaded("modularui")) {
            BogoSorter.init();
            DankNull.log.info("BogoSorter integration: Enabled");
        }
    }

}
