package xmasevent.com.misty.games.brewingcompetition;

import java.util.*;

public class BrewingSectionSelectionManager
{
    private static final Map<String, Map<BrewingSection, UUID>> TEAM_SECTIONS = new HashMap<>();

    private static final Map<UUID, BrewingSection> PLAYER_SELECTIONS = new HashMap<>();

    public static boolean selectSection(String team, UUID playerUUID, BrewingSection section)
    {
        team = team.toLowerCase();

        Map<BrewingSection, UUID> sections =
                TEAM_SECTIONS.computeIfAbsent(team, key -> new HashMap<>());

        // Check whether the player has already selected.
        if (PLAYER_SELECTIONS.containsKey(playerUUID))
        {
            return false;
        }

        // Check whether another player has claimed this section.
        if (sections.containsKey(section))
        {
            return false;
        }

        sections.put(section, playerUUID);
        PLAYER_SELECTIONS.put(playerUUID, section);

        return true;
    }

    public static BrewingSection getPlayerSection(UUID playerUUID)
    {
        return PLAYER_SELECTIONS.get(playerUUID);
    }

    public static boolean isSectionClaimed(String team, BrewingSection section)
    {
        return TEAM_SECTIONS
                .getOrDefault(team.toLowerCase(), Map.of())
                .containsKey(section);
    }

    public static void reset()
    {
        TEAM_SECTIONS.clear();
        PLAYER_SELECTIONS.clear();
    }

    public static boolean hasPlayerSelected(UUID playerUUID)
    {
        return PLAYER_SELECTIONS.containsKey(playerUUID);
    }

    public static boolean isClaimedByAnotherPlayer(
            String team,
            BrewingSection section,
            UUID playerUUID
    )
    {
        UUID owner = TEAM_SECTIONS
                .getOrDefault(team.toLowerCase(), Map.of())
                .get(section);

        return owner != null && !owner.equals(playerUUID);
    }

    public static List<BrewingSection> getUnclaimedSections(String team)
    {
        Map<BrewingSection, UUID> claimedSections =
                TEAM_SECTIONS.getOrDefault(team.toLowerCase(), Map.of());

        return Arrays.stream(BrewingSection.values())
                .filter(section -> !claimedSections.containsKey(section))
                .toList();
    }
}