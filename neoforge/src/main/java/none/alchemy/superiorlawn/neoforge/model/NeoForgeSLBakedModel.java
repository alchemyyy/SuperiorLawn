package none.alchemy.superiorlawn.neoforge.model;

import none.alchemy.superiorlawn.SLMode;
import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.metadata.SLLayer;
import none.alchemy.superiorlawn.metadata.SLMetadata;
import none.alchemy.superiorlawn.util.LayeredBlockUtils;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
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
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class NeoForgeSLBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private final SLMetadata metadata;

    public NeoForgeSLBakedModel(BakedModel baseModel, SLMetadata metadata) {
        super(baseModel);
        this.metadata = metadata;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return this.originalModel.getModelData(level, pos, state, modelData)
                .derive()
                .with(SLModelData.PROPERTY, new SLModelData(level, pos))
                .build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData,
            @Nullable RenderType renderType) {
        SLModelData context = extraData.get(SLModelData.PROPERTY);
        SLMode mode = SuperiorLawn.get().config.getMode();
        if (state == null || context == null || mode == SLMode.OFF) {
            return this.originalModel.getQuads(state, side, rand, extraData, renderType);
        }

        BlockAndTintGetter world = context.level();
        BlockPos pos = context.pos();

        if (this.metadata.getSnowyModelVariant() != null && SuperiorLawn.get().hasBetterLayer()
                && state.hasProperty(BlockStateProperties.SNOWY) && !state.getValue(BlockStateProperties.SNOWY)) {
            BlockPos upPos = pos.above();
            BlockState up = world.getBlockState(upPos);
            if (!up.isAir()) {
                ResourceLocation stateId = BuiltInRegistries.BLOCK.getKey(up.getBlock());
                if (LayeredBlockUtils.shouldGrassBeSnowy(world, pos, stateId, up, false)) {
                    return this.metadata.getSnowyModelVariant().getQuads(state.setValue(BlockStateProperties.SNOWY, true), side, rand, extraData, renderType);
                }
            }
        }

        List<BakedQuad> originalQuads = this.originalModel.getQuads(state, side, rand, extraData, renderType);
        if (originalQuads.isEmpty()) {
            return originalQuads;
        }

        List<BakedQuad> output = new ArrayList<>(originalQuads.size());
        for (BakedQuad quad : originalQuads) {
            if (SLQuadUtils.canEditQuad(quad)) {
                var layer = this.metadata.getLayer(quad.getTintIndex());
                if (layer.isPresent()) {
                    output.add(transformQuad(world, state, pos, mode, quad, layer.get()));
                    continue;
                }
            }
            output.add(quad);
        }
        return output;
    }

    private static BakedQuad transformQuad(BlockAndTintGetter world, BlockState state, BlockPos pos, SLMode mode, BakedQuad quad, SLLayer layer) {
        if (mode == SLMode.FASTEST) {
            return spriteBake(quad, layer, "connect");
        }

        Direction face = quad.getDirection();
        Direction right = face.getClockWise();
        Direction left = face.getCounterClockWise();

        if (canFullyConnect(world, state, pos, face) && layer.getBakedTexture("connect") != null) {
            return spriteBake(quad, layer, "connect");
        }

        if (mode != SLMode.FANCY) {
            return quad;
        }

        boolean rightMatch = canConnect(world, state, pos.below(), right)
                || (canConnect(world, state, pos, right) && canFullyConnect(world, state, pos.relative(right), face));
        boolean leftMatch = canConnect(world, state, pos.below(), left)
                || (canConnect(world, state, pos, left) && canFullyConnect(world, state, pos.relative(left), face));

        if (rightMatch && leftMatch) {
            return spriteBake(quad, layer, "arch");
        } else if (rightMatch) {
            return spriteBake(quad, layer, "blend_up_m");
        } else if (leftMatch) {
            return spriteBake(quad, layer, "blend_up");
        }
        return quad;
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

        return self == adjacent && (up.isAir() || !up.isFaceSturdy(world, upPos, Direction.DOWN));
    }

    private static BakedQuad spriteBake(BakedQuad quad, SLLayer layer, String texture) {
        var sprite = layer.getBakedTexture(texture);
        return sprite == null ? quad : SLQuadUtils.spriteBake(quad, sprite);
    }
}
