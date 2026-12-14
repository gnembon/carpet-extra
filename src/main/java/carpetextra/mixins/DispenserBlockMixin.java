package carpetextra.mixins;

import java.util.List;

import carpetextra.CarpetExtraSettings;
import carpetextra.utils.PlaceBlockDispenserBehavior;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin
{
    // this is old code to keep dispenserPlacesBlocks working as is
    // new behaviors should go in CarpetExtraDispenserBehaviors class
    @Inject(method = "getBehaviorsForItem", at = @At("HEAD"), cancellable = true)
    private void getBehaviorsForItem(ServerWorld world, ItemStack stack, CallbackInfoReturnable<List<DispenserBehavior>> cir)
    {
        Item item = stack.getItem();
        // in 26.4 the vanilla behaviors come from the item's DISPENSE_BEHAVIOR component
        if (CarpetExtraSettings.dispenserPlacesBlocks && stack.get(DataComponentTypes.DISPENSE_BEHAVIOR) == null && item instanceof BlockItem)
        {
            if (PlaceBlockDispenserBehavior.canPlace(((BlockItem) item).getBlock()))
            {
                cir.setReturnValue(List.of(PlaceBlockDispenserBehavior.getInstance()));
                cir.cancel();
            }
        }
    }
}
