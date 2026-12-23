package blastcraft.datagen;

import java.util.concurrent.CompletableFuture;

import blastcraft.Blastcraft;
import blastcraft.datagen.client.BlastcraftBlockStateProvider;
import blastcraft.datagen.client.BlastcraftItemModelsProvider;
import blastcraft.datagen.client.BlastcraftLangKeyProvider;
import blastcraft.datagen.client.BlastcraftSoundProvider;
import blastcraft.datagen.server.BlastcraftLootTablesProvider;
import blastcraft.datagen.server.recipe.BlastcraftRecipeProvider;
import blastcraft.datagen.server.tags.BlastcraftTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import voltaic.datagen.utils.client.BaseLangKeyProvider;

/**
 * MC 26.3 port.
 *
 * Recipe and loot providers are no longer DataProviders: the datapack registry
 * gatherer builds them from GatherDataRegistryEntriesEvent with bootstrap
 * contexts, so they moved out of the addProvider wiring (see
 * voltaic.datagen.DataGenerators and the Ballistix / Modular Forcefields /
 * Assembly Line ports). Blastcraft has no worldgen or damage-type registries of
 * its own, so there is no .add(...) here. The tag provider and the client
 * assets still run from GatherDataEvent.Client in one clientData run;
 * getLookupProvider() is gone and the reloadable lookup chain covers them (the
 * gatherer pipeline binds item defaults itself, so the explicit
 * DataGenComponents wrap is no longer needed).
 */
@EventBusSubscriber(modid = Blastcraft.ID, value = Dist.CLIENT)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {
	event.lootTable(
		new LootTableProvider.SubProviderEntry(BlastcraftLootTablesProvider::new, LootContextParamSets.BLOCK))
		//
		.recipe(BlastcraftRecipeProvider::new);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
	// MC 26.4: providers are registered through factory lambdas; each factory
	// receives
	// the mod-bound PackOutput, so no output is held here any more. The reloadable
	// lookup
	// chain resolves the world registries too (event.registries() replaces the
	// removed
	// getReloadableLookupProvider()).
	CompletableFuture<HolderLookup.Provider> lookupProvider = event.registries();

	BlastcraftTagsProvider.addTagProviders(event, lookupProvider);

	event.addProvider(output -> new BlastcraftBlockStateProvider(output));
	event.addProvider(output -> new BlastcraftItemModelsProvider(output));
	event.addProvider(output -> new BlastcraftLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(output -> new BlastcraftSoundProvider(output));

    }

}