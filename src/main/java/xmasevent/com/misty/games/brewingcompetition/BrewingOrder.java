package xmasevent.com.misty.games.brewingcompetition;

import java.util.List;

public class BrewingOrder
{
    private final String name;
    private final String potionId;
    private final List<String> ingredients;
    private final BrewingModifier modifier;

    public BrewingOrder(String name, String potionId, List<String> ingredients, BrewingModifier modifier)
    {
        this.name = name;
        this.potionId = potionId;
        this.ingredients = List.copyOf(ingredients);
        this.modifier = modifier;
    }

    public String getName()
    {
        return name;
    }

    public String getPotionId()
    {
        return potionId;
    }

    public List<String> getIngredients()
    {
        return ingredients;
    }

    public BrewingModifier getModifier()
    {
        return modifier;
    }
}