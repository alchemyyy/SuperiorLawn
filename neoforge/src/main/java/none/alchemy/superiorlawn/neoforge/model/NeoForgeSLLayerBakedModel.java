package none.alchemy.superiorlawn.neoforge.model;

import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class NeoForgeSLLayerBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private final List<SLCompiledLayerMetadata> metadatas;

    public NeoForgeSLLayerBakedModel(BakedModel baseModel, List<SLCompiledLayerMetadata> metadatas) {
        super(baseModel);
        this.metadatas = metadatas;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return this.originalModel.getModelData(level, pos, state, modelData)
                .derive()
                .with(SLModelData.PROPERTY, new SLModelData(level, pos))
                .build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        List<ChunkRenderTypeSet> sets = new ArrayList<>();
        sets.add(this.originalModel.getRenderTypes(state, rand, data));
        for (SLCompiledLayerMetadata metadata : this.metadatas) {
            RenderType renderType = metadata.layerType.defaultRenderType();
            if (renderType != null) {
                sets.add(ChunkRenderTypeSet.of(renderType));
            }
        }
        return ChunkRenderTypeSet.union(sets);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData,
            @Nullable RenderType renderType) {
        SLModelData context = extraData.get(SLModelData.PROPERTY);
        if (state == null || context == null || !SuperiorLawn.get().hasBetterLayer()) {
            return this.originalModel.getQuads(state, side, rand, extraData, renderType);
        }

        BlockAndTintGetter world = context.level();
        BlockPos pos = context.pos();

        for (SLCompiledLayerMetadata metadata : this.metadatas) {
            List<BakedQuad> output = new ArrayList<>();
            boolean emittedLayer = addLayerModel(output, metadata, world, state, pos, side, rand, extraData, renderType);
            boolean emittedAlternate = addAlternateModel(output, metadata, world, state, pos, side, rand, extraData, renderType);

            if (emittedAlternate) {
                return output;
            }

            if (emittedLayer) {
                output.addAll(offsetQuads(this.originalModel.getQuads(state, side, rand, extraData, renderType), metadata.offset()));
                return output;
            }
        }

        return this.originalModel.getQuads(state, side, rand, extraData, renderType);
    }

    private static boolean addLayerModel(List<BakedQuad> output, SLCompiledLayerMetadata metadata, BlockAndTintGetter world,
            BlockState state, BlockPos pos, @Nullable Direction side, RandomSource rand, ModelData extraData, @Nullable RenderType renderType) {
        BakedModel model = metadata.bakedLayerModel();
        if (model == null || !metadata.shouldRenderLayer(world, state, pos) || !rendersOn(metadata, renderType)) {
            return false;
        }

        Vec3 offset = state.getOffset(world, pos);
        Vector3f correction = new Vector3f((float) -offset.x, (float) -offset.y, (float) -offset.z);
        output.addAll(offsetQuads(model.getQuads(state, side, rand, extraData, renderType), correction));
        return true;
    }

    private static boolean addAlternateModel(List<BakedQuad> output, SLCompiledLayerMetadata metadata, BlockAndTintGetter world,
            BlockState state, BlockPos pos, @Nullable Direction side, RandomSource rand, ModelData extraData, @Nullable RenderType renderType) {
        BakedModel model = metadata.bakedAlternateModel();
        if (model == null || !metadata.shouldRenderAlternate(world, state, pos) || !rendersOn(metadata, renderType)) {
            return false;
        }

        output.addAll(model.getQuads(state, side, rand, extraData, renderType));
        return true;
    }

    private static boolean rendersOn(SLCompiledLayerMetadata metadata, @Nullable RenderType renderType) {
        RenderType layerType = metadata.layerType.defaultRenderType();
        return renderType == null || layerType == null || renderType == layerType;
    }

    private static List<BakedQuad> offsetQuads(List<BakedQuad> quads, @Nullable Vector3f offset) {
        if (offset == null || (offset.x == 0.0F && offset.y == 0.0F && offset.z == 0.0F)) {
            return quads;
        }

        List<BakedQuad> output = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            output.add(SLQuadUtils.offset(quad, offset));
        }
        return output;
    }
}
