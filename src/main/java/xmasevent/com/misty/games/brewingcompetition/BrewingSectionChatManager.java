package xmasevent.com.misty.games.brewingcompetition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;

public class BrewingSectionChatManager
{
    public static void sendSelectionMessage(ServerPlayer player)
    {
        player.sendSystemMessage(Component.literal(" "));
        player.sendSystemMessage(
                Component.literal("Which section would you like to work in?")
                        .withStyle(style -> style.withBold(true))
        );

        sendOption(player, BrewingSection.NATURE, "§a");
        sendOption(player, BrewingSection.CAVE, "§6");
        sendOption(player, BrewingSection.NETHER, "§c");
        sendOption(player, BrewingSection.BREWING, "§d");
    }

    private static void sendOption(
            ServerPlayer player,
            BrewingSection section,
            String colour
    )
    {
        Component option = Component.literal(
                colour + "▶ " + section.getDisplayName()
        ).withStyle(style -> style
                .withBold(true)
                .withClickEvent(new ClickEvent.RunCommand(
                        "/brewingsection " + section.name().toLowerCase()
                ))
                .withHoverEvent(new HoverEvent.ShowText(
                        Component.literal("Click to select " + section.getDisplayName())
                ))
        );

        player.sendSystemMessage(option);
    }
}