package blastcraft.common.block;

import org.jspecify.annotations.Nullable;

import blastcraft.common.tile.TileCamoflauge;
import blastcraft.registers.BlastcraftBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import voltaic.prefab.block.GenericEntityBlock;

public class BlockCamoflage extends GenericEntityBlock {

    // 1.21.4: Block.<init> consumes Properties.setId(...), so every registrable
    // block needs its id threaded in before construction.
    public BlockCamoflage(Identifier id) {
	// MC 26.2: the named Blocks constants became per-colour ColorCollection
	// records; the
	// white wool block is now a record accessor.
	super(Properties.ofFullCopy(Blocks.WOOL.white()).strength(0.3f, 1.0f).sound(BlockSoundSets.WOOL)
		.isRedstoneConductor((a, b, c) -> false).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, id)));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext) {
	BlockState stateForPlacement = super.getStateForPlacement(pContext);
	if (stateForPlacement == null)
	    return null;

	return stateForPlacement.setValue(BlastcraftBlockStates.HASCAMOFLAUGE, false)
		.setValue(BlastcraftBlockStates.ISWALKTHROUGHABLE, false);
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
	return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
	return adjacentBlockState.is(this) || super.skipRendering(state, adjacentBlockState, side);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
	return state.getValue(BlastcraftBlockStates.ISWALKTHROUGHABLE) ? Shapes.empty()
		: super.getShape(state, worldIn, pos, context);
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter worldIn, BlockPos pos) {
	return 1.0F;
    }

    // 1.21.4: skylight propagation is now resolved once per block state and cached
    // by BlockBehaviour (owner.propagatesSkylightDown(state) at state
    // construction),
    // so the override lost its Level/BlockPos arguments and the camouflaged block
    // entity's current camo block can no longer be consulted here. Deliberate
    // approximation: without a camo flag the block still blocks skylight (as
    // before); with one set it now passes light like an ordinary see-through block
    // instead of mirroring the camouflaged block's own skylight behaviour.
    @Override
    public boolean propagatesSkylightDown(BlockState state) {
	return !state.getValue(BlastcraftBlockStates.HASCAMOFLAUGE);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
	    InteractionHand hand, BlockHitResult hitResult) {

	// require block in hand and camo block
	if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)
		|| !(level.getBlockEntity(pos) instanceof TileCamoflauge camo)) {

	    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

	}
	Block block = blockItem.getBlock();

	if (block == BlastcraftBlocks.BLOCK_CAMOFLAGE.get()) {
	    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}

	BlockPlaceContext newCtx = new BlockPlaceContext(player, hand, stack, hitResult);

	BlockState stateForPlacement = block.getStateForPlacement(newCtx);
	if (stateForPlacement == null) {
	    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}

	if (state.getValue(BlastcraftBlockStates.HASCAMOFLAUGE)) {

	    if (camo.getCamoBlock().is(block)) {
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	    }
	    if (!level.isClientSide()) {
		camo.setCamoBlock(stateForPlacement);
		playPlaceSound(level, pos, block);
		level.getChunkSource().getLightEngine().checkBlock(pos);
	    }
	    return InteractionResult.CONSUME;
	}
	if (!level.isClientSide()) {
	    state = state.setValue(BlastcraftBlockStates.HASCAMOFLAUGE, true);
	    camo.setCamoBlock(stateForPlacement);
	    playPlaceSound(level, pos, block);
	    level.setBlockAndUpdate(pos, state);
	    level.getChunkSource().getLightEngine().checkBlock(pos);
	}
	return InteractionResult.CONSUME;
    }

    // MC 26.4: block sounds now come from per-state datapack sound sets; the old
    // getSoundType().getPlaceSound() chain is gone.
    private static void playPlaceSound(Level level, BlockPos pos, Block block) {
	block.defaultBlockState().getSounds(level, pos, null).placeSound()
		.ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(BlastcraftBlockStates.HASCAMOFLAUGE, BlastcraftBlockStates.ISWALKTHROUGHABLE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
	return state.getValue(BlastcraftBlockStates.HASCAMOFLAUGE) ? RenderShape.INVISIBLE
		: super.getRenderShape(state);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileCamoflauge(pos, state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
	if (state.getValue(BlastcraftBlockStates.ISWALKTHROUGHABLE)
		|| pathComputationType == PathComputationType.WATER) {
	    return false;
	}
	return super.isPathfindable(state, pathComputationType);
    }

    @Override
    public void onPickup(ItemStack stack, BlockPos pos, Player player) {

	Level world = player.level();
	BlockState state = world.getBlockState(pos);

	if (world.getBlockEntity(pos) instanceof TileCamoflauge camo) {
	    camo.setCamoBlock(Blocks.AIR.defaultBlockState());
	}

	player.level().setBlockAndUpdate(pos, state.setValue(BlastcraftBlockStates.HASCAMOFLAUGE, false));
    }

    @Override
    public void onRotate(ItemStack stack, BlockPos pos, Player player) {

	Level world = player.level();
	BlockState state = world.getBlockState(pos);

	if (!player.isShiftKeyDown() && state.getValue(BlastcraftBlockStates.HASCAMOFLAUGE)
		&& world.getBlockEntity(pos) instanceof TileCamoflauge camo && !camo.isCamoAir()
		&& player.pick(player.blockInteractionRange() + 1.0, 1.0F, false) instanceof BlockHitResult hit
		&& hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)) {
	    camo.toggleGlassFace(hit.getDirection());
	    return;
	}

	world.setBlockAndUpdate(pos, state.setValue(BlastcraftBlockStates.ISWALKTHROUGHABLE,
		!state.getValue(BlastcraftBlockStates.ISWALKTHROUGHABLE)));

    }
}
