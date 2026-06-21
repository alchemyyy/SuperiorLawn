package none.alchemy.superiorlawn.platform.services;

import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import none.alchemy.superiorlawn.metadata.SLMetadata;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public interface IPlatformHelper {
    BakedModel createBetterGrassModel(BakedModel baseModel, SLMetadata metadata);

    BakedModel createLayerModel(BakedModel baseModel, List<SLCompiledLayerMetadata> metadatas);

    RenderType getBlockRenderType(BlockState state);

    void setBlockRenderType(Block block, RenderType renderType);
}
