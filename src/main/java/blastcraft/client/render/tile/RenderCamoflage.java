package blastcraft.client.render.tile;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import blastcraft.common.tile.TileCamoflauge;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.RenderTypeHelper;
import voltaic.client.render.AbstractTileRenderer;

public class RenderCamoflage extends AbstractTileRenderer<TileCamoflauge> {

    public RenderCamoflage(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCamoflauge tile, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	if (tile.isCamoAir()) {
	    return;
	}
	Level level = tile.getLevel();
	if (level == null) {
	    return;
	}

	BlockState camo = tile.getCamoBlock();
	BlockState glass = Blocks.GLASS.defaultBlockState();

	int light = combinedLightIn;
	if (level.isLoaded(tile.getBlockPos())) {
	    light = LevelRenderer.getLightColor(level, tile.getBlockPos());
	}
	int emission = camo.getLightEmission(level, tile.getBlockPos());
	if (emission > 0) {
	    int block = Math.max(LightTexture.block(light), emission);
	    light = LightTexture.pack(block, LightTexture.sky(light));
	}

	for (Direction dir : Direction.values()) {
	    if (tile.isGlassFace(dir)) {
		renderFace(tile, level, glass, dir, matrixStackIn, bufferIn, light, combinedOverlayIn);
	    } else {
		renderFace(tile, level, camo, dir, matrixStackIn, bufferIn, light, combinedOverlayIn);
	    }
	}
	renderFace(tile, level, camo, null, matrixStackIn, bufferIn, light, combinedOverlayIn);
    }

    private void renderFace(TileCamoflauge tile, Level level, BlockState state, @Nullable Direction dir,
	    PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
	// 1.21.5: BakedModel and its getRenderTypes/getQuads(state, side, random,
	// ModelData, type) are gone.
	// A block state now yields BlockModelPart list via collectParts, and each part
	// answers getQuads(side)
	// — the same shape vanilla's own ModelBlockRenderer.renderModel walks (parts ->
	// every direction, then
	// the null/ambient pass). The render layer comes from the state instead of the
	// model, which is what
	// the chunk builder itself uses, so glass still draws translucent and leaves
	// cutout.
	BlockStateModel model = minecraft().getBlockRenderer().getBlockModel(state);
	// 1.21.8: getChunkRenderType now returns a ChunkSectionLayer; RenderTypeHelper
	// maps it back to a block RenderType.
	// TODO(1.21.8-open-question): confirm glass draws translucent and camo cutout
	// in-game (visual parity unverified).
	VertexConsumer consumer = buffer
		.getBuffer(RenderTypeHelper.getMovingBlockRenderType(ItemBlockRenderTypes.getChunkRenderType(state)));
	for (BlockModelPart part : model.collectParts(RandomSource.create(42))) {
	    for (BakedQuad quad : part.getQuads(dir)) {
		float r = 1.0F, g = 1.0F, b = 1.0F;
		if (quad.isTinted()) {
		    int color = minecraft().getBlockColors().getColor(state, level, tile.getBlockPos(),
			    quad.tintIndex());
		    r = (color >> 16 & 255) / 255.0F;
		    g = (color >> 8 & 255) / 255.0F;
		    b = (color & 255) / 255.0F;
		}
		float shade = level.getShade(quad.direction(), quad.shade());
		consumer.putBulkData(stack.last(), quad, r * shade, g * shade, b * shade, 1.0F, light, overlay, true);
	    }
	}
    }

}
