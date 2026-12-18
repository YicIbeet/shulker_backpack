package org.ibeet.shulkerbackpack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedcore.util.RotatedShapes;

/**
 * Shulker backpack block with a shape matching its three-layer model.
 *
 * <p>The vanilla Sophisticated Backpacks shape includes side pouches and tank
 * space and is derived from its own hard-coded model. Both shulker backpacks
 * pass their model bounds as a {@link VoxelShape} at registration and share this
 * implementation. Overriding the shape directly avoids Sophisticated Backpacks'
 * global shape provider and therefore stays compatible with addons such as
 * Sophisticated Backpacks VH.</p>
 */
public final class ShulkerBackpackBlock extends BackpackBlock {

    private final RotatedShapes shape;

    public ShulkerBackpackBlock(float explosionResistance, VoxelShape shape) {
        super(explosionResistance);
        this.shape = new RotatedShapes(shape);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shape.getRotatedShape(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shape.getRotatedShape(state.getValue(FACING));
    }
}
