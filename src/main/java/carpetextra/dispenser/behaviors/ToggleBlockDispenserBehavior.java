package carpetextra.dispenser.behaviors;

import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ToggleBlockDispenserBehavior implements DispenserBehavior {
    public static final Set<Block> TOGGLEABLE_BLOCKS = Set.of(
        Blocks.OAK_BUTTON,
        Blocks.SPRUCE_BUTTON,
        Blocks.BIRCH_BUTTON,
        Blocks.JUNGLE_BUTTON,
        Blocks.ACACIA_BUTTON,
        Blocks.DARK_OAK_BUTTON,
        Blocks.CRIMSON_BUTTON,
        Blocks.WARPED_BUTTON,
        Blocks.STONE_BUTTON,
        Blocks.MANGROVE_BUTTON,
        Blocks.BAMBOO_BUTTON,
        Blocks.CHERRY_BUTTON,
        Blocks.POLISHED_BLACKSTONE_BUTTON,
        Blocks.LEVER,
        Blocks.REPEATER,
        Blocks.COMPARATOR,
        Blocks.DAYLIGHT_DETECTOR,
        Blocks.REDSTONE_ORE,
        Blocks.JUKEBOX,
        Blocks.NOTE_BLOCK,
        Blocks.REDSTONE_WIRE,
        Blocks.DRAGON_EGG
    );

    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        Direction dispenserFacing = pointer.state().get(DispenserBlock.FACING);
        BlockPos frontBlockPos = pointer.pos().offset(dispenserFacing);
        BlockState frontBlockState = world.getBlockState(frontBlockPos);

        // check if block can be toggled
        if (TOGGLEABLE_BLOCKS.contains(frontBlockState.getBlock())) {
            BlockHitResult hitResult = new BlockHitResult(Vec3d.of(frontBlockPos), dispenserFacing.getOpposite(), frontBlockPos, false);

            // use on block, test if successful
            if (frontBlockState.onUse(world, null, hitResult).isAccepted()) {
                return DispenserBehavior.Result.consume(stack);
            }
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }


    @Override
    public MapCodec<ToggleBlockDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
