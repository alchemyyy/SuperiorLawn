package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import none.alchemy.superiorlawn.model.SLLayerUnbakedModel;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public final class SLLayerState extends SLState {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final JsonObject DEFAULT_METADATA_LAYER_JSON = new JsonObject();

    static {
        DEFAULT_METADATA_LAYER_JSON.addProperty("layer", true);
    }

    private final Map<String, List<SLLayerMetadata>> metadatas = new Object2ObjectOpenHashMap<>();
    private final Block block;

    public SLLayerState(ResourceLocation id, Block block, ResourceManager resourceManager, JsonObject json,
            BlockModelDefinition.Context deserializationContext) {
        super(id);
        this.block = block;

        deserializationContext.setDefinition(block.getStateDefinition());

        if (json.has("variants")) {
            JsonObject variants = json.getAsJsonObject("variants");
            variants.entrySet().forEach(entry -> {
                JsonObject variant = entry.getValue().getAsJsonObject();
                if (variant.has("data")) {
                    this.loadVariant(entry.getKey(), variant, resourceManager, deserializationContext);
                }
            });
        } else if (json.has("data")) {
            this.loadVariant("*", json, resourceManager, deserializationContext);
        } else {
            LOGGER.warn("Invalid state definition for {}, missing data or variants entry.", id);
        }
    }

    private void loadVariant(String variant, JsonObject json, ResourceManager resourceManager,
            BlockModelDefinition.Context deserializationContext) {
        ResourceLocation metadataId = ResourceLocation.parse(json.get("data").getAsString());
        ResourceLocation metadataResourceId = ResourceLocation.fromNamespaceAndPath(metadataId.getNamespace(), metadataId.getPath() + ".json");

        SLLayerType.forEach(type -> this.putOrReplaceMetadata(variant, metadataId, type, DEFAULT_METADATA_LAYER_JSON, deserializationContext));

        for (Resource resource : resourceManager.getResourceStack(metadataResourceId)) {
            try (InputStreamReader reader = new InputStreamReader(resource.open())) {
                JsonObject metadataJson = JsonParser.parseReader(reader).getAsJsonObject();

                for (Map.Entry<String, com.google.gson.JsonElement> entry : metadataJson.entrySet()) {
                    SLLayerType type = SLLayerType.fromName(entry.getKey());
                    if (type != null && entry.getValue().isJsonObject()) {
                        this.putOrReplaceMetadata(variant, metadataId, type, entry.getValue().getAsJsonObject(), deserializationContext);
                    }
                }
            } catch (IOException e) {
                LOGGER.warn("Cannot load metadata file \"{}\" from layer state \"{}\" (variant: \"{}\").", metadataId, id, variant, e);
            }
        }
    }

    private void putOrReplaceMetadata(String variant, ResourceLocation metadataId, SLLayerType type, JsonObject metadataJson,
            BlockModelDefinition.Context deserializationContext) {
        List<SLLayerMetadata> metadatas = this.metadatas.computeIfAbsent(variant, ignored -> new ArrayList<>());
        metadatas.removeIf(metadata -> metadata.layerType == type);

        if (this.block != Blocks.AIR) {
            type.apply(this.block);
        }

        metadatas.add(new SLLayerMetadata(metadataId, type, metadataJson, deserializationContext));
    }

    public void forEach(String[] variant, Consumer<SLLayerMetadata> consumer) {
        for (Map.Entry<String, List<SLLayerMetadata>> entry : this.metadatas.entrySet()) {
            if (this.matchVariant(variant, entry.getKey().split(","))) {
                entry.getValue().forEach(consumer);
                return;
            }
        }
    }

    @Override
    public @Nullable UnbakedModel getCustomUnbakedModel(ModelResourceLocation modelId, UnbakedModel originalModel,
            Function<ResourceLocation, UnbakedModel> modelGetter) {
        String[] modelVariant = modelId.getVariant().split(",");

        for (Map.Entry<String, List<SLLayerMetadata>> entry : this.metadatas.entrySet()) {
            if (entry.getKey().equals("*") || this.matchVariant(modelVariant, entry.getKey().split(","))) {
                List<SLCompiledLayerMetadata> compiled = new ArrayList<>();

                entry.getValue().forEach(metadata -> {
                    SLLayerMetadata.LayerUnbakedModels models = metadata.getCustomUnbakedModel(modelId, originalModel, modelGetter);
                    if (!models.isEmpty()) {
                        compiled.add(new SLCompiledLayerMetadata(metadata.layerType, metadata.offset(), models));
                    }
                });

                return compiled.isEmpty() ? null : new SLLayerUnbakedModel(originalModel, compiled);
            }
        }
        return null;
    }
}
