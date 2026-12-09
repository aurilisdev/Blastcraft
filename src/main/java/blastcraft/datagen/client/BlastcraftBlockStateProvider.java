package blastcraft.datagen.client;

import blastcraft.Blastcraft;
import blastcraft.common.block.subtype.SubtypeBlastproofWall;
import blastcraft.common.block.subtype.SubtypeCarbonPlatedWall;
import blastcraft.common.block.subtype.SubtypeConcrete;
import blastcraft.common.block.subtype.SubtypeHardenedBricks;
import blastcraft.common.block.subtype.SubtypeRawBlastproofWall;
import blastcraft.common.block.subtype.SubtypeWallingGlass;
import blastcraft.registers.BlastcraftBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import voltaic.Voltaic;
import voltaic.datagen.utils.client.BaseBlockstateProvider;
import voltaic.datagen.utils.client.model.ModelFile;

public class BlastcraftBlockStateProvider extends BaseBlockstateProvider {

    // 1.21.4: the ExistingFileHelper constructor parameter is gone along with the
    // helper, BaseModelProvider declares getName() abstract, and the registration
    // hook was renamed from registerStatesAndModels() to registerModels().
    public BlastcraftBlockStateProvider(PackOutput output) {
	super(output, Blastcraft.ID);
    }

    @Override
    public String getName() {
	return "Block States: " + modID;
    }

    // MC 1.21.4 note on walls, slabs and stairs: vanilla's BlockStateProvider was
    // deleted and Volt's ModelWriter/BlockstateBuilder cannot express the multipart
    // (wall) or orientable (stairs, slab half-variants) blockstates these need.
    // Their blockstates and block models keep their committed 1.21.1-generated
    // JSON,
    // which is still valid on 1.21.4. They live under src/main/resources, NOT under
    // src/generated/resources: MC 1.21.4's datagen HashCache purges every output
    // file
    // no registered provider tracks (see 'removed stale' in the datagen log), so
    // files
    // kept only in the generated folder are silently deleted on the next run. Only
    // the
    // item model plus the new 1.21.4 client-
    // item def are regenerated here, parented to the kept block model exactly as
    // before. See the per-family case blocks below.
    private void keptShapeItem(Block block) {
	ModelFile keptBlock = existingBlock(block);
	blockItem(block, keptBlock);
    }

    @Override
    protected void registerModels() {

	for (SubtypeBlastproofWall wall : SubtypeBlastproofWall.values()) {

	    switch (wall) {

	    case base_wall, big_wall, polished_wall, smooth_wall, base_slab, big_slab, polished_slab, smooth_slab,
		    base_stairs, big_stairs, polished_stairs, smooth_stairs:
		keptShapeItem(BlastcraftBlocks.BLOCKS_BLASTPROOFWALL.getValue(wall));
		break;
	    default:
		simpleBlock(BlastcraftBlocks.BLOCKS_BLASTPROOFWALL.getValue(wall),
			blockLoc("blastproofwall/" + name(BlastcraftBlocks.BLOCKS_BLASTPROOFWALL.getValue(wall))),
			true);
	    }

	}

	for (SubtypeRawBlastproofWall wall : SubtypeRawBlastproofWall.values()) {

	    switch (wall) {

	    case base_wall, big_wall, polished_wall, smooth_wall, base_slab, big_slab, polished_slab, smooth_slab,
		    base_stairs, big_stairs, polished_stairs, smooth_stairs:
		keptShapeItem(BlastcraftBlocks.BLOCKS_RAW_BLASTPROOFWALL.getValue(wall));
		break;
	    default:
		simpleBlock(BlastcraftBlocks.BLOCKS_RAW_BLASTPROOFWALL.getValue(wall),
			blockLoc(
				"rawblastproofwall/" + name(BlastcraftBlocks.BLOCKS_RAW_BLASTPROOFWALL.getValue(wall))),
			true);
	    }
	}

	for (SubtypeCarbonPlatedWall wall : SubtypeCarbonPlatedWall.values()) {

	    switch (wall) {

	    case base_wall, big_wall, polished_wall, smooth_wall, base_slab, big_slab, polished_slab, smooth_slab,
		    base_stairs, big_stairs, polished_stairs, smooth_stairs:
		keptShapeItem(BlastcraftBlocks.BLOCKS_CARBONPLATEDWALL.getValue(wall));
		break;
	    default:
		simpleBlock(BlastcraftBlocks.BLOCKS_CARBONPLATEDWALL.getValue(wall),
			blockLoc("carbonplatedwall/" + name(BlastcraftBlocks.BLOCKS_CARBONPLATEDWALL.getValue(wall))),
			true);
	    }

	}

	for (SubtypeHardenedBricks wall : SubtypeHardenedBricks.values()) {

	    switch (wall) {

	    case base_wall, big_wall, polished_wall, smooth_wall, base_slab, big_slab, polished_slab, smooth_slab,
		    base_stairs, big_stairs, polished_stairs, smooth_stairs:
		keptShapeItem(BlastcraftBlocks.BLOCKS_HARDENEDBRICKS.getValue(wall));
		break;
	    default:
		simpleBlock(BlastcraftBlocks.BLOCKS_HARDENEDBRICKS.getValue(wall),
			blockLoc("hardenedbricks/" + name(BlastcraftBlocks.BLOCKS_HARDENEDBRICKS.getValue(wall))),
			true);
	    }

	}

	for (SubtypeWallingGlass glass : SubtypeWallingGlass.values()) {

	    glassBlock(BlastcraftBlocks.BLOCKS_WALLINGGLASS.getValue(glass), blockLoc("glass/" + glass.tag()), true);

	}

	for (SubtypeConcrete concrete : SubtypeConcrete.values()) {

	    switch (concrete) {

	    case bricks_wall, regular_wall, tile_wall, bricks_slab, regular_slab, tile_slab, bricks_stairs,
		    regular_stairs, tile_stairs:
		keptShapeItem(BlastcraftBlocks.BLOCKS_CONCRETE.getValue(concrete));
		break;
	    default:
		simpleBlock(BlastcraftBlocks.BLOCKS_CONCRETE.getValue(concrete),
			blockLoc("concrete/" + name(BlastcraftBlocks.BLOCKS_CONCRETE.getValue(concrete))), true);
	    }

	}

	simpleBlockCustomRenderType(BlastcraftBlocks.BLOCK_CAMOFLAGE,
		blockLoc(name(BlastcraftBlocks.BLOCK_CAMOFLAGE.get())), Voltaic.vanillarl("cutout"), true);

	pressurePlateBlock(BlastcraftBlocks.BLOCK_GLASSPRESSUREPLATE.get(), blockLoc("trans"),
		Voltaic.vanillarl("cutout"), true);

	crossBlock(BlastcraftBlocks.BLOCK_SPIKE, blockLoc("spike/" + name(BlastcraftBlocks.BLOCK_SPIKE.get())),
		Voltaic.vanillarl("cutout"), true);
	crossBlock(BlastcraftBlocks.BLOCK_FIRESPIKE, blockLoc("spike/" + name(BlastcraftBlocks.BLOCK_FIRESPIKE.get())),
		Voltaic.vanillarl("cutout"), true);
	crossBlock(BlastcraftBlocks.BLOCK_POISONSPIKE,
		blockLoc("spike/" + name(BlastcraftBlocks.BLOCK_POISONSPIKE.get())), Voltaic.vanillarl("cutout"), true);

	horrRotatedBlock(BlastcraftBlocks.BLOCK_BLASTCOMPRESSOR, existingBlock(BlastcraftBlocks.BLOCK_BLASTCOMPRESSOR),
		true);

    }

}
