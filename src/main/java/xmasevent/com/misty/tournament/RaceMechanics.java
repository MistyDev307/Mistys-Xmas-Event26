package xmasevent.com.misty.tournament;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

public class RaceMechanics
{
    public static void register()
    {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers())
            {
                BlockPos blockBelow = player.blockPosition().below();

                if (player.level().getBlockState(blockBelow).is(Blocks.EMERALD_BLOCK))
                {
                    player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST,
                            100,
                            3));
                }// end if

                if (player.level().getBlockState(blockBelow).is(Blocks.GOLD_BLOCK))
                {
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED,
                            100,
                            3));
                }// end if

                if (player.level().getBlockState(blockBelow).is(Blocks.DIAMOND_BLOCK))
                {
                    ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);

                    if (chestItem.isEmpty())
                    {
                        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
                    }// end if
                    else if (!chestItem.is(Items.ELYTRA))
                    {
                        boolean alreadyHasElytra = false;

                        for (int i = 0; i < player.getInventory().getContainerSize(); i++)
                        {
                            ItemStack item = player.getInventory().getItem(i);

                            if (item.is(Items.ELYTRA))
                            {
                                alreadyHasElytra = true;
                                break;
                            }// end of
                        }//end for

                        if (!alreadyHasElytra)
                        {
                            player.getInventory().add(new ItemStack(Items.ELYTRA));
                        }// end if
                    }// end else if
                }// end if

                if (player.level().getBlockState(blockBelow).is(Blocks.CUT_COPPER_SLAB.waxed().unaffected()))
                {
                    player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 0, false, false));
                }// end if

                if (player.level().getBlockState(blockBelow).is(Blocks.NETHERITE_BLOCK))
                {
                    ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);

                    if (chestItem.is(Items.ELYTRA))
                    {
                        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    }// end if

                    for (int i = 0; i < player.getInventory().getContainerSize(); i++)
                    {
                        ItemStack item = player.getInventory().getItem(i);

                        if (item.is(Items.ELYTRA))
                        {
                            player.getInventory().setItem(i, ItemStack.EMPTY);
                        }// end if
                    }// end for
                }// end if
            }// end for


            RaceCheckpointManager.tick(server);
        });

    }// end register method
}// end RaceMech method