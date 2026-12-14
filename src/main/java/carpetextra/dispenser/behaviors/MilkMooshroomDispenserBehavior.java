package carpetextra.dispenser.behaviors;

import java.util.List;

import carpetextra.dispenser.DispenserBehaviorHelper;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import carpetextra.mixins.MooshroomEntity_StatusEffectAccessorMixin;
import net.minecraft.block.DispenserBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.SuspiciousStewEffectsComponent;
import net.minecraft.entity.EntityTypes;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class MilkMooshroomDispenserBehavior extends DispenserBehaviorHelper {
    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        BlockPos frontBlockPos = pointer.pos().offset(pointer.state().get(DispenserBlock.FACING));
        Box frontBlockBox = new Box(frontBlockPos);

        // get non-baby mooshrooms in front of dispenser
        List<MooshroomEntity> mooshrooms = world.getEntitiesByType(EntityTypes.MOOSHROOM, frontBlockBox, EntityPredicates.VALID_LIVING_ENTITY.and((entity) -> {
            return !((MooshroomEntity) entity).isBaby();
        }));

        if(!mooshrooms.isEmpty()) {
            // get mushroom/suspicious stew
            ItemStack stewStack = getStewType(mooshrooms);

            // get milking sound effect depending if stew is sus
            SoundEvent stewMilkSound = stewStack.getItem() == Items.SUSPICIOUS_STEW ? SoundEvents.ENTITY_MOOSHROOM_SUSPICIOUS_MILK : SoundEvents.ENTITY_MOOSHROOM_MILK;

            // play sound
            world.playSound(null, frontBlockPos, stewMilkSound, SoundCategory.NEUTRAL, 1.0F, 1.0F);

            // add or dispense stew
            return DispenserBehavior.Result.consume(this.addOrDispense(pointer, stack, stewStack));
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }

    private static ItemStack getStewType(List<MooshroomEntity> mooshrooms) {
        // check each mooshroom for stew effect, return suspicious stew of that type if exists
        for (MooshroomEntity mooshroom : mooshrooms) {
            // from MooshroomEntity#interact
            MooshroomEntity_StatusEffectAccessorMixin mooshroomAccessor = (MooshroomEntity_StatusEffectAccessorMixin) mooshroom;
            SuspiciousStewEffectsComponent stewEffects = mooshroomAccessor.getStewEffects();
            if (stewEffects != null) {
                // create suspicious stew and add mooshroom's stew effect to it
                ItemStack stewStack = new ItemStack(Items.SUSPICIOUS_STEW);
                stewStack.set(DataComponentTypes.SUSPICIOUS_STEW_EFFECTS, stewEffects);

                // clear mooshroom's stew effect
                mooshroomAccessor.setStewEffects(null);

                return stewStack;
            }
        }

        // return regular mushroom stew if no stew effects exist
        return new ItemStack(Items.MUSHROOM_STEW);
    }


    @Override
    public MapCodec<MilkMooshroomDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
