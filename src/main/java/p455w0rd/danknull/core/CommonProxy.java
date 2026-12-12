package p455w0rd.danknull.core;

import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import p455w0rd.danknull.blocks.BlockDankNullDock;
import p455w0rd.danknull.blocks.tiles.TileDankNullDock;
import p455w0rd.danknull.core.config.Config;
import p455w0rd.danknull.core.integration.ModIntegration;
import p455w0rd.danknull.network.PacketHandler;

public class CommonProxy {

    public void preInit(final FMLPreInitializationEvent e) {
        Config.load(e.getModConfigurationDirectory());
        GameRegistry.registerTileEntity(TileDankNullDock.class, BlockDankNullDock.REGISTRY_NAME);
        PacketHandler.init();
        ModIntegration.preInit();
    }

    public void init(final FMLInitializationEvent e) {
        ModIntegration.init();
    }

    public void postInit(final FMLPostInitializationEvent e) {
        GuiHandler.init();
    }

    public void serverStarting(final FMLServerStartingEvent e) {
    }
}
