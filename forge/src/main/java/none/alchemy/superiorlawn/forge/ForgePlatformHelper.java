package none.alchemy.superiorlawn.forge;

import none.alchemy.superiorlawn.forge.model.ForgeSLBakedModel;
import none.alchemy.superiorlawn.forge.model.ForgeSLLayerBakedModel;
import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import none.alchemy.superiorlawn.metadata.SLMetadata;
import none.alchemy.superiorlawn.platform.services.IPlatformHelper;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public BakedModel createBetterGrassModel(BakedModel baseModel, SLMetadata metadata) {
        return new ForgeSLBakedModel(baseModel, metadata);
    }

    @Override
    public BakedModel createLayerModel(BakedModel baseModel, List<SLCompiledLayerMetadata> metadatas) {
        return new ForgeSLLayerBakedModel(baseModel, metadatas);
    }

    @Override
    public RenderType getBlockRenderType(BlockState state) {
        return ItemBlockRenderTypes.getChunkRenderType(state);
    }

    @Override
    public void setBlockRenderType(Block block, RenderType renderType) {
        ItemBlockRenderTypes.setRenderLayer(block, renderType);
    }
}
