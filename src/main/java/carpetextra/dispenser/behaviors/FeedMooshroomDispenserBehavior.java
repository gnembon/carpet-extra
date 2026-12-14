package carpetextra.dispenser.behaviors;

import java.util.List;
import java.util.Optional;

import carpetextra.mixins.MooshroomEntity_StatusEffectAccessorMixin;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.SuspiciousStewIngredient;
import net.minecraft.block.dispenser.DispenserBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.component.type.SuspiciousStewEffectsComponent;
import net.minecraft.entity.EntityTypes;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.EffectParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class FeedMooshroomDispenserBehavior implements DispenserBehavior {
    @Override
    public DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        ServerWorld world = pointer.world();
        BlockPos frontBlockPos = pointer.pos().offset(pointer.state().get(DispenserBlock.FACING));

        // check if item is in SMALL_FLOWERS item tag
        if (SuspiciousStewIngredient.of(stack.getItem()) != null)
        {
            // get brown mooshrooms in front of dispenser
            List<MooshroomEntity> mooshrooms = world.getEntitiesByType(EntityTypes.MOOSHROOM, new Box(frontBlockPos), EntityPredicates.VALID_LIVING_ENTITY.and((mooshroom) -> {
                return ((MooshroomEntity) mooshroom).getVariant() == MooshroomEntity.Variant.BROWN;
            }));

            // check all mooshrooms
            for (MooshroomEntity mooshroom : mooshrooms) {
                MooshroomEntity_StatusEffectAccessorMixin mooshroomAccessor = (MooshroomEntity_StatusEffectAccessorMixin) mooshroom;

                // check if mooshroom has no stew effect
                if (mooshroomAccessor.getStewEffects() == null) {
                    // get stew effect and length for flower
                	Optional<SuspiciousStewEffectsComponent> effect = mooshroomAccessor.invokeGetStewEffectFrom(stack);

                    // check if effect is present
                    if (effect.isPresent()) {

                        // set stew effect for mooshroom
                        mooshroomAccessor.setStewEffects(effect.get());

                        // play sound effect and show particles
                        world.playSound(null, frontBlockPos, SoundEvents.ENTITY_MOOSHROOM_EAT, SoundCategory.NEUTRAL, 2.0F, 1.0F);
                        EffectParticleEffect effectParticleEffect = EffectParticleEffect.of(ParticleTypes.EFFECT, -1, 1.0F);
                        for (int j = 0; j < 4; j++) {
                            world.spawnParticles(
                                    effectParticleEffect,
                                    mooshroom.getX() + mooshroom.getRandom().nextDouble() / 2.0,
                                    mooshroom.getBodyY(0.5),
                                    mooshroom.getZ() + mooshroom.getRandom().nextDouble() / 2.0,
                                    1,
                                    0.0,
                                    mooshroom.getRandom().nextDouble() / 5.0,
                                    0.0,
                                    0.1D
                                );
                        }

                        // remove a flower and return stack
                        stack.decrement(1);
                        return DispenserBehavior.Result.consume(stack);
                    }
                }
            }
        }

        // fail to dispense
        return DispenserBehavior.Result.fail();
    }


    @Override
    public MapCodec<FeedMooshroomDispenserBehavior> getCodec() {
        return MapCodec.unit(this);
    }
}
