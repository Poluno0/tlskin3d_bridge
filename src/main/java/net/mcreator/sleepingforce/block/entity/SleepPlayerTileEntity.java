package net.mcreator.sleepingforce.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Заглушка ТОЛЬКО для компиляции. В готовый jar не попадает (см. exclude в build.gradle). */
public class SleepPlayerTileEntity extends BlockEntity {
    public SleepPlayerTileEntity(BlockPos pos, BlockState state) {
        super(null, pos, state);
    }
}
