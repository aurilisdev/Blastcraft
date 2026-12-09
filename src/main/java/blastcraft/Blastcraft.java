package blastcraft;

import blastcraft.client.BlastcraftClientRegister;
import blastcraft.common.block.BlastcraftBlockStates;
import blastcraft.common.settings.BlastcraftConfig;
import blastcraft.common.tag.BlastcraftTags;
import blastcraft.registers.BlastcraftRecipies;
import blastcraft.registers.UnifiedBlastcraftRegister;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@Mod(Blastcraft.ID)
@EventBusSubscriber(modid = Blastcraft.ID)
public final class Blastcraft {

    public static final String ID = "blastcraft";
    public static final String NAME = "Blastcraft";

    public static final String BALLISTIX_ID = "ballistix";

    public Blastcraft(IEventBus bus, ModContainer container) {
	container.registerConfig(ModConfig.Type.COMMON, BlastcraftConfig.getInstance().SPEC);
	if (FMLEnvironment.dist == Dist.CLIENT) {
	    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
	BlastcraftBlockStates.init();
	UnifiedBlastcraftRegister.register(bus);
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
	BlastcraftTags.init();
    }

    // 1.21.4 (§10a): the client only receives the vanilla recipe types by default
    // (JEI only asks for vanilla types), so without this none of our recipe types
    // reach the client-side RecipeMap used by JEI categories. Server half of the
    // pair; the client half is blastcraft.client.ClientRecipeMapCache, copied from
    // the Electrodynamics port.
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
	for (var holder : BlastcraftRecipies.RECIPE_TYPES.getEntries()) {
	    event.sendRecipes(holder.get());
	}
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(() -> { BlastcraftClientRegister.setup(); });
    }

    @SubscribeEvent
    public static void onLoadEvent(FMLLoadCompleteEvent event) {
    }

    public static final ResourceLocation rl(String path) {
	return ResourceLocation.fromNamespaceAndPath(Blastcraft.ID, path);
    }
}
