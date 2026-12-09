package blastcraft.common.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;

public class BlockCustomWall extends WallBlock {

    // 1.21.4: Block.<init> consumes Properties.setId(...), so every registrable
    // block needs its id threaded in before construction.
    public BlockCustomWall(float hardness, float resistance, ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.STONE).requiresCorrectToolForDrops().strength(hardness, resistance)
		.setId(ResourceKey.create(Registries.BLOCK, id)));
    }

}
