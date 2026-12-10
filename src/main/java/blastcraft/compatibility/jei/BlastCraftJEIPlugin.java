package blastcraft.compatibility.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import blastcraft.Blastcraft;
import blastcraft.common.recipe.categories.item2item.specificmachines.BlastCompressorRecipe;
import blastcraft.compatibility.jei.recipecategories.item2item.specificmachines.BlastCompressorRecipeCategory;
import blastcraft.registers.BlastcraftFluids;
import blastcraft.registers.BlastcraftRecipies;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;

@JeiPlugin
public class BlastCraftJEIPlugin implements IModPlugin {

    public static final ResourceLocation ID = Blastcraft.rl("jei");

    @Override
    public ResourceLocation getPluginUid() {
	return ID;
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
	registration.addCraftingStation(BlastCompressorRecipeCategory.RECIPE_TYPE,
		BlastCompressorRecipeCategory.INPUT_MACHINE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
	Minecraft mc = Minecraft.getInstance();
	ClientLevel world = Objects.requireNonNull(mc.level);

	// 1.21.4: ClientLevel.recipeAccess() returns a ClientRecipeContainer, not a
	// RecipeManager,
	// and getAllRecipesFor(Type) is no longer callable with the vanilla manager
	// either.
	// Enumerate through the type-tagged view; on the client that map is filled by
	// ClientRecipeMapCache (§10a recipe sync).
	List<BlastCompressorRecipe> blastCompressorRecipes = blastcraft.prefab.utils.RecipeUtils
		.getAllRecipes(world, BlastcraftRecipies.BLAST_COMPRESSOR_TYPE.get()).stream().map(RecipeHolder::value)
		.toList();
	registration.addRecipes(BlastCompressorRecipeCategory.RECIPE_TYPE, blastCompressorRecipes);

    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
	registration
		.addRecipeCategories(new BlastCompressorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registry) {

    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
	List<FluidStack> fluids = new ArrayList<>();
	for (DeferredHolder<Fluid, ? extends Fluid> fluid : BlastcraftFluids.FLUIDS.getEntries()) {
	    fluids.add(new FluidStack(fluid.get(), 1000));
	}
	registration.addExtraIngredients(NeoForgeTypes.FLUID_STACK, fluids);
    }

}
