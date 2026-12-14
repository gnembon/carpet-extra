package carpetextra.mixins;

import com.google.common.collect.ImmutableSet;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.registry.MutableRegistry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.village.TradeSet;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.poi.PointOfInterestType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(VillagerProfession.class)
public abstract class VillagerProfession_wartFarmMixin
{
    @Shadow
    private static void register(
            MutableRegistry<VillagerProfession> registry,
            RegistryKey<VillagerProfession> key,
            Predicate<RegistryEntry<PointOfInterestType>> heldWorkstation,
            Predicate<RegistryEntry<PointOfInterestType>> acquirableWorkstation,
            ImmutableSet<Item> gatherableItems,
            ImmutableSet<Block> secondaryJobSites,
            @Nullable SoundEvent workSound,
            Int2ObjectMap<RegistryKey<TradeSet>> tradesByLevel
    ) {
        throw new AssertionError();
    }
    private static boolean handled = false;

    @Inject(method = "register(Lnet/minecraft/registry/MutableRegistry;Lnet/minecraft/registry/RegistryKey;Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lcom/google/common/collect/ImmutableSet;Lcom/google/common/collect/ImmutableSet;Lnet/minecraft/sound/SoundEvent;Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;)V", cancellable = true, at = @At("HEAD"))
    private static void registerCleric(MutableRegistry<VillagerProfession> registry, RegistryKey<VillagerProfession> key, Predicate<RegistryEntry<PointOfInterestType>> heldWorkstation, Predicate<RegistryEntry<PointOfInterestType>> acquirableWorkstation, ImmutableSet<Item> gatherableItems, ImmutableSet<Block> secondaryJobSites, @Nullable SoundEvent workSound, Int2ObjectMap<RegistryKey<TradeSet>> tradesByLevel, CallbackInfo ci)
    {
        if (key == VillagerProfession.CLERIC && !handled)
        {
            handled = true; // recursion otherwise. Probably should just be a redirect but let's see if this works. Or even better redirect the accessors/accesses so other mod code doesn't break
            register(registry, key, heldWorkstation, acquirableWorkstation, gatherableItems, ImmutableSet.of(Blocks.SOUL_SAND), workSound, tradesByLevel);
            ci.cancel();
        }
    }
}
