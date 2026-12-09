package blastcraft.datagen.server.tags.types;

import java.util.concurrent.CompletableFuture;

import blastcraft.Blastcraft;
import blastcraft.common.tag.BlastcraftTags;
import blastcraft.registers.BlastcraftFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;

public class BlastcraftFluidTagsProvider extends FluidTagsProvider {

    public BlastcraftFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, Blastcraft.ID);
    }

    @Override
    protected void addTags(Provider provider) {

	tag(BlastcraftTags.Fluids.CONCRETE).add(BlastcraftFluids.FLUID_CONCRETE.get());

    }

}
