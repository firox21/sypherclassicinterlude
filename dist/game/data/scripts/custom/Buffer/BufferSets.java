package custom.Buffer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.syphercore.gameserver.model.actor.Player;

/**
 * What Christina can cast: the pages with their buffs and the two one-click profiles.<br>
 * The names in the comments are the ones of the owner's list; BUFF_NAMES.txt shows the in-game name of every skill.
 */
final class BufferSets
{
	static final Map<String, List<Integer>> PAGES = new LinkedHashMap<>();
	static
	{
		// Acumen, Empower, Wild Magic, Concentration, Clarity, Berserker Spirit, Haste, Might, Focus, Death Whisper, Vampiric Rage, Wind Walk
		PAGES.put("power", List.of(1085, 1059, 1303, 1078, 1397, 1062, 1086, 1068, 1077, 1242, 1268, 1204));
		// Shield, Blessed Body, Blessed Shield, Agility, Greater Shield, Mental Shield, Magic Barrier, Blessed Soul, Advanced Block, Guidance, Greater Might, Chant of Revenge
		PAGES.put("defence", List.of(1040, 1045, 1243, 1087, 1389, 1035, 1036, 1048, 1304, 1240, 1388, 1284));
		// Elemental Protection, Arcane Protection, Resist Dark, Resist Water, Resist Wind, Divine Protection, Resist Shock, Holy Resistance, Resist Fire, Resist Poison
		PAGES.put("resist", List.of(1352, 1354, 1393, 1182, 1189, 1353, 1259, 1392, 1191, 1033));
		// Wind, Earth, Warding, Vitality, Renewal, Champion, Water, Life, Hunter, Invocation, Storm Guard, Flame Guard, Meditation, Vengeance
		PAGES.put("songs", List.of(268, 264, 267, 304, 349, 364, 266, 265, 269, 270, 308, 306, 363, 305));
		// Mystic, Concentration, Siren's, Fire, Inspiration, Vampire, Aqua Guard, Earth Guard, Shadow, Light, Warrior, Fury
		PAGES.put("dances", List.of(273, 276, 365, 274, 272, 310, 307, 309, 366, 277, 271, 275));
		// Prophecy of Water, Fire, Wind, Chant of Victory, Magnus' Chant, Chant of Spirit, Gift of Queen, Blessing of Queen, Blessing of Seraphim, Gift of Seraphim
		PAGES.put("prophecy", List.of(1355, 1356, 1357, 1363, 1413, 1362, 4700, 4699, 4702, 4703));
	}
	
	/** Pages that exist besides the buff pages. */
	static final Set<String> OTHER_PAGES = Set.of("main");
	
	// Wind Walk, Acumen, Empower, Wild Magic, Berserker Spirit, Mental Shield, Concentration, Clarity, Blessed Body, Shield, Magic Barrier, Greater Shield,
	// Magnus' Chant, Elemental Protection, Arcane Protection, Divine Protection, Gift of Seraphim, Resist Dark, Resist Holy,
	// Song of Wind, Earth, Warding, Vitality, Renewal, Meditation, Dance of Mystic, Siren's Dance, Dance of Concentration, Dance of Aqua Guard, Song of Storm Guard, Song of Invocation
	private static final List<Integer> MAGE = List.of( //
		1204, 1085, 1059, 1303, 1062, 1035, 1078, 1397, 1045, 1040, 1036, 1389, //
		1413, 1352, 1354, 1353, 4703, 1393, 1392, //
		268, 264, 267, 304, 349, 363, 273, 365, 276, 307, 308, 270);
	
	// Wind Walk, Haste, Might, Focus, Berserker Spirit, Death Whisper, Vampiric Rage, Blessed Body, Shield, Magic Barrier, Greater Might, Chant of Victory,
	// Elemental Protection, Arcane Protection, Divine Protection, Blessing of Queen, Resist Dark, Resist Holy,
	// Song of Wind, Earth, Warding, Vitality, Renewal, Champion, Dance of Warrior, Dance of Fury, Dance of Vampire, Dance of Fire, Dance of Aqua Guard, Song of Hunter
	private static final List<Integer> FIGHTER = List.of( //
		1204, 1086, 1068, 1077, 1062, 1242, 1268, 1045, 1040, 1036, 1388, 1363, //
		1352, 1354, 1353, 4699, 1393, 1392, //
		268, 264, 267, 304, 349, 364, 271, 275, 310, 274, 307, 269);
	
	private static final Map<String, List<Integer>> SETS = Map.of("fighter", FIGHTER, "mage", MAGE);
	
	// The names show on the buttons of a player's own sets, their order is the order of the clicks.
	static final List<String> ICONS = List.of("cards", "sword", "blades", "bow", "staff", "shield", "heart", "wolf", "skull", "coins", "castle", "crown");
	
	private BufferSets()
	{
	}
	
	static boolean isPage(String page)
	{
		return PAGES.containsKey(page) || OTHER_PAGES.contains(page);
	}
	
	static boolean isAllowed(int skillId)
	{
		for (List<Integer> ids : PAGES.values())
		{
			if (ids.contains(skillId))
			{
				return true;
			}
		}
		return false;
	}
	
	/** @return the profile that fits the class of the player */
	static String getSetFor(Player player)
	{
		return player.getClassId().isMage() ? "mage" : "fighter";
	}
	
	/** @return the buffs of a profile, empty when the name is unknown */
	static List<Integer> getBuffs(String profile)
	{
		return SETS.getOrDefault(profile, List.of());
	}
}
