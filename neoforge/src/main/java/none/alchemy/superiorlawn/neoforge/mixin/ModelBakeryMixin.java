package none.alchemy.superiorlawn.neoforge.mixin;

import none.alchemy.superiorlawn.metadata.SLState;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Shadow
    @Final
    private Map<ModelResourceLocation, UnbakedModel> topLevelModels;

    @Shadow
    abstract UnbakedModel getModel(ResourceLocation modelLocation);

    @Inject(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/model/BlockStateModelLoader;loadAllBlockStates()V",
                    shift = At.Shift.AFTER
            )
    )
    private void superiorlawn$wrapTopLevelModels(BlockColors blockColors, ProfilerFiller profilerFiller,
            Map<ResourceLocation, ?> modelResources, Map<ResourceLocation, List<?>> blockStateResources, CallbackInfo ci) {
        List<Map.Entry<ModelResourceLocation, UnbakedModel>> entries = new ArrayList<>(this.topLevelModels.entrySet());
        for (Map.Entry<ModelResourceLocation, UnbakedModel> entry : entries) {
            ModelResourceLocation modelId = entry.getKey();
            if (ModelResourceLocation.INVENTORY_VARIANT.equals(modelId.getVariant())) {
                continue;
            }

            SLState state = SLState.getMetadataState(modelId.id());
            if (state == null) {
                continue;
            }

            UnbakedModel wrapped = state.getCustomUnbakedModel(modelId, entry.getValue(), this::getModel);
            if (wrapped != null) {
                this.topLevelModels.put(modelId, wrapped);
            }
        }
    }
}
