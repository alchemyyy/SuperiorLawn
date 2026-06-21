package none.alchemy.superiorlawn;

import com.mojang.logging.LogUtils;
import none.alchemy.superiorlawn.metadata.SLGrassState;
import none.alchemy.superiorlawn.metadata.SLLayerState;
import none.alchemy.superiorlawn.metadata.SLState;
import none.alchemy.superiorlawn.resource.SLResourcePack;
import none.alchemy.superiorlawn.resource.SLResourceReloader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.nio.file.Path;

public final class SuperiorLawn {
    public static final String MOD_ID = "superiorlawn";
    public static final String NAMESPACE = "superiorlawn";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final ResourceLocation BETTER_GRASS_SIDE_CONNECT_MASK = id("bettergrass/mask/standard_block_side_connect.png");
    public static final ResourceLocation BETTER_GRASS_SIDE_BLEND_UP_MASK = id("bettergrass/mask/grass_block_side_blend_up.png");
    public static final ResourceLocation BETTER_GRASS_SIDE_ARCH_BLEND_MASK = id("bettergrass/mask/grass_block_side_arch_blend.png");

    private static final SuperiorLawn INSTANCE = new SuperiorLawn();

    public final SLConfig config = new SLConfig(this);
    public final SLResourceReloader resourceReloader = new SLResourceReloader();

    private final ThreadLocal<Boolean> betterLayerDisabled = ThreadLocal.withInitial(() -> false);
    private boolean initialized;
    public SLResourcePack resourcePack = new SLResourcePack(this);

    private SuperiorLawn() {
    }

    public void init() {
        if (this.initialized) {
            return;
        }

        this.log("Initializing SuperiorLawn.");
        this.config.load();

        SLState.registerType("grass", (id, block, resourceManager, json, context) -> new SLGrassState(id, resourceManager, json));
        SLState.registerType("layer", SLLayerState::new);

        this.initialized = true;
    }

    public SLResourcePack prepareResourcePack() {
        this.resourcePack = new SLResourcePack(this);
        return this.resourcePack;
    }

    public void onClientResourcesReload(ResourceManager resourceManager) {
        this.log("Rebuilding generated resources.");
        this.resourceReloader.reload(resourceManager);

        if (this.config.isDebug()) {
            this.resourcePack.dumpTo(Path.of("debug/lbg_out"));
        }
    }

    public boolean hasBetterLayer() {
        return this.config.hasBetterLayer() && !this.betterLayerDisabled.get();
    }

    public void log(String info) {
        LOGGER.info("[SuperiorLawn] {}", info);
    }

    public void warn(String info) {
        LOGGER.warn("[SuperiorLawn] {}", info);
    }

    public void warn(String info, Object... objects) {
        LOGGER.warn("[SuperiorLawn] " + info, objects);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    public static SuperiorLawn get() {
        return INSTANCE;
    }

    public static void pushDisableBetterLayer() {
        get().betterLayerDisabled.set(true);
    }

    public static void popDisableBetterLayer() {
        get().betterLayerDisabled.remove();
    }
}
