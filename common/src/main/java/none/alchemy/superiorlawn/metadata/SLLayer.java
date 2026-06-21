package none.alchemy.superiorlawn.metadata;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.util.SLTextureGenerator;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;

public final class SLLayer {
    private final SLMetadata parentMetadata;

    public final int index;
    public final int colorIndex;

    private final ResourceLocation connectMask;
    private final ResourceLocation blendUpMask;
    private final ResourceLocation blendArchMask;
    private final ResourceLocation topTexture;
    private final ResourceLocation sideTexture;

    private Material connectTexture;
    private Material blendUpTexture;
    private Material blendUpMirroredTexture;
    private Material archTexture;

    private final Map<String, TextureAtlasSprite> bakedSprites = new Object2ObjectOpenHashMap<>();

    public SLLayer(SLMetadata metadata, JsonObject json) {
        this.parentMetadata = metadata;
        this.index = metadata.nextLayerIndex();
        this.colorIndex = json.has("color_index") ? json.get("color_index").getAsInt() : -1;

        ResourceLocation topTexture = ModelBakery.MISSING_MODEL_LOCATION;
        ResourceLocation sideTexture = ModelBakery.MISSING_MODEL_LOCATION;
        if (json.has("textures")) {
            JsonObject textures = json.getAsJsonObject("textures");
            if (textures.has("top")) {
                topTexture = ResourceLocation.parse(textures.get("top").getAsString());
            }
            if (textures.has("side")) {
                sideTexture = ResourceLocation.parse(textures.get("side").getAsString());
            }

            if (textures.has("overrides")) {
                JsonObject overrides = textures.getAsJsonObject("overrides");
                this.connectTexture = this.getOverriddenTexture(overrides, "connect");
                this.blendUpTexture = this.getOverriddenTexture(overrides, "blend_up");
                this.blendUpMirroredTexture = this.getOverriddenTexture(overrides, "blend_up_m");
                this.archTexture = this.getOverriddenTexture(overrides, "arch");
            }
        }
        this.topTexture = topTexture;
        this.sideTexture = sideTexture;

        ResourceLocation connectMask = SuperiorLawn.BETTER_GRASS_SIDE_CONNECT_MASK;
        ResourceLocation blendUpMask = SuperiorLawn.BETTER_GRASS_SIDE_BLEND_UP_MASK;
        ResourceLocation blendArchMask = SuperiorLawn.BETTER_GRASS_SIDE_ARCH_BLEND_MASK;
        if (json.has("masks")) {
            JsonObject mask = json.getAsJsonObject("masks");
            if (mask.has("connect")) {
                connectMask = ResourceLocation.parse(mask.get("connect").getAsString() + ".png");
            }
            if (mask.has("blend_up")) {
                blendUpMask = ResourceLocation.parse(mask.get("blend_up").getAsString() + ".png");
            }
            if (mask.has("arch")) {
                blendArchMask = ResourceLocation.parse(mask.get("arch").getAsString() + ".png");
            }
        }
        this.connectMask = connectMask;
        this.blendUpMask = blendUpMask;
        this.blendArchMask = blendArchMask;
    }

    private @Nullable Material getOverriddenTexture(JsonObject overrides, String name) {
        if (overrides.has(name)) {
            Material id = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.parse(overrides.get(name).getAsString()));
            this.parentMetadata.textures.add(id);
            return id;
        }
        return null;
    }

    public void buildTextures() {
        NativeImage top = SLTextureGenerator.getNativeImage(this.parentMetadata.resourceManager, getTexturePath(this.topTexture));
        NativeImage side = SLTextureGenerator.getNativeImage(this.parentMetadata.resourceManager, getTexturePath(this.sideTexture));

        String name = metadataName(this.parentMetadata.id);

        if (this.connectTexture == null) {
            NativeImage connectMask = SLTextureGenerator.getNativeImage(this.parentMetadata.resourceManager, this.connectMask);
            this.parentMetadata.textures.add(this.connectTexture = genTexture(name + "_" + this.index + "_connect", side, top, connectMask));
            connectMask.close();
        }

        if (this.blendUpTexture == null || this.blendUpMirroredTexture == null) {
            NativeImage blendUp = SLTextureGenerator.getNativeImage(this.parentMetadata.resourceManager, this.blendUpMask);
            if (this.blendUpTexture == null) {
                this.parentMetadata.textures.add(this.blendUpTexture = genTexture(name + "_" + this.index + "_blend_up", side, top, blendUp));
            }

            if (this.blendUpMirroredTexture == null) {
                NativeImage blendUpMirrored = SLTextureGenerator.mirrorImage(blendUp);
                this.parentMetadata.textures.add(this.blendUpMirroredTexture = genTexture(name + "_" + this.index + "_blend_up_m", side, top, blendUpMirrored));
                blendUpMirrored.close();
            }
            blendUp.close();
        }

        if (this.archTexture == null) {
            NativeImage archMask = SLTextureGenerator.getNativeImage(this.parentMetadata.resourceManager, this.blendArchMask);
            this.parentMetadata.textures.add(this.archTexture = genTexture(name + "_" + this.index + "_arch", side, top, archMask));
            archMask.close();
        }

        top.close();
        side.close();
    }

    private static String metadataName(ResourceLocation id) {
        String[] path = id.getPath().split("/");
        return path.length == 0 ? "undefined" : path[path.length - 1];
    }

    private static ResourceLocation getTexturePath(ResourceLocation id) {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/" + id.getPath() + ".png");
    }

    private static Material genTexture(String name, NativeImage side, NativeImage top, NativeImage mask) {
        return new Material(TextureAtlas.LOCATION_BLOCKS, SLTextureGenerator.generateTexture(name, side, top, mask));
    }

    public void bakeTextures(Function<Material, TextureAtlasSprite> textureGetter) {
        this.tryBakeSprite("connect", this.connectTexture, textureGetter);
        this.tryBakeSprite("blend_up", this.blendUpTexture, textureGetter);
        this.tryBakeSprite("blend_up_m", this.blendUpMirroredTexture, textureGetter);
        this.tryBakeSprite("arch", this.archTexture, textureGetter);
    }

    private void tryBakeSprite(String name, @Nullable Material id, Function<Material, TextureAtlasSprite> textureGetter) {
        Material material = id == null ? new Material(TextureAtlas.LOCATION_BLOCKS, ModelBakery.MISSING_MODEL_LOCATION) : id;

        try {
            this.bakedSprites.put(name, textureGetter.apply(material));
        } catch (NullPointerException e) {
            SuperiorLawn.get().warn("Could not bake sprite `{}` with id `{}`.", name, material);
            this.bakedSprites.put(name, textureGetter.apply(new Material(TextureAtlas.LOCATION_BLOCKS, ModelBakery.MISSING_MODEL_LOCATION)));
        }
    }

    public @Nullable TextureAtlasSprite getBakedTexture(String name) {
        return this.bakedSprites.get(name);
    }

    public static SLLayer mergeLayers(SLLayer parent, SLLayer child) {
        if (parent.colorIndex != child.colorIndex) {
            return parent;
        }

        String name = metadataName(parent.parentMetadata.id);

        if (parent.connectTexture != null && child.connectTexture != null) {
            NativeImage parentConnect = SLTextureGenerator.getNativeImage(parent.parentMetadata.resourceManager, getTexturePath(parent.connectTexture.texture()));
            NativeImage childConnect = SLTextureGenerator.getNativeImage(child.parentMetadata.resourceManager, getTexturePath(child.connectTexture.texture()));

            parent.parentMetadata.textures.remove(parent.connectTexture);
            parent.parentMetadata.textures.add(parent.connectTexture = genTexture(name + "_" + parent.index + "_connect", parentConnect, childConnect, childConnect));
            parentConnect.close();
            childConnect.close();
        }

        if (parent.blendUpTexture != null && child.blendUpTexture != null) {
            NativeImage parentBlendUp = SLTextureGenerator.getNativeImage(parent.parentMetadata.resourceManager, getTexturePath(parent.blendUpTexture.texture()));
            NativeImage childBlendUp = SLTextureGenerator.getNativeImage(child.parentMetadata.resourceManager, getTexturePath(child.blendUpTexture.texture()));

            parent.parentMetadata.textures.remove(parent.blendUpTexture);
            parent.parentMetadata.textures.add(parent.blendUpTexture = genTexture(name + "_" + parent.index + "_blend_up", parentBlendUp, childBlendUp, childBlendUp));
            parentBlendUp.close();
            childBlendUp.close();
        }

        if (parent.blendUpMirroredTexture != null && child.blendUpMirroredTexture != null) {
            NativeImage parentBlendUp = SLTextureGenerator.getNativeImage(parent.parentMetadata.resourceManager, getTexturePath(parent.blendUpMirroredTexture.texture()));
            NativeImage childBlendUp = SLTextureGenerator.getNativeImage(child.parentMetadata.resourceManager, getTexturePath(child.blendUpMirroredTexture.texture()));

            parent.parentMetadata.textures.remove(parent.blendUpMirroredTexture);
            parent.parentMetadata.textures.add(parent.blendUpMirroredTexture = genTexture(name + "_" + parent.index + "_blend_up_m", parentBlendUp, childBlendUp, childBlendUp));
            parentBlendUp.close();
            childBlendUp.close();
        }

        if (parent.archTexture != null && child.archTexture != null) {
            NativeImage parentArch = SLTextureGenerator.getNativeImage(parent.parentMetadata.resourceManager, getTexturePath(parent.archTexture.texture()));
            NativeImage childArch = SLTextureGenerator.getNativeImage(child.parentMetadata.resourceManager, getTexturePath(child.archTexture.texture()));

            parent.parentMetadata.textures.remove(parent.archTexture);
            parent.parentMetadata.textures.add(parent.archTexture = genTexture(name + "_" + parent.index + "_arch", parentArch, childArch, childArch));
            parentArch.close();
            childArch.close();
        }

        return parent;
    }
}
