package none.alchemy.superiorlawn.model;

import none.alchemy.superiorlawn.metadata.SLCompiledLayerMetadata;
import none.alchemy.superiorlawn.platform.Services;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

public final class SLLayerUnbakedModel implements UnbakedModel {
    private final UnbakedModel baseModel;
    private final List<SLCompiledLayerMetadata> metadatas;

    public SLLayerUnbakedModel(UnbakedModel baseModel, List<SLCompiledLayerMetadata> metadatas) {
        this.baseModel = baseModel;
        this.metadatas = metadatas;
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        Set<ResourceLocation> ids = new HashSet<>(this.baseModel.getDependencies());
        this.metadatas.forEach(metadata -> metadata.fetchModelDependencies(ids));
        return ids;
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> models) {
        this.baseModel.resolveParents(models);
        this.metadatas.forEach(metadata -> metadata.resolveParents(models));
    }

    @Override
    public @Nullable BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> textureGetter, ModelState state) {
        this.metadatas.forEach(metadata -> metadata.bake(baker, textureGetter, state));
        return Services.PLATFORM.createLayerModel(Objects.requireNonNull(this.baseModel.bake(baker, textureGetter, state)), this.metadatas);
    }
}
