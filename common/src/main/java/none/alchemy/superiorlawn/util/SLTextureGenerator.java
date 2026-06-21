package none.alchemy.superiorlawn.util;

import com.mojang.blaze3d.platform.NativeImage;
import none.alchemy.superiorlawn.SuperiorLawn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;

public enum SLTextureGenerator {
    ;

    private static final ResourceLocation FALLBACK_TEXTURE = SuperiorLawn.id("textures/block/transparent.png");

    private static NativeImage getFallbackNativeImage(ResourceManager resourceManager) {
        try {
            return NativeImage.read(resourceManager.getResourceOrThrow(FALLBACK_TEXTURE).open());
        } catch (IOException e) {
            SuperiorLawn.get().warn("Could not load fallback texture \"{}\".", FALLBACK_TEXTURE);
            return new NativeImage(16, 16, false);
        }
    }

    public static NativeImage getNativeImage(ResourceManager resourceManager, ResourceLocation path) {
        try {
            return NativeImage.read(resourceManager.getResourceOrThrow(path).open());
        } catch (IOException e) {
            SuperiorLawn.get().warn("Could not load texture \"{}\". Loading fallback texture instead.", path);
            return getFallbackNativeImage(resourceManager);
        }
    }

    public static NativeImage mirrorImage(NativeImage source) {
        NativeImage result = new NativeImage(source.getWidth(), source.getHeight(), false);

        for (int y = 0; y < result.getHeight(); y++) {
            for (int x = 0; x < result.getWidth(); x++) {
                result.setPixelRGBA(source.getWidth() - 1 - x, y, source.getPixelRGBA(x, y));
            }
        }

        return result;
    }

    public static ResourceLocation generateTexture(String target, NativeImage side, NativeImage top, NativeImage mask) {
        return SuperiorLawn.get().resourcePack.dynamicallyPutImage(target, applyMask(side, top, mask));
    }

    public static NativeImage applyMask(NativeImage source, NativeImage top, NativeImage mask) {
        int width = Math.max(Math.max(source.getWidth(), top.getWidth()), mask.getWidth());
        int height = Math.max(Math.max(source.getHeight(), top.getHeight()), mask.getHeight());

        NativeImage output = new NativeImage(width, height, false);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int sourceRgb = source.getPixelRGBA(getTrueCoordinate(width, source.getWidth(), x), getTrueCoordinate(height, source.getHeight(), y));
                int topRgb = top.getPixelRGBA(getTrueCoordinate(width, top.getWidth(), x), getTrueCoordinate(height, top.getHeight(), y));
                int maskAlpha = Byte.toUnsignedInt(mask.getLuminanceOrAlpha(getTrueCoordinate(width, mask.getWidth(), x), getTrueCoordinate(height, mask.getHeight(), y)));

                output.setPixelRGBA(x, y, maskAlpha == 255 ? topRgb : sourceRgb);
            }
        }

        return output;
    }

    private static int getTrueCoordinate(int resolution, int targetResolution, int coordinate) {
        if (resolution == targetResolution) {
            return coordinate;
        }
        return (int) ((coordinate / (double) resolution) * targetResolution);
    }
}
