package carpetextra.dispenser.behaviors;

import java.util.List;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityTypes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class FillMinecartDispenserBehavior implements DispenserBehavior {
    private final EntityType<? extends AbstractMinecartEntity> MINECART_TYPE;

    public FillMinecartDispenserBehavior(EntityType<? extends AbstractMinecartEntity> minecartType) {
        this.MINECART_TYPE = minecartType;
    }

    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        BlockPos frontBlockPos = pointer.pos().offset(pointer.state().get(DispenserBlock.FACING));
        Box frontBlockBox = new Box(frontBlockPos);

        // get non-mounted minecarts in front of dispenser
        List<MinecartEntity> minecarts = world.getEntitiesByType(EntityTypes.MINECART, frontBlockBox, EntityPredicates.NOT_MOUNTED);

        if(!minecarts.isEmpty()) {
            // choose a random minecart in front of dispenser to fill
            MinecartEntity oldMinecart = minecarts.get(world.getRandom().nextInt(minecarts.size()));
            AbstractMinecartEntity newMinecart = (AbstractMinecartEntity) this.MINECART_TYPE.create(world, SpawnReason.DISPENSER);
            newMinecart.setPosition(oldMinecart.getX(), oldMinecart.getY(), oldMinecart.getZ());

            // Copy data from original minecart to new minecart
            // Possibly missing some things to copy here. Add more if needed
            newMinecart.setVelocity(oldMinecart.getVelocity());
            newMinecart.setPitch(oldMinecart.getPitch());
            newMinecart.setYaw(oldMinecart.getYaw());
            newMinecart.setCustomName(oldMinecart.getCustomName());
            newMinecart.setFireTicks(oldMinecart.getFireTicks());


            // remove old minecart, spawn new minecart
            oldMinecart.discard();
            world.spawnEntity(newMinecart);

            // decrement item and return
            stack.decrement(1);
            return DispenserBehavior.Result.consume(stack);
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }


    @Override
    public MapCodec<FillMinecartDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
