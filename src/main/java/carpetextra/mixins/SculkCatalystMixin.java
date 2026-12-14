package carpetextra.mixins;

import carpetextra.utils.SculkCatalystXpProvider;
import net.minecraft.block.SculkCatalystBlock;
import net.minecraft.util.math.intprovider.IntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SculkCatalystBlock.class)
public class SculkCatalystMixin {
    // In 26.4 the experience provider is passed to the super constructor at bootstrap
    @ModifyArg(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/SculkDeviceBlock;<init>(Lnet/minecraft/util/math/intprovider/IntProvider;Lnet/minecraft/block/AbstractBlock$Settings;)V"),
        index = 0
    )
    private static IntProvider xpModifier(IntProvider experience) {
        return SculkCatalystXpProvider.INSTANCE;
    }
}
