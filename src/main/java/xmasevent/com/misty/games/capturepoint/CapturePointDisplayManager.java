package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import net.minecraft.world.entity.EntityTypes;
import java.util.Map;

public class CapturePointDisplayManager
{
    private static final Map<String, Display.TextDisplay> DISPLAYS =
            new HashMap<>();

    private static int updateTicks = 0;

    public static void start(ServerLevel level, CapturePointArena arena)
    {
        // Prevent duplicate displays.
        remove(arena.name());

        Display.TextDisplay display = new Display.TextDisplay(
                EntityTypes.TEXT_DISPLAY,
                level
        );

        BlockPos point = arena.capturePoint();

        display.setPos(
                point.getX() + 0.5,
                point.getY() + 3.0,
                point.getZ() + 0.5
        );

        display.setText(Component.literal("CAPTURE POINT\nAVAILABLE"));
        display.setNoGravity(true);

        level.addFreshEntity(display);

        DISPLAYS.put(arena.name(), display);
    }

    public static void tick(MinecraftServer server)
    {
        updateTicks++;

        // Update every 10 ticks rather than every tick.
        if (updateTicks < 10)
            return;

        updateTicks = 0;

        for (CapturePointArena arena : CapturePointArenaConfig.ARENAS)
        {
            Display.TextDisplay display = DISPLAYS.get(arena.name());

            if (display == null || !display.isAlive())
                continue;

            updateDisplay(server, arena, display);
        }
    }

    private static void updateDisplay(
            MinecraftServer server,
            CapturePointArena arena,
            Display.TextDisplay display)
    {
        int matchRemaining =
                CapturePointArenaCaptureManager.getMatchTimeRemaining(
                        arena.name()
                );

        String timerText = String.format(
                "MATCH TIME\n§e%02d:%02d",
                matchRemaining / 60,
                matchRemaining % 60
        );

        String captureText;

        if (CapturePointArenaCaptureManager.isContested(arena.name()))
        {
            captureText = "CAPTURE POINT\n§cCONTESTED";
        }
        else
        {
            String capturingTeam =
                    CapturePointArenaCaptureManager.getCapturingTeam(
                            arena.name()
                    );

            if (capturingTeam == null)
            {
                captureText = "CAPTURE POINT\n§7AVAILABLE";
            }
            else
            {
                int remaining =
                        CapturePointArenaCaptureManager.getRemainingSeconds(
                                arena.name(),
                                server
                        );

                captureText = "CAPTURING: "
                        + capturingTeam.toUpperCase()
                        + "\n§e"
                        + remaining
                        + " seconds remaining";
            }
        }

        display.setText(Component.literal(
                timerText + "\n\n" + captureText
        ));
    }

    public static void remove(String arenaName)
    {
        Display.TextDisplay display = DISPLAYS.remove(arenaName);

        if (display != null && display.isAlive())
            display.discard();
    }

    public static void removeAll()
    {
        for (String arenaName : DISPLAYS.keySet().toArray(new String[0]))
            remove(arenaName);

        updateTicks = 0;
    }
}