package none.alchemy.superiorlawn.forge.model;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraftforge.client.model.data.ModelProperty;

public record SLModelData(BlockAndTintGetter level, BlockPos pos) {
    public static final ModelProperty<SLModelData> PROPERTY = new ModelProperty<>();
}
