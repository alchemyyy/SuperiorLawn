package none.alchemy.superiorlawn.metadata;

import none.alchemy.superiorlawn.util.LayeredBlockUtils;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.function.Function;

public final class SLCompiledLayerMetadata {
    public final SLLayerType layerType;
    private final @Nullable Vector3f offset;
    public final SLLayerMetadata.LayerUnbakedModels unbakedModels;
    private BakedModel bakedLayerModel;
    private BakedModel bakedAlternateModel;

    public SLCompiledLayerMetadata(SLLayerType layerType, @Nullable Vector3f offset, SLLayerMetadata.LayerUnbakedModels unbakedModels) {
        this.layerType = layerType;
        this.offset = offset;
        this.unbakedModels = unbakedModels;
    }

    public @Nullable Vector3f offset() {
        return this.offset;
    }

    public @Nullable BakedModel bakedLayerModel() {
        return this.bakedLayerModel;
    }

    public @Nullable BakedModel bakedAlternateModel() {
        return this.bakedAlternateModel;
    }

    public void fetchModelDependencies(Collection<ResourceLocation> ids) {
        if (this.unbakedModels.layerModel() != null) {
            ids.addAll(this.unbakedModels.layerModel().getDependencies());
        }
        if (this.unbakedModels.alternateModel() != null) {
            ids.addAll(this.unbakedModels.alternateModel().getDependencies());
        }
    }

    public void resolveParents(Function<ResourceLocation, UnbakedModel> models) {
        if (this.unbakedModels.layerModel() != null) {
            this.unbakedModels.layerModel().resolveParents(models);
        }
        if (this.unbakedModels.alternateModel() != null) {
            this.unbakedModels.alternateModel().resolveParents(models);
        }
    }

    public void bake(ModelBaker baker, Function<Material, TextureAtlasSprite> textureGetter, ModelState state) {
        if (this.unbakedModels.layerModel() != null) {
            this.bakedLayerModel = this.unbakedModels.layerModel().bake(baker, textureGetter, state);
        }
        if (this.unbakedModels.alternateModel() != null) {
            this.bakedAlternateModel = this.unbakedModels.alternateModel().bake(baker, textureGetter, state);
        }
    }

    public boolean shouldRenderLayer(BlockAndTintGetter world, BlockState state, BlockPos pos) {
        if (this.bakedLayerModel == null) {
            return false;
        }

        if (LayeredBlockUtils.getNearbyLayeredBlocks(world, pos, this.layerType.block, state.getBlock(), false) <= 1) {
            return false;
        }

        BlockPos downPos = pos.below();
        BlockState downState = world.getBlockState(downPos);
        return downState.isFaceSturdy(world, downPos, Direction.UP);
    }

    public boolean shouldRenderAlternate(BlockAndTintGetter world, BlockState state, BlockPos pos) {
        return this.bakedAlternateModel != null
                && LayeredBlockUtils.getNearbyLayeredBlocks(world, pos, this.layerType.block, state.getBlock(), false) > 1;
    }
}
