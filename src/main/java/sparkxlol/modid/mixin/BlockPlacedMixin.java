package sparkxlol.modid.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import sparkxlol.modid.tracker.PlacedBlockTracker;

@Mixin(BlockItem.class)
public class BlockPlacedMixin {
    @Inject(method = "place", at = @At("TAIL"))
    private void onPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction() && !context.getLevel().isClientSide()) {
            BlockPos pos = context.getClickedPos();
            PlacedBlockTracker.BlockPlaced(pos);
        }
    }
}