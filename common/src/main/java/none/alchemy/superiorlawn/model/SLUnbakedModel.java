package none.alchemy.superiorlawn.model;

import none.alchemy.superiorlawn.metadata.SLMetadata;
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
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

public final class SLUnbakedModel implements UnbakedModel {
    private final UnbakedModel baseModel;
    private final SLMetadata metadata;

    public SLUnbakedModel(UnbakedModel baseModel, SLMetadata metadata) {
        this.baseModel = baseModel;
        this.metadata = metadata;
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        return this.baseModel.getDependencies();
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> models) {
        this.baseModel.resolveParents(models);

        if (this.metadata.getSnowyVariant() != null) {
            this.metadata.getSnowyVariant().resolveParents(models);
        }
    }

    @Override
    public @Nullable BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> textureGetter, ModelState state) {
        this.metadata.bakeTextures(textureGetter);
        BakedModel model = Services.PLATFORM.createBetterGrassModel(Objects.requireNonNull(this.baseModel.bake(baker, textureGetter, state)), this.metadata);
        this.metadata.propagate(model);
        return model;
    }
}
