package none.alchemy.superiorlawn.mixin;

import none.alchemy.superiorlawn.SuperiorLawn;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(ReloadableResourceManager.class)
public abstract class ReloadableResourceManagerMixin {
    @Shadow
    @Final
    private PackType type;

    @Shadow
    private CloseableResourceManager resources;

    @ModifyVariable(method = "createReload", at = @At("HEAD"), argsOnly = true)
    private List<PackResources> superiorlawn$addGeneratedResourcePack(List<PackResources> resourcePacks) {
        if (this.type != PackType.CLIENT_RESOURCES) {
            return resourcePacks;
        }

        List<PackResources> packs = new ArrayList<>(resourcePacks);
        packs.add(SuperiorLawn.get().prepareResourcePack());
        return packs;
    }

    @Inject(
            method = "createReload",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/packs/resources/ReloadableResourceManager;resources:Lnet/minecraft/server/packs/resources/CloseableResourceManager;",
                    shift = At.Shift.AFTER
            )
    )
    private void superiorlawn$loadGeneratedResources(Executor backgroundExecutor, Executor gameExecutor,
            CompletableFuture<net.minecraft.util.Unit> waitingFor, List<PackResources> resourcePacks,
            CallbackInfoReturnable<?> cir) {
        if (this.type == PackType.CLIENT_RESOURCES) {
            SuperiorLawn.get().onClientResourcesReload(this.resources);
        }
    }
}
