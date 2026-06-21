package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.function.Function;

public abstract class SLState {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String PATH_PREFIX = "bettergrass/states";
    private static final Object2ObjectMap<String, SLStateProvider> SL_STATES_TYPE = new Object2ObjectOpenHashMap<>();
    private static final Object2ObjectMap<ResourceLocation, SLState> SL_STATES = new Object2ObjectOpenHashMap<>();

    public final ResourceLocation id;

    public SLState(ResourceLocation id) {
        this.id = id;
        putState(id, this);
    }

    protected boolean matchVariant(String[] modelVariant, String[] dataVariant) {
        for (String dataProperty : dataVariant) {
            if (dataProperty.equals("*")) {
                return true;
            }

            boolean matched = false;
            for (String modelProperty : modelVariant) {
                if (modelProperty.equals(dataProperty)) {
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                return false;
            }
        }

        return true;
    }

    public abstract @Nullable UnbakedModel getCustomUnbakedModel(ModelResourceLocation modelId, UnbakedModel originalModel,
            Function<ResourceLocation, UnbakedModel> modelGetter);

    protected static void putState(ResourceLocation id, SLState state) {
        SL_STATES.put(id, state);
    }

    public static @Nullable SLState getMetadataState(ResourceLocation id) {
        return SL_STATES.get(id);
    }

    public static void reset() {
        SL_STATES.clear();
    }

    public static void registerType(String type, SLStateProvider stateProvider) {
        SL_STATES_TYPE.put(type, stateProvider);
    }

    public static void loadMetadataState(ResourceLocation id, Block block, ResourceManager resourceManager, JsonObject json,
            BlockModelDefinition.Context deserializationContext) {
        String type = json.has("type") ? json.get("type").getAsString() : "grass";

        if (SL_STATES_TYPE.containsKey(type)) {
            SL_STATES_TYPE.get(type).create(id, block, resourceManager, json, deserializationContext);
        } else {
            LOGGER.warn("Could not find type {} for metadata state {}.", type, id);
        }
    }

    @FunctionalInterface
    public interface SLStateProvider {
        SLState create(ResourceLocation id, Block block, ResourceManager resourceManager, JsonObject json,
                BlockModelDefinition.Context deserializationContext);
    }
}
