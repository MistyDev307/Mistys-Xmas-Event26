package xmasevent.com.misty.games.brewingcompetition;

public enum BrewingSection
{
    NATURE("Nature"),
    CAVE("Cave"),
    NETHER("Nether"),
    BREWING("Brewing");

    private final String displayName;

    BrewingSection(String displayName)
    {
        this.displayName = displayName;
    }

    public String getDisplayName()
    {
        return displayName;
    }
}