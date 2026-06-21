package none.alchemy.superiorlawn.resource;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import none.alchemy.superiorlawn.metadata.SLLayerType;
import none.alchemy.superiorlawn.metadata.SLState;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Optional;

public final class SLResourceReloader {
    private static final Logger LOGGER = LogUtils.getLogger();

    public void reload(ResourceManager resourceManager) {
        SLState.reset();
        SLLayerType.reset();

        resourceManager.listResources("bettergrass/layer_types", path -> path.getPath().endsWith(".json"))
                .forEach(SLLayerType::load);

        this.loadStates(resourceManager);
    }

    private void loadStates(ResourceManager resourceManager) {
        BlockModelDefinition.Context context = new BlockModelDefinition.Context();
        resourceManager.listResources(SLState.PATH_PREFIX, id -> id.getPath().endsWith(".json"))
                .forEach((id, resource) -> this.loadState(resourceManager, id, resource, context));
    }

    private void loadState(ResourceManager resourceManager, ResourceLocation id, Resource resource,
            BlockModelDefinition.Context context) {
        ResourceLocation stateId = ResourceLocation.fromNamespaceAndPath(
                id.getNamespace(),
                id.getPath().substring(SLState.PATH_PREFIX.length() + 1, id.getPath().length() - ".json".length())
        );

        Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(stateId);
        if (block.isEmpty()) {
            return;
        }

        try (InputStreamReader reader = new InputStreamReader(resource.open())) {
            SLState.loadMetadataState(stateId, block.get(), resourceManager, JsonParser.parseReader(reader).getAsJsonObject(), context);
        } catch (IOException e) {
            LOGGER.warn("Failed to load SuperiorLawn state {}.", stateId, e);
        }
    }
}
