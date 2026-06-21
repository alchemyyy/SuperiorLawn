package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class SLMetadata {
    public final ResourceLocation id;
    protected final ResourceManager resourceManager;
    protected final List<Material> textures = new ArrayList<>();

    private final List<SLLayer> layers = new ArrayList<>();
    private int lastLayerIndex;

    protected UnbakedModel snowyVariant;
    protected Consumer<BakedModel> snowyModelVariantProvider;
    protected BakedModel snowyModelVariant;

    public SLMetadata(ResourceManager resourceManager, ResourceLocation id, JsonObject json) {
        this.id = id;
        this.resourceManager = resourceManager;

        if (json.has("layers")) {
            json.getAsJsonArray("layers").forEach(layer -> this.layers.add(new SLLayer(this, layer.getAsJsonObject())));
        }

        this.buildTextures();

        Int2ObjectArrayMap<SLLayer> parentLayers = new Int2ObjectArrayMap<>();
        for (SLLayer layer : this.layers) {
            if (!parentLayers.containsKey(layer.colorIndex)) {
                parentLayers.put(layer.colorIndex, layer);
            } else {
                SLLayer.mergeLayers(parentLayers.get(layer.colorIndex), layer);
            }
        }

        this.layers.clear();
        this.layers.addAll(parentLayers.values());
    }

    protected int nextLayerIndex() {
        return this.lastLayerIndex++;
    }

    private void buildTextures() {
        for (SLLayer layer : this.layers) {
            layer.buildTextures();
        }
    }

    public void bakeTextures(java.util.function.Function<Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> textureGetter) {
        for (SLLayer layer : this.layers) {
            layer.bakeTextures(textureGetter);
        }
    }

    public Optional<SLLayer> getLayer(int colorIndex) {
        for (SLLayer layer : this.layers) {
            if (layer.colorIndex == colorIndex) {
                return Optional.of(layer);
            }
        }
        return Optional.empty();
    }

    public Collection<Material> getTextures() {
        return this.textures;
    }

    public @Nullable UnbakedModel getSnowyVariant() {
        return this.snowyVariant;
    }

    public @Nullable BakedModel getSnowyModelVariant() {
        return this.snowyModelVariant;
    }

    public void propagate(BakedModel model) {
        if (this.snowyModelVariantProvider != null) {
            this.snowyModelVariantProvider.accept(model);
        }
    }
}
