package xmasevent.com.misty.games.brewingcompetition;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BrewingOrderCatalogue
{
    private static final List<BrewingOrder> ORDERS = List.of(

            // SWIFTNESS
            new BrewingOrder("Potion of Swiftness", "minecraft:swiftness",
                    List.of("minecraft:nether_wart", "minecraft:sugar"), BrewingModifier.NONE),

            new BrewingOrder("Extended Potion of Swiftness", "minecraft:swiftness",
                    List.of("minecraft:nether_wart", "minecraft:sugar", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Strong Potion of Swiftness", "minecraft:swiftness",
                    List.of("minecraft:nether_wart", "minecraft:sugar", "minecraft:glowstone_dust"), BrewingModifier.STRONG),

            new BrewingOrder("Splash Potion of Swiftness", "minecraft:swiftness",
                    List.of("minecraft:nether_wart", "minecraft:sugar", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // LEAPING
            new BrewingOrder("Potion of Leaping", "minecraft:leaping",
                    List.of("minecraft:nether_wart", "minecraft:rabbit_foot"), BrewingModifier.NONE),

            new BrewingOrder("Extended Potion of Leaping", "minecraft:leaping",
                    List.of("minecraft:nether_wart", "minecraft:rabbit_foot", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Strong Potion of Leaping", "minecraft:leaping",
                    List.of("minecraft:nether_wart", "minecraft:rabbit_foot", "minecraft:glowstone_dust"), BrewingModifier.STRONG),

            new BrewingOrder("Splash Potion of Leaping", "minecraft:leaping",
                    List.of("minecraft:nether_wart", "minecraft:rabbit_foot", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // HEALING
            new BrewingOrder("Potion of Healing", "minecraft:healing",
                    List.of("minecraft:nether_wart", "minecraft:glistering_melon_slice"), BrewingModifier.NONE),

            new BrewingOrder("Strong Potion of Healing", "minecraft:healing",
                    List.of("minecraft:nether_wart", "minecraft:glistering_melon_slice", "minecraft:glowstone_dust"), BrewingModifier.STRONG),

            new BrewingOrder("Splash Potion of Healing", "minecraft:healing",
                    List.of("minecraft:nether_wart", "minecraft:glistering_melon_slice", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // WATER BREATHING
            new BrewingOrder("Potion of Water Breathing", "minecraft:water_breathing",
                    List.of("minecraft:nether_wart", "minecraft:pufferfish"), BrewingModifier.NONE),

            new BrewingOrder("Extended Potion of Water Breathing", "minecraft:water_breathing",
                    List.of("minecraft:nether_wart", "minecraft:pufferfish", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Splash Potion of Water Breathing", "minecraft:water_breathing",
                    List.of("minecraft:nether_wart", "minecraft:pufferfish", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // NIGHT VISION
            new BrewingOrder("Potion of Night Vision", "minecraft:night_vision",
                    List.of("minecraft:nether_wart", "minecraft:golden_carrot"), BrewingModifier.NONE),

            new BrewingOrder("Extended Potion of Night Vision", "minecraft:night_vision",
                    List.of("minecraft:nether_wart", "minecraft:golden_carrot", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Splash Potion of Night Vision", "minecraft:night_vision",
                    List.of("minecraft:nether_wart", "minecraft:golden_carrot", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // TURTLE MASTER
            new BrewingOrder("Potion of the Turtle Master", "minecraft:turtle_master",
                    List.of("minecraft:nether_wart", "minecraft:turtle_scute"), BrewingModifier.NONE),

            new BrewingOrder("Strong Potion of the Turtle Master", "minecraft:turtle_master",
                    List.of("minecraft:nether_wart", "minecraft:turtle_scute", "minecraft:glowstone_dust"), BrewingModifier.STRONG),

            new BrewingOrder("Extended Potion of the Turtle Master", "minecraft:turtle_master",
                    List.of("minecraft:nether_wart", "minecraft:turtle_scute", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Splash Potion of the Turtle Master", "minecraft:turtle_master",
                    List.of("minecraft:nether_wart", "minecraft:turtle_scute", "minecraft:gunpowder"), BrewingModifier.SPLASH),

            // SLOW FALLING
            new BrewingOrder("Potion of Slow Falling", "minecraft:slow_falling",
                    List.of("minecraft:nether_wart", "minecraft:phantom_membrane"), BrewingModifier.NONE),

            new BrewingOrder("Extended Potion of Slow Falling", "minecraft:slow_falling",
                    List.of("minecraft:nether_wart", "minecraft:phantom_membrane", "minecraft:redstone"), BrewingModifier.EXTENDED),

            new BrewingOrder("Splash Potion of Slow Falling", "minecraft:slow_falling",
                    List.of("minecraft:nether_wart", "minecraft:phantom_membrane", "minecraft:gunpowder"), BrewingModifier.SPLASH)
    );

    public static List<BrewingOrder> getAllOrders()
    {
        return ORDERS;
    }

    public static BrewingOrder getRandomOrder()
    {
        int index = ThreadLocalRandom.current().nextInt(ORDERS.size());
        return ORDERS.get(index);
    }
}