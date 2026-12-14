package carpetextra.dispenser.behaviors;

import java.util.Set;

import carpetextra.dispenser.DispenserItemUsageContext;
import carpetextra.helpers.BlockTransformHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class TillSoilDispenserBehavior implements DispenserBehavior {
    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        Direction dispenserFacing = pointer.state().get(DispenserBlock.FACING);
        BlockPos frontBlockPos = pointer.pos().offset(dispenserFacing);

        // check block in front of dispenser and one block down
        for(int i = 0; i < 2; i++) {
            BlockPos hoeBlockPos = frontBlockPos.down(i);
            BlockState hoeBlockState = world.getBlockState(hoeBlockPos);
            Block hoeBlock = hoeBlockState.getBlock();

            // check if hoe can be used on block
            if(BlockTransformHelper.canTransform(world, hoeBlockPos, stack)) {
                BlockHitResult hitResult = new BlockHitResult(Vec3d.of(hoeBlockPos), dispenserFacing.getOpposite(), hoeBlockPos, false);
                ItemUsageContext context = new DispenserItemUsageContext(world, stack, hitResult);

                // use on block, test if successful
                if(stack.getItem().useOnBlock(context).isAccepted()) {
                    // damage hoe, remove if broken
                    stack.damage(1, world, null, (_) -> stack.setCount(0));
                    return DispenserBehavior.Result.consume(stack);
                }
            }
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }


    @Override
    public MapCodec<TillSoilDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
