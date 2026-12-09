package blastcraft.datagen.client;

import blastcraft.Blastcraft;
import blastcraft.registers.BlastcraftItems;
import net.minecraft.data.PackOutput;
import voltaic.datagen.utils.client.BaseItemModelsProvider;

public class BlastcraftItemModelsProvider extends BaseItemModelsProvider {

    // 1.21.4: the ExistingFileHelper parameter is gone along with the helper, and
    // BaseModelProvider declares getName() abstract.
    public BlastcraftItemModelsProvider(PackOutput output) {
	super(output, Blastcraft.ID);
    }

    @Override
    public String getName() {
	return "Item Models: " + modID;
    }

    @Override
    protected void registerModels() {

	layeredItem(BlastcraftItems.ITEM_CONCRETEMIX, Parent.GENERATED,
		itemLoc(name(BlastcraftItems.ITEM_CONCRETEMIX)));

	// layeredBuilder(name(BlastcraftItems.ITEM_SPEEDUPGRADE_BASIC),
	// Parent.GENERATED, itemLoc("upgrade/" +
	// SubtypeItemUpgrade.basicspeed.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	// layeredBuilder(name(BlastcraftItems.ITEM_SPEEDUPGRADE_ADVANCED),
	// Parent.GENERATED, itemLoc("upgrade/" +
	// SubtypeItemUpgrade.advancedspeed.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	// layeredBuilder(name(BlastcraftItems.ITEM_UPGRADEITEMINPUT), Parent.GENERATED,
	// itemLoc("upgrade/" +
	// SubtypeItemUpgrade.iteminput.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	// layeredBuilder(name(BlastcraftItems.ITEM_UPGRADEITEMOUTPUT),
	// Parent.GENERATED, itemLoc("upgrade/" +
	// SubtypeItemUpgrade.itemoutput.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	// layeredBuilder(name(BlastcraftItems.ITEM_UPGRADERANGE), Parent.GENERATED,
	// itemLoc("upgrade/" +
	// SubtypeItemUpgrade.range.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();

    }

}
