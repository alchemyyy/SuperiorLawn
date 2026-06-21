package none.alchemy.superiorlawn.resource;

import com.mojang.blaze3d.platform.NativeImage;
import none.alchemy.superiorlawn.SuperiorLawn;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;

import org.jetbrains.annotations.Nullable;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class SLResourcePack extends AbstractPackResources {
    private static final Set<String> NAMESPACES = Set.of(SuperiorLawn.NAMESPACE);
    private static final byte[] PACK_META = """
            {
              "pack": {
                "pack_format": 34,
                "description": "SuperiorLawn generated resources"
              }
            }
            """.getBytes();

    private final SuperiorLawn mod;
    private final Map<ResourceLocation, byte[]> resources = new ConcurrentHashMap<>();

    public SLResourcePack(SuperiorLawn mod) {
        super(new PackLocationInfo("superiorlawn/generated", Component.literal("SuperiorLawn generated resources"), PackSource.BUILT_IN, java.util.Optional.empty()));
        this.mod = mod;
    }

    public ResourceLocation dynamicallyPutImage(String name, NativeImage image) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SuperiorLawn.NAMESPACE, "block/bettergrass/" + name);
        ResourceLocation resourceId = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/" + id.getPath() + ".png");

        try {
            this.resources.put(resourceId, image.asByteArray());
        } catch (IOException e) {
            this.mod.warn("Could not put generated image {}.", id, e);
        } finally {
            image.close();
        }

        return id;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length == 1 && "pack.mcmeta".equals(elements[0])) {
            return () -> new ByteArrayInputStream(PACK_META);
        }
        return null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
        if (packType != PackType.CLIENT_RESOURCES) {
            return null;
        }

        byte[] bytes = this.resources.get(location);
        return bytes == null ? null : () -> new ByteArrayInputStream(bytes);
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType != PackType.CLIENT_RESOURCES || !SuperiorLawn.NAMESPACE.equals(namespace)) {
            return;
        }

        this.resources.forEach((id, bytes) -> {
            if (id.getNamespace().equals(namespace) && id.getPath().startsWith(path)) {
                resourceOutput.accept(id, () -> new ByteArrayInputStream(bytes));
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? NAMESPACES : Set.of();
    }

    @Override
    public void close() {
        this.resources.clear();
    }

    public void dumpTo(Path root) {
        this.resources.forEach((id, bytes) -> {
            Path target = root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            try {
                Files.createDirectories(target.getParent());
                Files.write(target, bytes);
            } catch (IOException e) {
                this.mod.warn("Failed to dump generated resource {}.", id, e);
            }
        });
    }
}
