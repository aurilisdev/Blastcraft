package blastcraft.common.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;

public class BlockCustomSlab extends SlabBlock {

    // 1.21.4: Block.<init> consumes Properties.setId(...), so every registrable
    // block needs its id threaded in before construction.
    public BlockCustomSlab(float hardness, float resistance, ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).requiresCorrectToolForDrops().strength(hardness, resistance)
		.setId(ResourceKey.create(Registries.BLOCK, id)));
    }

}
