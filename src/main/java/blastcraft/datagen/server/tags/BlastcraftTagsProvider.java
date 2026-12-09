package blastcraft.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import blastcraft.datagen.server.tags.types.BlastcraftBlockTagsProvider;
import blastcraft.datagen.server.tags.types.BlastcraftFluidTagsProvider;
import blastcraft.datagen.server.tags.types.BlastcraftItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class BlastcraftTagsProvider {

    // 1.21.4: must go through the event's addProvider(T). DataGenerator.addProvider
    // still requires the leading boolean and is not what GatherDataEvent exposes.
    // The ExistingFileHelper parameter is gone along with the helper itself.
    public static void addTagProviders(GatherDataEvent.Client event, PackOutput output,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	BlastcraftBlockTagsProvider blockProvider = new BlastcraftBlockTagsProvider(output, lookupProvider);
	event.addProvider(blockProvider);
	event.addProvider(new BlastcraftItemTagsProvider(output, lookupProvider, blockProvider));
	event.addProvider(new BlastcraftFluidTagsProvider(output, lookupProvider));
    }

}
