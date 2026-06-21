package none.alchemy.superiorlawn.neoforge.model;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public record SLModelData(BlockAndTintGetter level, BlockPos pos) {
    public static final ModelProperty<SLModelData> PROPERTY = new ModelProperty<>();
}
