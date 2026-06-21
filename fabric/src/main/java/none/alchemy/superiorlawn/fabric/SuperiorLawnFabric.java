package none.alchemy.superiorlawn.fabric;

import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.metadata.SLState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

public final class SuperiorLawnFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SuperiorLawn.get().init();

        FabricLoader.getInstance().getModContainer(SuperiorLawn.MOD_ID).ifPresent(container -> {
            ResourceManagerHelper.registerBuiltinResourcePack(SuperiorLawn.id("default"), container, ResourcePackActivationType.DEFAULT_ENABLED);
            ResourceManagerHelper.registerBuiltinResourcePack(SuperiorLawn.id("32x"), container, ResourcePackActivationType.NORMAL);
        });

        ModelLoadingPlugin.register(context -> context.modifyModelOnLoad().register(ModelModifier.WRAP_PHASE, (model, modelContext) -> {
            ModelResourceLocation modelId = modelContext.topLevelId();
            if (modelId == null || ModelResourceLocation.INVENTORY_VARIANT.equals(modelId.getVariant())) {
                return model;
            }

            ResourceLocation stateId = modelId.id();
            SLState state = SLState.getMetadataState(stateId);
            if (state == null) {
                return model;
            }

            var newModel = state.getCustomUnbakedModel(modelId, model, modelContext::getOrLoadModel);
            return newModel == null ? model : newModel;
        }));
    }
}
