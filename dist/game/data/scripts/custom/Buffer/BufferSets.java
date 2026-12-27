package custom.Buffer;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.emrgcore.gameserver.enums.ClassId;
import org.emrgcore.gameserver.model.actor.Player;

/**
 * What Aurelia can cast: the pages with their buffs, the ready sets and which set fits which class.<br>
 * A set holds at most 20 buffs and 12 songs with dances. Of the Prophecies and Chant of Victory only one works at a time, the same goes for Greater Might and Greater Shield.
 */
final class BufferSets
{
	static final Map<String, List<Integer>> PAGES = Map.of( //
		"power", List.of(1068, 1388, 1086, 1077, 1242, 1240, 1268, 1062, 1059, 1085, 1303, 1078), //
		"defence", List.of(1040, 1389, 1036, 1045, 1048, 1204, 1087, 1243, 1304, 1035, 1397, 1284), //
		"resist", List.of(1352, 1353, 1354, 1259, 1032, 1033, 1392, 1393, 306, 307, 308, 309), //
		"songs", List.of(264, 265, 266, 267, 268, 269, 270, 304, 305, 349, 363, 364), //
		"dances", List.of(271, 272, 273, 274, 275, 276, 277, 310, 311, 365), //
		"prophecy", List.of(1356, 1355, 1357, 1363, 1413, 1362, 4700, 4699, 4702, 4703));
	
	private static final List<Integer> MAGE = List.of(1059, 1085, 1303, 1078, 1040, 1389, 1036, 1045, 1048, 1204, 1062, 1035, 1259, 1397, 1354, 1355, 273, 276, 365, 264, 267, 268, 304, 349, 363);
	private static final Map<String, List<Integer>> SETS = Map.ofEntries( //
		Map.entry("fighter", List.of(1068, 1388, 1040, 1036, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1087, 1268, 1062, 1035, 1259, 1356, 271, 274, 275, 310, 264, 267, 268, 269, 304, 349, 364)), //
		Map.entry("mage", MAGE), //
		// Vampiric Rage and Dance of the Vampire do nothing for bows.
		Map.entry("archer", List.of(1068, 1388, 1040, 1036, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1087, 1062, 1035, 1259, 1357, 271, 272, 274, 275, 264, 267, 268, 269, 304, 349, 364)), //
		Map.entry("dagger", List.of(1068, 1388, 1040, 1036, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1087, 1268, 1062, 1035, 1259, 1357, 271, 274, 275, 310, 264, 266, 267, 268, 269, 304, 364)), //
		Map.entry("tank", List.of(1068, 1086, 1040, 1389, 1036, 1045, 1048, 1204, 1087, 1243, 1304, 1035, 1259, 1268, 1284, 1352, 1353, 1354, 1356, 271, 275, 310, 264, 267, 268, 304, 305, 349, 364)), //
		Map.entry("healer", List.of(1059, 1085, 1078, 1040, 1389, 1036, 1045, 1048, 1204, 1087, 1035, 1259, 1397, 1352, 1354, 1355, 273, 276, 264, 265, 267, 268, 304, 349, 363)), //
		Map.entry("summoner", MAGE), //
		Map.entry("servitor", List.of(1068, 1388, 1040, 1036, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1087, 1268, 1062, 1035, 1259, 1356, 4699, 271, 274, 275, 310, 264, 267, 268, 269, 304, 349, 364)), //
		Map.entry("pvp_fighter", List.of(1068, 1388, 1040, 1036, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1087, 1268, 1062, 1035, 1259, 1352, 1353, 1354, 1356, 271, 274, 275, 310, 264, 266, 267, 268, 269, 304, 349, 364)), //
		Map.entry("pvp_mage", List.of(1059, 1085, 1303, 1078, 1040, 1389, 1036, 1045, 1048, 1204, 1087, 1062, 1035, 1259, 1397, 1352, 1353, 1354, 1355, 273, 276, 365, 264, 266, 267, 268, 304, 349, 363)), //
		Map.entry("farm_fighter", List.of(1068, 1388, 1040, 1045, 1048, 1204, 1086, 1077, 1242, 1240, 1268, 1062, 1356, 271, 274, 275, 310, 264, 265, 268, 269, 304, 349, 363, 364)), //
		Map.entry("farm_mage", List.of(1059, 1085, 1303, 1078, 1040, 1389, 1045, 1048, 1204, 1062, 1397, 1355, 273, 276, 365, 264, 265, 267, 268, 304, 349, 363)));
	/** Sets with a button of their own. */
	static final Set<String> BUTTONS = Set.of("fighter", "mage", "archer", "dagger", "tank", "healer", "summoner", "pvp", "farm");
	
	// The names show on the buttons of a player's own sets, their order is the order of the clicks.
	static final List<String> ICONS = List.of("cards", "sword", "blades", "bow", "staff", "shield", "heart", "wolf", "skull", "coins", "castle", "crown");
	
	private static final List<ClassId> ARCHERS = List.of(ClassId.HAWKEYE, ClassId.SILVER_RANGER, ClassId.PHANTOM_RANGER);
	private static final List<ClassId> DAGGERS = List.of(ClassId.ROGUE, ClassId.ELVEN_SCOUT, ClassId.ASSASSIN);
	private static final List<ClassId> SINGERS = List.of(ClassId.SWORDSINGER, ClassId.BLADEDANCER);
	private static final List<ClassId> TANKS = List.of(ClassId.KNIGHT, ClassId.ELVEN_KNIGHT, ClassId.PALUS_KNIGHT);
	private static final List<ClassId> HEALERS = List.of(ClassId.CLERIC, ClassId.ORACLE, ClassId.SHILLIEN_ORACLE);
	
	private BufferSets()
	{
	}
	
	static boolean isAllowed(int skillId)
	{
		return PAGES.values().stream().anyMatch(ids -> ids.contains(skillId));
	}
	
	/** @return the set button that fits the class of the player */
	static String getSetFor(Player player)
	{
		final ClassId playerClass = player.getClassId();
		if (playerClass.isSummoner())
		{
			return "summoner";
		}
		if (isOneOf(playerClass, ARCHERS))
		{
			return "archer";
		}
		if (isOneOf(playerClass, DAGGERS))
		{
			return "dagger";
		}
		if (isOneOf(playerClass, SINGERS))
		{
			return "fighter";
		}
		if (isOneOf(playerClass, TANKS))
		{
			return "tank";
		}
		if (isOneOf(playerClass, HEALERS))
		{
			return "healer";
		}
		return playerClass.isMage() ? "mage" : "fighter";
	}
	
	/** @return the buffs of a set button; PvP and Farm depend on whether the player is a mage */
	static List<Integer> getBuffs(Player player, String button)
	{
		if (!BUTTONS.contains(button))
		{
			return List.of();
		}
		final boolean hasVariants = button.equals("pvp") || button.equals("farm");
		return SETS.get(hasVariants ? button + (player.getClassId().isMage() ? "_mage" : "_fighter") : button);
	}
	
	static List<Integer> getServitorBuffs()
	{
		return SETS.get("servitor");
	}
	
	private static boolean isOneOf(ClassId playerClass, List<ClassId> classes)
	{
		return classes.stream().anyMatch(playerClass::equalsOrChildOf);
	}
}
