package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.function.Function;

public final class SLLayerMetadata {
    public final ResourceLocation id;
    public final SLLayerType layerType;
    private final boolean layerModel;
    private final @Nullable Vector3f offset;
    private final Object2ObjectMap<String, UnbakedModel> variantModels = new Object2ObjectOpenHashMap<>();
    private UnbakedModel alternateModel;
    private final boolean hasAlternateModel;

    public SLLayerMetadata(ResourceLocation id, SLLayerType layerType, JsonObject json,
            BlockModelDefinition.Context deserializationContext) {
        this.id = id;
        this.layerType = layerType;
        this.layerModel = json.has("layer") && json.get("layer").getAsBoolean();

        if (json.has("offset") && json.get("offset").isJsonArray()) {
            var offsetArray = json.getAsJsonArray("offset");
            this.offset = new Vector3f(offsetArray.get(0).getAsFloat(), offsetArray.get(1).getAsFloat(), offsetArray.get(2).getAsFloat());
        } else {
            this.offset = null;
        }

        if (!json.has("block_state")) {
            this.hasAlternateModel = false;
            return;
        }

        BlockModelDefinition definition = BlockModelDefinition.fromJsonElement(deserializationContext, json.get("block_state"));
        if (definition.isMultiPart()) {
            this.alternateModel = definition.getMultiPart();
        } else {
            this.variantModels.putAll(definition.getVariants());
        }
        this.hasAlternateModel = true;
    }

    public boolean hasLayerModel() {
        return this.layerModel;
    }

    public @Nullable Vector3f offset() {
        return this.offset;
    }

    public LayerUnbakedModels getCustomUnbakedModel(ModelResourceLocation modelId, UnbakedModel originalModel,
            Function<ResourceLocation, UnbakedModel> modelGetter) {
        UnbakedModel layerModel = this.layerModel ? this.layerType.getLayerModel(modelGetter) : null;

        UnbakedModel alternateModel = null;
        if (this.hasAlternateModel) {
            if (this.alternateModel != null) {
                alternateModel = this.alternateModel;
            } else {
                alternateModel = this.variantModels.get(modelId.getVariant());
            }
        }

        return new LayerUnbakedModels(layerModel, alternateModel);
    }

    public record LayerUnbakedModels(@Nullable UnbakedModel layerModel, @Nullable UnbakedModel alternateModel) {
        public boolean isEmpty() {
            return this.layerModel == null && this.alternateModel == null;
        }
    }
}
