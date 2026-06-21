package none.alchemy.superiorlawn.fabric;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import none.alchemy.superiorlawn.fabric.model.FabricSLBakedModel;
import none.alchemy.superiorlawn.fabric.model.FabricSLLayerBakedModel;
import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import none.alchemy.superiorlawn.metadata.SLMetadata;
import none.alchemy.superiorlawn.platform.services.IPlatformHelper;

import java.util.List;

public final class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public BakedModel createBetterGrassModel(BakedModel baseModel, SLMetadata metadata) {
        return new FabricSLBakedModel(baseModel, metadata);
    }

    @Override
    public BakedModel createLayerModel(BakedModel baseModel, List<SLCompiledLayerMetadata> metadatas) {
        return new FabricSLLayerBakedModel(baseModel, metadatas);
    }

    @Override
    public RenderType getBlockRenderType(BlockState state) {
        return ItemBlockRenderTypes.getChunkRenderType(state);
    }

    @Override
    public void setBlockRenderType(Block block, RenderType renderType) {
        BlockRenderLayerMap.INSTANCE.putBlock(block, renderType);
    }
}
