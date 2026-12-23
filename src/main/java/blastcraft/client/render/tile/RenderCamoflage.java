package blastcraft.client.render.tile;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import blastcraft.common.tile.TileCamoflauge;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;

public class RenderCamoflage extends AbstractTileRenderer<TileCamoflauge> {

    public RenderCamoflage(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCamoflauge tile, float partialTicks, PoseStack matrixStackIn, GeometryBufferSource bufferIn,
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
	    // MC 26.1: LevelRenderer#getLightColor is gone; MC 26.2 also removed the
	    // LevelRenderer.getLightCoords static - it now lives on LightCoordsUtil and
	    // takes
	    // any BlockAndLightGetter (which LevelReader/Level already are), sampling the
	    // same packed smooth light.
	    light = LightCoordsUtil.getLightCoords(level, tile.getBlockPos());
	}
	int emission = camo.getLightEmission(level, tile.getBlockPos());
	if (emission > 0) {
	    // MC 26.1: the LightTexture constants moved to
	    // net.minecraft.util.LightCoordsUtil.
	    int block = Math.max(LightCoordsUtil.block(light), emission);
	    light = LightCoordsUtil.pack(block, LightCoordsUtil.sky(light));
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
	    PoseStack stack, GeometryBufferSource buffer, int light, int overlay) {
	// 1.21.5: BakedModel and its getRenderTypes/getQuads(state, side, random,
	// ModelData, type) are gone.
	// A block state now yields BlockStateModelParts from the model set, and each
	// part
	// answers getQuads(side)
	// — the same shape vanilla's own breaking pass (BlockFeatureRenderer) walks:
	// collectParts, then
	// every direction, then the null/ambient pass. MC 26.1 keeps that structure;
	// only
	// the seams moved:
	// - the model comes from getModelManager().getBlockStateModelSet()
	// (getBlockRenderer
	// is gone),
	// - collectParts fills a list instead of returning one and takes the world
	// context
	// vanilla's
	// own state-driven passes pass (EMPTY/ZERO/AIR — plain block geometry does not
	// sample the world),
	// - putBulkData is gone: quads go through putBakedQuad(Pose, BakedQuad,
	// QuadInstance), the instance
	// carries the per-quad colour, and the render type comes from each quad's own
	// baked
	// ChunkSectionLayer (the MFFS/Electro moving-block pattern), so glass still
	// draws
	// translucent and leaves cutout,
	// - BlockColors#getStateColor is gone: tints resolve through per-state
	// BlockTintSources (Voltaic GrindedParticle pattern),
	// - the level.getShade table is gone: ClientLevel#cardinalLighting replaces it
	// with
	// vanilla's own idiom from BlockModelLighter (shaded quads use their face's
	// directional factor, unshaded ones the "up" factor).
	BlockStateModel model = minecraft().getModelManager().getBlockStateModelSet().get(state);
	List<BlockStateModelPart> parts = new ArrayList<>();
	model.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, Blocks.AIR.defaultBlockState(),
		RandomSource.create(42), parts);
	// TODO(1.21.8-open-question): confirm glass draws translucent and camo cutout
	// in-game (visual parity unverified).
	ClientLevel clientLevel = (ClientLevel) level;
	CardinalLighting lighting = clientLevel.cardinalLighting();
	QuadInstance quadInstance = new QuadInstance();
	quadInstance.setLightCoords(light);
	quadInstance.setOverlayCoords(overlay);
	for (BlockStateModelPart part : parts) {
	    for (BakedQuad quad : part.getQuads(dir)) {
		float r = 1.0F, g = 1.0F, b = 1.0F;
		if (quad.materialInfo().isTinted()) {
		    BlockTintSource tintSource = minecraft().getBlockColors().getTintSource(state,
			    quad.materialInfo().tintIndex());
		    if (tintSource != null) {
			int color = tintSource.colorInWorld(state, clientLevel, tile.getBlockPos());
			r = (color >> 16 & 255) / 255.0F;
			g = (color >> 8 & 255) / 255.0F;
			b = (color & 255) / 255.0F;
		    }
		}
		Direction shadeOverride = quad.materialInfo().shadeDirectionOverride();
		float shade = shadeOverride != null ? lighting.byFace(shadeOverride)
			: lighting.byFace(quad.direction());
		quadInstance.setColor(ARGB.colorFromFloat(1.0F, r * shade, g * shade, b * shade));
		VertexConsumer consumer = buffer.getBuffer(switch (quad.materialInfo().layer()) {
		case SOLID -> RenderTypes.solidMovingBlock();
		case CUTOUT -> RenderTypes.cutoutMovingBlock();
		case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
		});
		consumer.putBakedQuad(stack.last(), quad, quadInstance);
	    }
	}
    }

}
