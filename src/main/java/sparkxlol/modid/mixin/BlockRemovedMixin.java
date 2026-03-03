package sparkxlol.modid.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import sparkxlol.modid.tracker.PlacedBlockTracker;

@Mixin(Level.class)
public class BlockRemovedMixin {
    @SuppressWarnings("resource")
    @Inject(method = "destroyBlock", at = @At("TAIL")) 
    private void onBlockRemoved(BlockPos pos, boolean dropBlock, Entity entity, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;

        if (cir.getReturnValue() && !level.isClientSide()) {
            PlacedBlockTracker.BlockRemoved(pos);
        }
    }
}
