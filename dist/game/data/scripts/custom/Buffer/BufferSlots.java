package custom.Buffer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.syphercore.gameserver.model.actor.Player;

/**
 * The own sets of a player: buffs and name.
 */
final class BufferSlots
{
	static final int COUNT = 6;
	
	private static final String BUFFS_VARIABLE = "CUSTOM_BUFFER_SLOT_";
	private static final String NAME_VARIABLE = "CUSTOM_BUFFER_NAME_";
	private static final int NAME_LENGTH = 12;
	
	private BufferSlots()
	{
	}
	
	static boolean isSlot(int slot)
	{
		return (slot >= 1) && (slot <= COUNT);
	}
	
	static List<Integer> read(Player player, int slot)
	{
		return parseBuffs(player.getVariables().getString(BUFFS_VARIABLE + slot, ""));
	}
	
	static void write(Player player, int slot, List<Integer> skillIds)
	{
		player.getVariables().set(BUFFS_VARIABLE + slot, joinBuffs(skillIds));
	}
	
	static String getName(Player player, int slot)
	{
		return player.getVariables().getString(NAME_VARIABLE + slot, "Set " + slot);
	}
	
	/** Takes the buffs and the own name of a set away. */
	static void clear(Player player, int slot)
	{
		player.getVariables().remove(BUFFS_VARIABLE + slot);
		player.getVariables().remove(NAME_VARIABLE + slot);
	}
	
	/** Chat command .buffname SLOT NAME. Names go into the page, so only letters, digits and spaces are kept. */
	static void rename(Player player, String params)
	{
		final String[] args = params.split("\\s+", 2);
		final int slot = Buffer.parseNumber(args[0]);
		final String cleaned = args.length < 2 ? "" : args[1].replaceAll("[^\\p{L}\\p{N} ]", "").trim();
		final String name = cleaned.substring(0, Math.min(cleaned.length(), NAME_LENGTH)).trim();
		if (!isSlot(slot) || name.isEmpty())
		{
			player.sendMessage("Write the set number and its name, for example: .buffname 1 Siege");
			return;
		}
		player.getVariables().set(NAME_VARIABLE + slot, name);
	}
	
	private static String joinBuffs(List<Integer> skillIds)
	{
		return skillIds.stream().map(String::valueOf).collect(Collectors.joining(","));
	}
	
	private static List<Integer> parseBuffs(String text)
	{
		final List<Integer> result = new ArrayList<>();
		for (String id : text.split(","))
		{
			final int skillId = Buffer.parseNumber(id);
			if (BufferSets.isAllowed(skillId))
			{
				result.add(skillId);
			}
		}
		return result;
	}
}
