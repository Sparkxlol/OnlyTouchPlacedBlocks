package sparkxlol.modid.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import sparkxlol.modid.tracker.PlacedBlockTracker;

@Mixin(Player.class)
public class OnBlockMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTouchBlock(CallbackInfo cir) {
        Player player = (Player)(Object) this;
        
        if (!player.level().isClientSide()) {
            PlacedBlockTracker.IncrementTick();

            if (player.onGround()) {
                BlockPos pos = player.getOnPos();
                BlockState state = player.level().getBlockState(pos);
                
                // Allows the player to stand on-top of a boat
                if (state.isAir()) return;

                // Allows the player to stand on obsidian (needed for nether portal and end gateway)
                if (state.is(Blocks.OBSIDIAN)) return;

                PlacedBlockTracker.BlockTouched(pos, player);
            }
        }
    }
}
