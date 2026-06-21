package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.model.SLUnbakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.function.Function;

public final class SLGrassState extends SLState {
    private final SLMetadata metadata;
    private final Map<String, SLMetadata> metadatas = new Object2ObjectOpenHashMap<>();

    public SLGrassState(ResourceLocation id, ResourceManager resourceManager, JsonObject json) {
        super(id);

        if (json.has("variants")) {
            JsonObject variants = json.getAsJsonObject("variants");
            variants.entrySet().forEach(entry -> {
                JsonObject variant = entry.getValue().getAsJsonObject();
                if (variant.has("data")) {
                    ResourceLocation metadataId = ResourceLocation.parse(variant.get("data").getAsString());
                    this.metadatas.put(entry.getKey(), this.loadMetadata(resourceManager, metadataId));
                }
            });

            SLMetadata normalMetadata = this.metadatas.get("snowy=false");
            SLMetadata snowyMetadata = this.metadatas.get("snowy=true");
            if (normalMetadata != null && snowyMetadata != null) {
                snowyMetadata.snowyModelVariantProvider = bakedModel -> normalMetadata.snowyModelVariant = bakedModel;
            }

            this.metadata = null;
        } else if (json.has("data")) {
            ResourceLocation metadataId = ResourceLocation.parse(json.get("data").getAsString());
            this.metadata = this.loadMetadata(resourceManager, metadataId);
        } else {
            this.metadata = null;
        }
    }

    private @Nullable SLMetadata loadMetadata(ResourceManager resourceManager, ResourceLocation metadataId) {
        ResourceLocation metadataResourceId = ResourceLocation.fromNamespaceAndPath(metadataId.getNamespace(), metadataId.getPath() + ".json");
        try (InputStreamReader reader = new InputStreamReader(resourceManager.getResourceOrThrow(metadataResourceId).open())) {
            JsonObject metadataJson = JsonParser.parseReader(reader).getAsJsonObject();
            return new SLMetadata(resourceManager, metadataId, metadataJson);
        } catch (IOException e) {
            SuperiorLawn.get().warn("Could not load metadata `{}`.", metadataId);
            return null;
        }
    }

    public @Nullable SLMetadata getMetadata(ModelResourceLocation modelId) {
        if (this.metadata != null) {
            return this.metadata;
        }

        String[] modelVariant = modelId.getVariant().split(",");
        for (Map.Entry<String, SLMetadata> variant : this.metadatas.entrySet()) {
            if (this.matchVariant(modelVariant, variant.getKey().split(","))) {
                return variant.getValue();
            }
        }
        return null;
    }

    @Override
    public @Nullable UnbakedModel getCustomUnbakedModel(ModelResourceLocation modelId, UnbakedModel originalModel,
            Function<ResourceLocation, UnbakedModel> modelGetter) {
        SLMetadata metadata = this.getMetadata(modelId);
        return metadata == null ? null : new SLUnbakedModel(originalModel, metadata);
    }
}
