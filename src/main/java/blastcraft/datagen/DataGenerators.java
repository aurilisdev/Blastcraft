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
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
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
 * Recipe and loot providers are no longer DataProviders: the datapack registry gatherer
 * builds them from GatherDataRegistryEntriesEvent with bootstrap contexts, so they moved
 * out of the addProvider wiring (see voltaic.datagen.DataGenerators and the Ballistix /
 * Modular Forcefields / Assembly Line ports). Blastcraft has no worldgen or damage-type
 * registries of its own, so there is no .add(...) here. The tag provider and the client
 * assets still run from GatherDataEvent.Client in one clientData run; getLookupProvider()
 * is gone and the reloadable lookup chain covers them (the gatherer pipeline binds item
 * defaults itself, so the explicit DataGenComponents wrap is no longer needed).
 */
@EventBusSubscriber(modid = Blastcraft.ID, value = Dist.CLIENT)
public class DataGenerators {

	@SubscribeEvent
	public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {
		event
			.lootTable(new LootTableProvider.SubProviderEntry(BlastcraftLootTablesProvider::new,
				LootContextParamSets.BLOCK))
			//
			.recipe(BlastcraftRecipeProvider::new);
	}

	@SubscribeEvent
	public static void gatherData(GatherDataEvent.Client event) {

		DataGenerator generator = event.getGenerator();

		PackOutput output = generator.getPackOutput();

		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getReloadableLookupProvider();

		BlastcraftTagsProvider.addTagProviders(event, output, lookupProvider);

		event.addProvider(new BlastcraftBlockStateProvider(output));
		event.addProvider(new BlastcraftItemModelsProvider(output));
		event.addProvider(new BlastcraftLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
		event.addProvider(new BlastcraftSoundProvider(output));

	}

}