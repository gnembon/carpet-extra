package carpetextra.dispenser.behaviors;

import net.minecraft.entity.TypedEntityData;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class PlaceBoatOnIceDispenserBehavior implements DispenserBehavior {

    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        Direction facing = pointer.state().get(DispenserBlock.FACING);
        
        @SuppressWarnings("unchecked")
        EntityType<? extends AbstractBoatEntity> boatType = (EntityType<? extends AbstractBoatEntity>) TypedEntityData.fromStack(stack);

        Vec3d vec3d = pointer.centerPos();
        double d = 0.5625 + boatType.getWidth() / 2.0;
        double x = vec3d.getX() + facing.getOffsetX() * d;
        double y = vec3d.getY() + facing.getOffsetY() * 1.125F;
        double z = vec3d.getZ() + facing.getOffsetZ() * d;

        BlockPos frontBlockPos = pointer.pos().offset(facing);
        Block frontBlock = world.getBlockState(frontBlockPos).getBlock();
        BlockState stateBelowFront = world.getBlockState(frontBlockPos.down());

        if (frontBlock == Blocks.AIR && stateBelowFront.isIn(BlockTags.ICE)) {
            AbstractBoatEntity boatEntity = boatType.create(world, SpawnReason.DISPENSER);

            boatEntity.initPosition(x, y, z);
            EntityType.copier(world, stack, null).initialize(boatEntity);
            boatEntity.setYaw(facing.getPositiveHorizontalDegrees());

            world.spawnEntity(boatEntity);
            stack.decrement(1);
            return DispenserBehavior.Result.consume(stack);
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }


    @Override
    public MapCodec<PlaceBoatOnIceDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
