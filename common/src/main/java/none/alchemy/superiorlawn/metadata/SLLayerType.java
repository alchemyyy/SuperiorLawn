package none.alchemy.superiorlawn.metadata;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.platform.Services;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public final class SLLayerType {
    private static final Map<String, RenderType> NAMED_RENDER_TYPES = new ImmutableMap.Builder<String, RenderType>()
            .put("solid", RenderType.solid())
            .put("cutout", RenderType.cutout())
            .put("cutout_mipped", RenderType.cutoutMipped())
            .put("translucent", RenderType.translucent())
            .put("tripwire", RenderType.tripwire())
            .build();
    private static final List<SLLayerType> LAYER_TYPES = new ArrayList<>();

    public final ResourceLocation id;
    public final Block block;
    public final ResourceLocation modelId;
    private final String name;
    private final List<RenderType> acceptedRenderTypes;
    private final RenderType defaultRenderType;
    private final Reference2ReferenceMap<Block, RenderType> oldRenderTypes = new Reference2ReferenceOpenHashMap<>();

    public SLLayerType(ResourceLocation id, Block block, ResourceLocation modelId, List<RenderType> acceptedRenderTypes, RenderType defaultRenderType) {
        this.id = id;
        this.block = block;
        this.modelId = modelId;
        this.acceptedRenderTypes = acceptedRenderTypes;
        this.defaultRenderType = defaultRenderType;
        String[] path = this.id.getPath().split("/");
        this.name = path[path.length - 1];
    }

    public UnbakedModel getLayerModel(Function<ResourceLocation, UnbakedModel> modelGetter) {
        return modelGetter.apply(this.modelId);
    }

    public String getName() {
        return this.name;
    }

    public @Nullable RenderType defaultRenderType() {
        return this.defaultRenderType;
    }

    public boolean accepts(@Nullable RenderType renderType) {
        return renderType == null || renderType == this.defaultRenderType || this.acceptedRenderTypes.contains(renderType);
    }

    public boolean hasSpecialRenderType() {
        return this.defaultRenderType != null;
    }

    public void apply(Block block) {
        if (!this.hasSpecialRenderType()) {
            return;
        }

        RenderType currentLayer = Services.PLATFORM.getBlockRenderType(block.defaultBlockState());
        if (currentLayer != this.defaultRenderType && !this.acceptedRenderTypes.contains(currentLayer)) {
            this.oldRenderTypes.putIfAbsent(block, currentLayer);
            Services.PLATFORM.setBlockRenderType(block, this.defaultRenderType);
        }
    }

    private void resetSelf() {
        this.oldRenderTypes.forEach(Services.PLATFORM::setBlockRenderType);
    }

    public static void reset() {
        LAYER_TYPES.forEach(SLLayerType::resetSelf);
        LAYER_TYPES.clear();
    }

    public static void forEach(Consumer<SLLayerType> consumer) {
        LAYER_TYPES.forEach(consumer);
    }

    public static @Nullable SLLayerType fromName(String name) {
        for (SLLayerType type : LAYER_TYPES) {
            if (type.getName().equals(name)) {
                return type;
            }
        }
        return null;
    }

    public static void load(ResourceLocation resourceId, Resource resource) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(resourceId.getNamespace(), resourceId.getPath().replace(".json", ""));
        try (InputStreamReader reader = new InputStreamReader(resource.open())) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();

            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(json.get("block").getAsString()));
            if (block == Blocks.AIR) {
                return;
            }

            ResourceLocation modelId = ResourceLocation.parse(json.get("model").getAsString());
            List<RenderType> acceptedRenderTypes = new ReferenceArrayList<>();
            RenderType defaultRenderType = null;

            if (json.has("render_layer")) {
                var renderLayerData = json.getAsJsonObject("render_layer");
                JsonArray accepted = renderLayerData.getAsJsonArray("accepted");
                String defaultLayer = renderLayerData.get("default").getAsString();

                for (var el : accepted) {
                    String name = el.getAsString();
                    RenderType layer = NAMED_RENDER_TYPES.get(name);
                    if (layer != null) {
                        acceptedRenderTypes.add(layer);
                    } else {
                        SuperiorLawn.get().warn("Failed to find accepted render layer \"{}\" for SL layer type \"{}\".", name, id);
                    }
                }

                defaultRenderType = NAMED_RENDER_TYPES.get(defaultLayer);
                if (defaultRenderType == null) {
                    SuperiorLawn.get().warn("Failed to find default render layer \"{}\" for SL layer type \"{}\".", defaultLayer, id);
                }
            }

            LAYER_TYPES.add(new SLLayerType(id, block, modelId, acceptedRenderTypes, defaultRenderType));
        } catch (IOException | IllegalStateException e) {
            SuperiorLawn.get().warn("Failed to load layer type \"{}\".", id, e);
        }
    }
}
