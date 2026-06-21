package none.alchemy.superiorlawn.util;

import none.alchemy.superiorlawn.metadata.SLLayerState;
import none.alchemy.superiorlawn.metadata.SLState;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.List;

public final class LayeredBlockUtils {
    private static final List<Direction> HORIZONTAL_DIRECTIONS = Arrays.stream(Direction.values())
            .filter(direction -> direction.getAxis().isHorizontal())
            .toList();

    private LayeredBlockUtils() {
    }

    public static boolean shouldGrassBeSnowy(BlockAndTintGetter world, BlockPos pos, ResourceLocation stateId, BlockState upState, boolean onlyPureSnow) {
        if (upState.getRenderShape() != RenderShape.MODEL) {
            return false;
        }

        SLState state = SLState.getMetadataState(stateId);
        if (!(state instanceof SLLayerState layerState)) {
            return false;
        }

        String[] modelVariant = BlockModelShaper.statePropertiesToString(upState.getValues()).split(",");
        boolean[] shouldTry = {false};
        layerState.forEach(modelVariant, metadata -> {
            if ("snow".equals(metadata.layerType.getName()) && metadata.hasLayerModel()) {
                shouldTry[0] = true;
            }
        });

        return shouldTry[0] && getNearbySnowyBlocks(world, pos.above(), upState.getBlock(), onlyPureSnow) > 1;
    }

    public static int getNearbySnowyBlocks(BlockAndTintGetter world, BlockPos pos, Block type, boolean onlyPureSnow) {
        return getNearbyLayeredBlocks(world, pos, Blocks.SNOW, type, onlyPureSnow);
    }

    public static int getNearbyLayeredBlocks(BlockAndTintGetter world, BlockPos pos, Block layerBlock, Block type, boolean onlySourceBlock) {
        int nearby = 0;
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            BlockPos offsetPos = pos.relative(direction);
            Block block = world.getBlockState(offsetPos).getBlock();
            if (block == type && !onlySourceBlock) {
                if (getNearbyBlockLayers(world, offsetPos, layerBlock) > 1) {
                    nearby++;
                }
            } else if (block == layerBlock) {
                nearby++;
            }
        }
        return nearby;
    }

    public static int getNearbyBlockLayers(BlockAndTintGetter world, BlockPos pos, Block layerBlock) {
        int nearby = 0;
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            if (world.getBlockState(pos.relative(direction)).is(layerBlock)) {
                nearby++;
            }
        }
        return nearby;
    }
}
