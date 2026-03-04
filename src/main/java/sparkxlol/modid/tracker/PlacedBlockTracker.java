package sparkxlol.modid.tracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;

public class PlacedBlockTracker {
    private static final HashMap<ChunkPos, Set<BlockPos>> loadedChunks = new HashMap<>();
    private static int TICKS_TO_WAIT = 10 * 20; // 10 second wait time on initialization
    private static int ticksWaited = 0;

    public static final Codec<Set<BlockPos>> BLOCK_POS_SET_CODEC = 
        BlockPos.CODEC.listOf().xmap(
            HashSet::new, 
            ArrayList::new
        );

    public static final AttachmentType<Set<BlockPos>> PLACED_BLOCKS = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath("onlytouchplacedblocks", "placed_block_data"),
        builder -> builder
            .initializer(HashSet::new)
            .persistent(BLOCK_POS_SET_CODEC)
            .copyOnDeath()
    );

    public void init() {
        registerEvents();
    }

    private void registerEvents() {
        ServerChunkEvents.CHUNK_LOAD.register((server, chunk) -> {
            if (chunk.hasAttached(PLACED_BLOCKS)) {
                loadedChunks.put(chunk.getPos(), chunk.getAttached(PLACED_BLOCKS));
            }
            else {
                loadedChunks.put(chunk.getPos(), new HashSet<>());
            }
        });

        ServerChunkEvents.CHUNK_UNLOAD.register((server, chunk) -> {
            if (loadedChunks.containsKey(chunk.getPos())) {
                chunk.setAttached(PLACED_BLOCKS, loadedChunks.get(chunk.getPos()));
                loadedChunks.remove(chunk.getPos());
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            ResetTicksWaited();
        });
    }

    public static void BlockPlaced(BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        
        if (loadedChunks.containsKey(chunkPos)) {
            loadedChunks.get(chunkPos).add(pos);
        }
        else {
            loadedChunks.put(chunkPos, new HashSet<>());
            loadedChunks.get(chunkPos).add(pos);
        }
    }

    public static void BlockRemoved(BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        
        if (loadedChunks.containsKey(chunkPos)) {
            loadedChunks.get(chunkPos).remove(pos);
        }
    }

    public static void BlockTouched(BlockPos pos, Player player) {
        if (ticksWaited <= TICKS_TO_WAIT) return;

        ChunkPos chunkPos = new ChunkPos(pos);

        if (!loadedChunks.containsKey(chunkPos) || !loadedChunks.get(chunkPos).contains(pos)) {
            player.kill((ServerLevel) player.level());
        }
    }

    public static void ResetTicksWaited() {
        ticksWaited = 0;
    }

    public static void IncrementTick() {
        ticksWaited++;
    }
}