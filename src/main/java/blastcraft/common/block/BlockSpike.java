package blastcraft.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockSpike extends Block {

    // 1.21.4: Block.<init> consumes Properties.setId(...), so every registrable
    // block needs its id threaded in before construction.
    public BlockSpike(ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1F).sound(SoundType.METAL).noOcclusion()
		.setId(ResourceKey.create(Registries.BLOCK, id)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
	return Shapes.box(0, 0, 0, 1, 4.0 / 16.0, 1);
    }

    @Override
    public void stepOn(Level worldIn, BlockPos pos, BlockState state, Entity entityIn) {
	if (entityIn instanceof LivingEntity) {
	    entityIn.hurt(entityIn.damageSources().cactus(), 2f);
	}
    }

    public static class BlockSpikeFire extends BlockSpike {
	public BlockSpikeFire(ResourceLocation id) {
	    super(id);
	}

	@Override
	public void stepOn(Level worldIn, BlockPos pos, BlockState state, Entity entityIn) {
	    if (entityIn instanceof LivingEntity) {
		entityIn.setRemainingFireTicks(200);
		entityIn.hurt(entityIn.damageSources().cactus(), 1f);
	    }
	}
    }

    public static class BlockSpikePoison extends BlockSpike {
	public BlockSpikePoison(ResourceLocation id) {
	    super(id);
	}

	@Override
	public void stepOn(Level worldIn, BlockPos pos, BlockState state, Entity entityIn) {
	    if (entityIn instanceof LivingEntity l) {
		l.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
		entityIn.hurt(entityIn.damageSources().cactus(), 1f);
	    }
	}
    }

}
