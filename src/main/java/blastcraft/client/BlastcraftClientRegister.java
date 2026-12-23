package blastcraft.client;

import blastcraft.Blastcraft;
import blastcraft.client.guidebook.ModuleBlastcraft;
import blastcraft.client.render.tile.RenderCamoflage;
import blastcraft.registers.BlastcraftTiles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import voltaic.client.guidebook.ScreenGuidebook;

@EventBusSubscriber(modid = Blastcraft.ID, value = { Dist.CLIENT })
public class BlastcraftClientRegister {

    // MC 26.4: the EntityRenderersEvent renderer registration events were removed;
    // these
    // deferred registers replace them and are bound to the mod bus from the
    // Blastcraft
    // constructor (same pattern as NuclearScienceClientRegister /
    // AssemblyLineClientRegister).
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister
	    .createBlockEntityRenderers(Blastcraft.ID);

    public static void registerClientRegistries(IEventBus bus) {
	BLOCK_ENTITY_RENDERERS.register(bus);

	registerBlockEntityRenderers();
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(BlastcraftClientRegister::setup);
    }

    public static void setup() {
	ScreenGuidebook.addGuidebookModule(new ModuleBlastcraft());
    }

    private static void registerBlockEntityRenderers() {
	BLOCK_ENTITY_RENDERERS.registerRenderer(BlastcraftTiles.TILE_CAMOFLAGE, RenderCamoflage::new);
    }

}
