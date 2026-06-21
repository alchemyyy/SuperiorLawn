package none.alchemy.superiorlawn.neoforge.model;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

public final class SLQuadUtils {
    private static final int X_OFFSET = 0;
    private static final int Y_OFFSET = 1;
    private static final int Z_OFFSET = 2;
    private static final int U_OFFSET = 4;
    private static final int V_OFFSET = 5;

    private SLQuadUtils() {
    }

    public static boolean canEditQuad(BakedQuad quad) {
        Direction face = quad.getDirection();
        if (face.getAxis() == Direction.Axis.Y) {
            return false;
        }

        if (testAll(quad, vertex -> y(quad, vertex) > 1.0F || y(quad, vertex) < 0.0F)) {
            return false;
        }

        if (face.getAxis() == Direction.Axis.X) {
            return !testAll(quad, vertex -> z(quad, vertex) != 0.0F) || !testAll(quad, vertex -> z(quad, vertex) != 1.0F);
        } else if (face.getAxis() == Direction.Axis.Z) {
            return !testAll(quad, vertex -> x(quad, vertex) != 0.0F) || !testAll(quad, vertex -> x(quad, vertex) != 1.0F);
        }

        return true;
    }

    public static BakedQuad spriteBake(BakedQuad quad, TextureAtlasSprite sprite) {
        int[] vertices = quad.getVertices().clone();
        Direction face = quad.getDirection();
        int stride = stride(quad);

        for (int vertex = 0; vertex < 4; vertex++) {
            int base = vertex * stride;
            float x = Float.intBitsToFloat(vertices[base + X_OFFSET]);
            float y = Float.intBitsToFloat(vertices[base + Y_OFFSET]);
            float z = Float.intBitsToFloat(vertices[base + Z_OFFSET]);
            float[] uv = lockedUv(face, x, y, z);
            vertices[base + U_OFFSET] = Float.floatToRawIntBits(sprite.getU(uv[0]));
            vertices[base + V_OFFSET] = Float.floatToRawIntBits(sprite.getV(uv[1]));
        }

        return copy(quad, vertices, sprite);
    }

    public static BakedQuad offset(BakedQuad quad, Vector3f offset) {
        if (offset.x == 0.0F && offset.y == 0.0F && offset.z == 0.0F) {
            return quad;
        }

        int[] vertices = quad.getVertices().clone();
        int stride = stride(quad);
        for (int vertex = 0; vertex < 4; vertex++) {
            int base = vertex * stride;
            vertices[base + X_OFFSET] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[base + X_OFFSET]) + offset.x);
            vertices[base + Y_OFFSET] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[base + Y_OFFSET]) + offset.y);
            vertices[base + Z_OFFSET] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[base + Z_OFFSET]) + offset.z);
        }

        return copy(quad, vertices, quad.getSprite());
    }

    private static float[] lockedUv(Direction face, float x, float y, float z) {
        float v = 1.0F - y;
        return switch (face) {
            case NORTH -> new float[]{1.0F - x, v};
            case SOUTH -> new float[]{x, v};
            case WEST -> new float[]{z, v};
            case EAST -> new float[]{1.0F - z, v};
            default -> new float[]{x, v};
        };
    }

    private static BakedQuad copy(BakedQuad original, int[] vertices, TextureAtlasSprite sprite) {
        return new BakedQuad(vertices, original.getTintIndex(), original.getDirection(), sprite, original.isShade(), original.hasAmbientOcclusion());
    }

    private static int stride(BakedQuad quad) {
        return quad.getVertices().length / 4;
    }

    private static float x(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * stride(quad) + X_OFFSET]);
    }

    private static float y(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * stride(quad) + Y_OFFSET]);
    }

    private static float z(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * stride(quad) + Z_OFFSET]);
    }

    private static boolean testAll(BakedQuad quad, VertexPredicate predicate) {
        for (int i = 0; i < 4; i++) {
            if (!predicate.test(i)) {
                return false;
            }
        }
        return true;
    }

    @FunctionalInterface
    private interface VertexPredicate {
        boolean test(int vertex);
    }
}
