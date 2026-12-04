package com.hlysine.create_power_loader.content;

import com.hlysine.create_power_loader.CPLBlocks;
import com.hlysine.create_power_loader.CreatePowerLoader;
import com.hlysine.create_power_loader.content.trains.CPLGlobalStation;
import com.hlysine.create_power_loader.content.trains.CPLTrain;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.zurrtum.create.content.trains.entity.Train;
import com.zurrtum.create.content.trains.station.GlobalStation;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Server-side smoke tests for the 26.1 Fabric port. Run with {@code ./gradlew runGameTest}.
 */
public class CPLGameTests {
    private static final BlockPos MOTOR = new BlockPos(1, 1, 1);
    private static final BlockPos LOADER = MOTOR.above();

    @GameTest
    public void mixinsApplied(GameTestHelper helper) {
        if (!CPLTrain.class.isAssignableFrom(Train.class)) helper.fail("TrainMixin not applied");
        if (!CPLGlobalStation.class.isAssignableFrom(GlobalStation.class)) helper.fail("GlobalStationMixin not applied");
        helper.succeed();
    }

    @GameTest
    public void dataLoaded(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (String id : new String[]{"empty_andesite_chunk_loader", "empty_brass_chunk_loader"}) {
            var key = ResourceKey.create(Registries.RECIPE, CreatePowerLoader.asResource(id));
            if (server.getRecipeManager().byKey(key).isEmpty()) helper.fail("Missing recipe " + id);
        }
        if (server.getAdvancements().get(CreatePowerLoader.asResource("recipes/misc/empty_andesite_chunk_loader")) == null)
            helper.fail("Missing recipe advancement");
        helper.succeed();
    }

    @GameTest(maxTicks = 200)
    public void andesiteLoaderForcesChunks(GameTestHelper helper) {
        poweredLoaderTest(helper, CPLBlocks.ANDESITE_CHUNK_LOADER);
    }

    @GameTest(maxTicks = 200)
    public void brassLoaderForcesChunks(GameTestHelper helper) {
        poweredLoaderTest(helper, CPLBlocks.BRASS_CHUNK_LOADER);
    }

    /**
     * Motor powers the loader: the loader's chunk gets a ticket. Motor removed: the ticket goes after the grace period.
     */
    private static void poweredLoaderTest(GameTestHelper helper, Block loader) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(MOTOR, AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(CreativeMotorBlock.FACING, Direction.UP));
        BlockState loaderState = loader.defaultBlockState().setValue(AbstractChunkLoaderBlock.FACING, Direction.UP);
        helper.setBlock(LOADER, loaderState);
        CreativeMotorBlockEntity motor = helper.getBlockEntity(MOTOR, CreativeMotorBlockEntity.class);
        motor.generatedSpeed.setValue(256);

        BlockPos loaderAbs = helper.absolutePos(LOADER);
        long chunk = ChunkPos.containing(loaderAbs).pack();
        TicketStorage tickets = level.getDataStorage().computeIfAbsent(TicketStorage.TYPE);

        helper.startSequence()
                .thenWaitUntil(() -> {
                    LongSet owned = ChunkTickets.ForcedChunksData.get(level).blockOwners.get(loaderAbs);
                    helper.assertTrue(owned != null && owned.contains(chunk), "Loader does not own its chunk");
                    helper.assertTrue(hasTicket(tickets, chunk), "No chunk_loader ticket on the loader's chunk");
                })
                .thenExecute(() -> {
                    // Save format round-trip.
                    var data = ChunkTickets.ForcedChunksData.get(level);
                    Tag saved = ChunkTickets.ForcedChunksData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
                    var decoded = ChunkTickets.ForcedChunksData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
                    helper.assertTrue(decoded.blockOwners.get(loaderAbs).contains(chunk), "ForcedChunksData codec lost the owner");
                    helper.setBlock(MOTOR, Blocks.AIR);
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(!ChunkTickets.ForcedChunksData.get(level).blockOwners.containsKey(loaderAbs),
                            "Unpowered loader still owns chunks");
                    helper.assertTrue(!hasTicket(tickets, chunk), "Ticket not removed after power loss");
                })
                .thenSucceed();
    }

    private static boolean hasTicket(TicketStorage tickets, long chunk) {
        return tickets.getTickets(chunk).stream().anyMatch(t -> t.getType() == ChunkTickets.TICKET_TYPE);
    }
}
