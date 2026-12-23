package blastcraft.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import blastcraft.datagen.server.tags.types.BlastcraftBlockTagsProvider;
import blastcraft.datagen.server.tags.types.BlastcraftFluidTagsProvider;
import blastcraft.datagen.server.tags.types.BlastcraftItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class BlastcraftTagsProvider {

    // MC 26.4: addProvider takes a Factory lambda that receives the mod-bound
    // PackOutput,
    // so no shared output is held here (NS precedent).
    public static void addTagProviders(GatherDataEvent.Client event,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	event.addProvider(tagOutput -> new BlastcraftBlockTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new BlastcraftItemTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new BlastcraftFluidTagsProvider(tagOutput, lookupProvider));
    }

}
