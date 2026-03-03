package sparkxlol.modid.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import sparkxlol.modid.tracker.PlacedBlockTracker;

@Mixin(Player.class)
public class OnBlockMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onPlayedTouchBlock(CallbackInfo cir) {
        Player player = (Player)(Object) this;
        
        if (!player.level().isClientSide() && player.onGround()) {
            BlockPos pos = player.getOnPos();
            PlacedBlockTracker.BlockTouched(pos, player);
        }
    }
}
