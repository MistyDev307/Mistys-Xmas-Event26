package xmasevent.com.misty.games.snowballshowdown;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;


public class SnowballPickupManager
{
    private static final int MIN_X = 449;
    private static final int MAX_X = 499;

    private static final int MIN_Z = 439;
    private static final int MAX_Z = 516;

    private static final int MAX_Y = 13;

    private static final int MAX_PICKUPS = 8;
    private static final int SNOWBALLS_PER_PICKUP = 3;
    private static final int RESPAWN_DELAY = 100;

    private static final Random RANDOM = new Random();

    private static final List<PickupSlot> PICKUPS = new ArrayList<>();

    private static boolean running = false;

    private static class PickupSlot
    {
        UUID entityId;
        int respawnTimer;

        PickupSlot(UUID entityId)
        {
            this.entityId = entityId;
            this.respawnTimer = 0;
        }// end
    }// end PickupSlot method

    public static void  register()
    {
        ServerTickEvents.END_SERVER_TICK.register(SnowballPickupManager::tick);
    }// end rigister method

    public static void start(MinecraftServer server)
    {
        clear(server);
        running = true;

        for (int i = 0; i < MAX_PICKUPS; ++i)
        {
            spawnPickup(server);
        }// end for
    }// end start method

    private static void tick(MinecraftServer server)
    {
        if (!running)
        {
            return;
        }// end if

        ServerLevel level = server.overworld();

        for (PickupSlot pickup : PICKUPS)
        {
            if (level.getEntity(pickup.entityId) == null)
            {
                pickup.respawnTimer++;

                if (pickup.respawnTimer >= RESPAWN_DELAY)
                {
                    spawnReplacement(server,pickup);
                }// end if
            }// end if
        }// end for
    }// end tick method

    private static void spawnPickup(MinecraftServer server)
    {
        ServerLevel level = server.overworld();

        BlockPos position = findRandomPosition(level);

        if (position == null)
        {
            return;
        }// end if

        ItemEntity entity = new ItemEntity(
                level,
                position.getX() + 0.5,
                position.getY() + 0.1,
                position.getZ() + 0.5,
                new ItemStack(Items.SNOWBALL,SNOWBALLS_PER_PICKUP));

        entity.setPickUpDelay(10);
        level.addFreshEntity(entity);
        PICKUPS.add(new PickupSlot(entity.getUUID()));
    }// end method

    private static void spawnReplacement(MinecraftServer server, PickupSlot pickup)
    {
        ServerLevel level = server.overworld();
        BlockPos position = findRandomPosition(level);

        if (position == null)
        {
            return;
        }// end if

        ItemEntity entity = new ItemEntity(
                level,
                position.getX() + 0.5,
                position.getY() + 0.1,
                position.getZ() + 0.5,
                new ItemStack(Items.SNOWBALL,SNOWBALLS_PER_PICKUP));

        entity.setPickUpDelay(10);
        level.addFreshEntity(entity);

        pickup.entityId = entity.getUUID();
        pickup.respawnTimer = 0;
    }// end spawnReplacement method

    private static BlockPos findRandomPosition (ServerLevel level)
    {
        for (int attempt = 0; attempt < 30; ++attempt)
        {
            int x = RANDOM.nextInt(MIN_X, MAX_X + 1);
            int z = RANDOM.nextInt(MIN_Z, MAX_Z + 1);

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

            if (y > MAX_Y + 1)
            {
                continue;
            }// end if

            BlockPos ground  = new BlockPos(x, y - 1, z);
            BlockPos spawn = new BlockPos(x,y,z);
            BlockPos aboveSpawn = new BlockPos(x, y + 1, z);

            if(!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP))
            {
                continue;
            }// end if

            if (!level.getBlockState(spawn).isAir()|| !level.getBlockState(aboveSpawn).isAir())
            {
                continue;
            }// end if

            if (!level.getFluidState(spawn).isEmpty())
            {
                continue;
            }// end if

            return spawn;
        }// end for

        return null;
    }// end method

    public static void clear(MinecraftServer server)
    {
        running = false;

        ServerLevel level = server.overworld();

        for (PickupSlot pickup : PICKUPS)
        {
            var entity = level.getEntity(pickup.entityId);

            if (entity != null)
            {
                entity.discard();
            }// end if
        }// end for

        PICKUPS.clear();
    }

}// end class
