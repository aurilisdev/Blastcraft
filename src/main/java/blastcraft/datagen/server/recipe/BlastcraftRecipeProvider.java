package blastcraft.datagen.server.recipe;

import blastcraft.datagen.server.recipe.custom.fluid2item.BlastcraftChemicalCrystallizerRecipes;
import blastcraft.datagen.server.recipe.custom.fluiditem2fluid.BlastcraftChemicalMixerRecipes;
import blastcraft.datagen.server.recipe.custom.item2item.BlastcraftBlastCompressorRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftCraftingTableRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftSmeltingRecipes;
import blastcraft.datagen.server.recipe.vanilla.BlastcraftStonecuttingRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 26.3 port (mirrors BallistixRecipeProvider / AssemblyLineRecipeProvider).
 *
 * RecipeProvider.Runner is gone and providers are no longer DataProviders - the
 * datapack registry gatherer builds this one via .recipe(...) with the recipe
 * and advancement bootstrap contexts, wired in
 * blastcraft.datagen.DataGenerators. The generator list lives directly in
 * addRecipes(), exactly like the Voltaic / Electrodynamics / Nuclear Science /
 * Modular Forcefields / Ballistix / Assembly Line ports.
 */
public class BlastcraftRecipeProvider extends BaseRecipeProvider {

    public BlastcraftRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
	super(recipes, advancements);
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