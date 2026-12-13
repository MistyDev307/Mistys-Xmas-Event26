package xmasevent.com.misty.games.spleef;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class SpleefSnowManager
{
    public static void register()
    {
        // Control which blocks players are allowed to break.
        PlayerBlockBreakEvents.BEFORE.register(
                (world, player, pos, state, blockEntity) ->
                {
                    if (!SpleefManager.isGameRunning())
                        return true;

                    if (!SpleefManager.isGameStarted())
                        return false;

                    if (!(player instanceof ServerPlayer serverPlayer))
                        return false;

                    if (!SpleefPlayerManager.isParticipant(serverPlayer)
                            || SpleefEliminationManager.isEliminated(serverPlayer))
                        return false;

                    int arenaIndex = SpleefManager.getCurrentRound() - 1;

                    if (arenaIndex < 0 || arenaIndex >= SpleefArenaConfig.ARENA_BOUNDS.length)
                        return false;

                    double[] bounds = SpleefArenaConfig.ARENA_BOUNDS[arenaIndex];

                    boolean insideArena =
                            pos.getX() >= bounds[0] && pos.getX() <= bounds[1]
                                    && pos.getZ() >= bounds[2] && pos.getZ() <= bounds[3];

                    if (!insideArena)
                        return false;

                    return state.getBlock() == Blocks.SNOW_BLOCK
                            || state.getBlock() == Blocks.SNOW;
                }
        );

        // Reward players for successfully breaking snow.
        PlayerBlockBreakEvents.AFTER.register(
                (world, player, pos, state, blockEntity) ->
                {
                    if (!(player instanceof ServerPlayer serverPlayer))
                        return;

                    if (!SpleefManager.isGameRunning()
                            || !SpleefManager.isGameStarted())
                        return;

                    if (!SpleefPlayerManager.isParticipant(serverPlayer)
                            || SpleefEliminationManager.isEliminated(serverPlayer))
                        return;

                    serverPlayer.getInventory().add(
                            new ItemStack(Items.SNOWBALL)
                    );
                }
        );
    }
}