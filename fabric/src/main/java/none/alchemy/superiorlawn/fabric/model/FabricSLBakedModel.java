package none.alchemy.superiorlawn.fabric.model;

import it.unimi.dsi.fastutil.ints.Int2BooleanFunction;
import none.alchemy.superiorlawn.SLMode;
import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.metadata.SLLayer;
import none.alchemy.superiorlawn.metadata.SLMetadata;
import none.alchemy.superiorlawn.util.LayeredBlockUtils;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.function.Supplier;

public final class FabricSLBakedModel extends ForwardingBakedModel {
    private final SLMetadata metadata;

    public FabricSLBakedModel(BakedModel baseModel, SLMetadata metadata) {
        this.wrapped = baseModel;
        this.metadata = metadata;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter world, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
        SLMode mode = SuperiorLawn.get().config.getMode();

        if (mode == SLMode.OFF) {
            super.emitBlockQuads(world, state, pos, randomSupplier, context);
            return;
        }

        if (this.metadata.getSnowyModelVariant() != null && SuperiorLawn.get().hasBetterLayer()
                && state.hasProperty(BlockStateProperties.SNOWY) && !state.getValue(BlockStateProperties.SNOWY)) {
            BlockPos upPos = pos.above();
            BlockState up = world.getBlockState(upPos);
            if (!up.isAir()) {
                ResourceLocation stateId = BuiltInRegistries.BLOCK.getKey(up.getBlock());
                if (LayeredBlockUtils.shouldGrassBeSnowy(world, pos, stateId, up, false)) {
                    ((FabricBakedModel) this.metadata.getSnowyModelVariant())
                            .emitBlockQuads(world, state.setValue(BlockStateProperties.SNOWY, true), pos, randomSupplier, context);
                    return;
                }
            }
        }

        context.pushTransform(quad -> {
            if (canEditQuad(quad)) {
                this.metadata.getLayer(quad.colorIndex()).ifPresent(layer -> transformQuad(world, state, pos, mode, quad, layer));
            }
            return true;
        });
        super.emitBlockQuads(world, state, pos, randomSupplier, context);
        context.popTransform();
    }

    private static void transformQuad(BlockAndTintGetter world, BlockState state, BlockPos pos, SLMode mode, MutableQuadView quad, SLLayer layer) {
        if (mode == SLMode.FASTEST) {
            spriteBake(quad, layer, "connect");
            return;
        }

        Direction face = quad.nominalFace();
        Direction right = face.getClockWise();
        Direction left = face.getCounterClockWise();

        if (canFullyConnect(world, state, pos, face) && spriteBake(quad, layer, "connect")) {
            return;
        }

        if (mode != SLMode.FANCY) {
            return;
        }

        boolean rightMatch = canConnect(world, state, pos.below(), right)
                || (canConnect(world, state, pos, right) && canFullyConnect(world, state, pos.relative(right), face));
        boolean leftMatch = canConnect(world, state, pos.below(), left)
                || (canConnect(world, state, pos, left) && canFullyConnect(world, state, pos.relative(left), face));

        if (rightMatch && leftMatch) {
            spriteBake(quad, layer, "arch");
        } else if (rightMatch) {
            spriteBake(quad, layer, "blend_up_m");
        } else if (leftMatch) {
            spriteBake(quad, layer, "blend_up");
        }
    }

    private static boolean canEditQuad(QuadView quad) {
        if (quad.nominalFace().getAxis() == Direction.Axis.Y) {
            return false;
        }

        if (testAll(i -> quad.y(i) > 1.0F || quad.y(i) < 0.0F)) {
            return false;
        }

        if (quad.nominalFace().getAxis() == Direction.Axis.X) {
            return !testAll(i -> quad.z(i) != 0.0F) || !testAll(i -> quad.z(i) != 1.0F);
        } else if (quad.nominalFace().getAxis() == Direction.Axis.Z) {
            return !testAll(i -> quad.x(i) != 0.0F) || !testAll(i -> quad.x(i) != 1.0F);
        }

        return true;
    }

    private static boolean testAll(Int2BooleanFunction tester) {
        for (int i = 0; i < 4; i++) {
            if (!tester.get(i)) {
                return false;
            }
        }
        return true;
    }

    private static boolean canFullyConnect(BlockAndTintGetter world, BlockState self, BlockPos selfPos, Direction direction) {
        return canConnect(world, self, selfPos, selfPos.relative(direction).below());
    }

    private static boolean canConnect(BlockAndTintGetter world, BlockState self, BlockPos start, Direction direction) {
        return canConnect(world, self, start, start.relative(direction));
    }

    private static boolean canConnect(BlockAndTintGetter world, BlockState self, BlockPos selfPos, BlockPos adjacentPos) {
        BlockState adjacent = world.getBlockState(adjacentPos);
        BlockPos upPos = adjacentPos.above();
        BlockState up = world.getBlockState(upPos);

        if (SuperiorLawn.get().hasBetterLayer() && self.getBlock() instanceof SnowyDirtBlock) {
            boolean selfSnowy = self.getValue(BlockStateProperties.SNOWY);
            if (selfSnowy && !up.isAir()) {
                if (up.is(Blocks.SNOW)) {
                    return true;
                } else if (adjacent.getBlock() instanceof SnowyDirtBlock) {
                    ResourceLocation stateId = BuiltInRegistries.BLOCK.getKey(up.getBlock());
                    if (LayeredBlockUtils.shouldGrassBeSnowy(world, adjacentPos, stateId, up, true)) {
                        return true;
                    }
                }
            }
        }

        return canConnect(self, adjacent) && (up.isAir() || !up.isFaceSturdy(world, upPos, Direction.DOWN));
    }

    private static boolean canConnect(BlockState self, BlockState adjacent) {
        return self == adjacent;
    }

    private static boolean spriteBake(MutableQuadView quad, SLLayer layer, String texture) {
        var sprite = layer.getBakedTexture(texture);
        if (sprite != null) {
            quad.spriteBake(sprite, MutableQuadView.BAKE_LOCK_UV);
        }
        return sprite != null;
    }
}
