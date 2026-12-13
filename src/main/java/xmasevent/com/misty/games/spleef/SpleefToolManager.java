package xmasevent.com.misty.games.spleef;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public class SpleefToolManager
{
    public static void giveShovel(MinecraftServer server, ServerPlayer player)
    {
        ItemStack shovel = new ItemStack(Items.NETHERITE_SHOVEL);

        var enchantmentRegistry =
                server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        shovel.enchant(
                enchantmentRegistry.getOrThrow(Enchantments.EFFICIENCY),
                5
        );

        shovel.enchant(
                enchantmentRegistry.getOrThrow(Enchantments.UNBREAKING),
                3
        );

        player.getInventory().setItem(0, shovel);

        player.getInventory().setItem(1, new ItemStack(Items.WIND_CHARGE, 2));
    }

    public static void giveShovels(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!SpleefPlayerManager.isParticipant(player))
                continue;

            if (SpleefEliminationManager.isEliminated(player))
                continue;

            giveShovel(server, player);
        }
    }
}