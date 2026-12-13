package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;

public class BrewingOrderManager
{
    private static int currentOrderNumber = 0;

    private static BrewingOrder currentOrder;

    public static void startOrder(MinecraftServer server, BrewingOrder order)
    {
        if (server == null || order == null)
        {
            return;
        }

        currentOrderNumber++;
        currentOrder = order;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6§l========== NEW BREWING ORDER =========="),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eOrder #" + currentOrderNumber + ": §f" + order.getName()),
                false
        );

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§7Required ingredients:"),
                false
        );

        for (String ingredient : order.getIngredients())
        {
            String displayName = ingredient
                    .replace("minecraft:", "")
                    .replace("_", " ");

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§a- " + displayName),
                    false
            );
        }

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6§l======================================"),
                false
        );
    }

    public static void nextOrder(MinecraftServer server)
    {
        BrewingOrder order = BrewingOrderCatalogue.getRandomOrder();
        startOrder(server, order);
    }

    public static int getCurrentOrderNumber()
    {
        return currentOrderNumber;
    }

    public static BrewingOrder getCurrentOrder()
    {
        return currentOrder;
    }

    public static void reset()
    {
        currentOrderNumber = 0;
        currentOrder = null;
    }
}