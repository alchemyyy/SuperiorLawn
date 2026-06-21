package none.alchemy.superiorlawn.fabric.model;

import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;
import java.util.function.Supplier;

public final class FabricSLLayerBakedModel extends ForwardingBakedModel {
    private final List<SLCompiledLayerMetadata> metadatas;

    public FabricSLLayerBakedModel(BakedModel baseModel, List<SLCompiledLayerMetadata> metadatas) {
        this.wrapped = baseModel;
        this.metadatas = metadatas;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter world, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
        if (!SuperiorLawn.get().hasBetterLayer()) {
            super.emitBlockQuads(world, state, pos, randomSupplier, context);
            return;
        }

        for (SLCompiledLayerMetadata metadata : this.metadatas) {
            boolean emittedLayer = emitLayerModel(metadata, world, state, pos, randomSupplier, context);
            if (emitAlternateModel(metadata, world, state, pos, randomSupplier, context)) {
                return;
            }

            if (emittedLayer) {
                emitWrappedWithOffset(metadata, world, state, pos, randomSupplier, context);
                return;
            }
        }

        super.emitBlockQuads(world, state, pos, randomSupplier, context);
    }

    private static boolean emitLayerModel(SLCompiledLayerMetadata metadata, BlockAndTintGetter world, BlockState state, BlockPos pos,
            Supplier<RandomSource> randomSupplier, RenderContext context) {
        BakedModel model = metadata.bakedLayerModel();
        if (model == null || !metadata.shouldRenderLayer(world, state, pos)) {
            return false;
        }

        Vec3 offset = state.getOffset(world, pos);
        boolean pushed = false;
        if (offset.x != 0.0D || offset.y != 0.0D || offset.z != 0.0D) {
            Vector3f offsetVec = new Vector3f((float) offset.x, (float) offset.y, (float) offset.z);
            context.pushTransform(quad -> {
                Vector3f vec = null;
                for (int i = 0; i < 4; i++) {
                    vec = quad.copyPos(i, vec);
                    vec.sub(offsetVec);
                    quad.pos(i, vec);
                }
                quad.material(RendererAccess.INSTANCE.getRenderer().materialFinder().ambientOcclusion(TriState.FALSE).find());
                return true;
            });
            pushed = true;
        }

        ((FabricBakedModel) model).emitBlockQuads(world, state, pos, randomSupplier, context);
        if (pushed) {
            context.popTransform();
        }
        return true;
    }

    private static boolean emitAlternateModel(SLCompiledLayerMetadata metadata, BlockAndTintGetter world, BlockState state, BlockPos pos,
            Supplier<RandomSource> randomSupplier, RenderContext context) {
        BakedModel model = metadata.bakedAlternateModel();
        if (model == null || !metadata.shouldRenderAlternate(world, state, pos)) {
            return false;
        }

        ((FabricBakedModel) model).emitBlockQuads(world, state, pos, randomSupplier, context);
        return true;
    }

    private void emitWrappedWithOffset(SLCompiledLayerMetadata metadata, BlockAndTintGetter world, BlockState state, BlockPos pos,
            Supplier<RandomSource> randomSupplier, RenderContext context) {
        Vector3f offset = metadata.offset();
        if (offset != null) {
            context.pushTransform(quad -> {
                Vector3f vec = null;
                for (int i = 0; i < 4; i++) {
                    vec = quad.copyPos(i, vec);
                    vec.add(offset);
                    quad.pos(i, vec);
                }
                return true;
            });
        }

        super.emitBlockQuads(world, state, pos, randomSupplier, context);

        if (offset != null) {
            context.popTransform();
        }
    }
}
