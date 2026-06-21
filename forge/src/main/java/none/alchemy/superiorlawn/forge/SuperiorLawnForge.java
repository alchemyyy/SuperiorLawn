package none.alchemy.superiorlawn.forge;

import none.alchemy.superiorlawn.SuperiorLawn;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.nio.file.Path;
import java.util.Optional;

@Mod(SuperiorLawn.MOD_ID)
public final class SuperiorLawnForge {
    public SuperiorLawnForge() {
        SuperiorLawn.get().init();
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::addPackFinders);
    }

    private void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        event.addRepositorySource((packConsumer) -> {
            Pack defaultPack = createPack("resourcepacks/default", "SuperiorLawn Default", true);
            if (defaultPack != null) {
                packConsumer.accept(defaultPack);
            }

            Pack highResolutionPack = createPack("resourcepacks/32x", "SuperiorLawn 32x", false);
            if (highResolutionPack != null) {
                packConsumer.accept(highResolutionPack);
            }
        });
    }

    private static Pack createPack(String path, String title, boolean required) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SuperiorLawn.MOD_ID, path);
        Path packPath = ModList.get().getModFileById(SuperiorLawn.MOD_ID).getFile().findResource(path);
        return Pack.readMetaAndCreate(
                new PackLocationInfo(id.toString(), Component.literal(title), PackSource.BUILT_IN, Optional.empty()),
                new PathPackResources.PathResourcesSupplier(packPath),
                PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(required, Pack.Position.TOP, false)
        );
    }
}
