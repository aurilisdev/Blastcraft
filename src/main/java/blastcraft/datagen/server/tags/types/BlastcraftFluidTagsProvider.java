package blastcraft.datagen.server.tags.types;

import java.util.concurrent.CompletableFuture;

import blastcraft.Blastcraft;
import blastcraft.common.tag.BlastcraftTags;
import blastcraft.datagen.server.tags.ValueTagAppender;
import blastcraft.registers.BlastcraftFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class BlastcraftFluidTagsProvider extends FluidTagsProvider {

    public BlastcraftFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, Blastcraft.ID);
    }

    // MC 26.2: tag datagen adds ResourceKeys, not runtime values. The covariant appender keeps the
    // value-based add(...) call sites below unchanged (same pattern as the other campaign mods).
    @Override
    protected ValueTagAppender<Fluid> tag(TagKey<Fluid> tag) {
	return new ValueTagAppender<>(super.tag(tag),
		value -> ResourceKey.create(Registries.FLUID, BuiltInRegistries.FLUID.getKey(value)));
    }

    @Override
    protected void addTags(Provider provider) {

	tag(BlastcraftTags.Fluids.CONCRETE).add(BlastcraftFluids.FLUID_CONCRETE.get());

    }

}
