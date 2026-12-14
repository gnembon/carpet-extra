package carpetextra.mixins;

import carpetextra.CarpetExtraSettings;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityTypes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HostileEntity.class)
public abstract class StrayEntityMixin
{
    // 26.4 moved the stray spawn check into HostileEntity#canSpawnInDarkUnderSky.
    // Inject at RETURN (instead of redirecting isSkyVisible) to avoid clashing with Carpet's own redirect.
    @Inject(method = "canSpawnInDarkUnderSky", at = @At("RETURN"), cancellable = true)
    private static void allowStraySpawningInIgloos(EntityType<?> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random, CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValue() || !CarpetExtraSettings.straySpawningInIgloos || type != EntityTypes.STRAY || !(world instanceof ServerWorld)) {
            return;
        }
        Structure structure = world.getRegistryManager().getOrThrow(RegistryKeys.STRUCTURE).get(StructureKeys.IGLOO);
        if (!((ServerWorld) world).getStructureAccessor().getStructureAt(pos, structure).getChildren().isEmpty()) {
            cir.setReturnValue(true);
        }
    }
}
