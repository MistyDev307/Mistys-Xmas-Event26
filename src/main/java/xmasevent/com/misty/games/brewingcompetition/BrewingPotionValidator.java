    package xmasevent.com.misty.games.brewingcompetition;

    import net.minecraft.world.item.ItemStack;
    import net.minecraft.world.item.Items;
    import net.minecraft.world.item.alchemy.PotionContents;

    public class BrewingPotionValidator
    {
        public static boolean isCorrectPotion(ItemStack stack, BrewingOrder order)
        {
            if (stack.isEmpty() || order == null)
            {
                return false;
            }

            if (!stack.is(Items.POTION)
                    && !stack.is(Items.SPLASH_POTION))
            {
                return false;
            }

            PotionContents contents = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);

            if (contents == null || contents.potion().isEmpty())
            {
                return false;
            }

            String potionId = contents.potion().get().unwrapKey()
                    .map(key -> key.identifier().toString())
                    .orElse("");

            String expectedPotionId = switch (order.getModifier())
            {
                case NONE, SPLASH -> order.getPotionId();
                case EXTENDED -> order.getPotionId().replace(
                        "minecraft:", "minecraft:long_");
                case STRONG -> order.getPotionId().replace(
                        "minecraft:", "minecraft:strong_");
            };

            if (!potionId.equals(expectedPotionId))
            {
                return false;
            }

            boolean splash = stack.is(Items.SPLASH_POTION);

            return switch (order.getModifier())
            {
                case NONE, EXTENDED, STRONG -> !splash;
                case SPLASH -> splash;
            };
        }
    }