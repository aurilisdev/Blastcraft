package blastcraft.datagen.server.recipe;

import java.util.concurrent.CompletableFuture;

import blastcraft.datagen.server.recipe.custom.fluid2item.BlastcraftChemicalCrystallizerRecipes;
import blastcraft.datagen.server.recipe.custom.fluiditem2fluid.BlastcraftChemicalMixerRecipes;
import blastcraft.datagen.server.recipe.custom.item2item.BlastcraftBlastCompressorRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftCraftingTableRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftSmeltingRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftStonecuttingRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 1.21.4 port.
 *
 * RecipeProvider is no longer a DataProvider, so DataGenerators can no longer
 * hand it to addProvider directly. RecipeProvider.Runner is the DataProvider
 * now: it owns the PackOutput and creates the real provider once the registry
 * lookup future completes. This mirrors NeoForge's own
 * NeoForgeRecipeProvider.Runner and the Voltaic / Electrodynamics / Nuclear
 * Science / Modular Forcefields / Ballistix / Assembly Line ports.
 *
 * The generator list moved into the inner provider, because BaseRecipeProvider
 * already owns generators plus the registries/output those
 * AbstractRecipeGenerator instances need.
 */
public class BlastcraftRecipeProvider extends RecipeProvider.Runner {

    public BlastcraftRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
	return new BlastcraftRecipes(registries, output);
    }

    @Override
    public String getName() {
	return "Blastcraft Recipes";
    }

    private static class BlastcraftRecipes extends BaseRecipeProvider {

	protected BlastcraftRecipes(HolderLookup.Provider registries, RecipeOutput output) {
	    super(registries, output);
	}

	@Override
	public void addRecipes() {
	    generators.add(new BlastcraftCraftingTableRecipes());
	    generators.add(new BlastcraftSmeltingRecipes());
	    generators.add(new BlastcraftStonecuttingRecipes());
	    generators.add(new BlastcraftBlastCompressorRecipes());
	    generators.add(new BlastcraftChemicalMixerRecipes());
	    generators.add(new BlastcraftChemicalCrystallizerRecipes());
	}

    }

}