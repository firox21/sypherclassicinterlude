package custom.Buffer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.instancemanager.GlobalVariablesManager;
import org.syphercore.gameserver.model.actor.Player;

/**
 * The own sets of a player: buffs, name, icon and the code that gives a copy to a friend.<br>
 * Every set keeps one code for ever, so a player never takes more than {@link #COUNT} rows of global_variables.
 */
final class BufferSlots
{
	static final int COUNT = 6;
	
	private static final String BUFFS_VARIABLE = "CUSTOM_BUFFER_SLOT_";
	private static final String NAME_VARIABLE = "CUSTOM_BUFFER_NAME_";
	private static final String ICON_VARIABLE = "CUSTOM_BUFFER_ICON_";
	private static final String CODE_VARIABLE = "CUSTOM_BUFFER_CODE_";
	/** Global variable with a shared set: icon|skill ids|name. */
	private static final String SHARED_VARIABLE = "CUSTOM_BUFFER_SHARED_";
	private static final int NAME_LENGTH = 12;
	private static final int CODE_LENGTH = 6;
	// Without letters and digits that look alike.
	private static final String CODE_LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
	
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
	
	static String getIcon(Player player, int slot)
	{
		final String icon = player.getVariables().getString(ICON_VARIABLE + slot, "");
		return BufferSets.ICONS.contains(icon) ? icon : BufferSets.ICONS.get(0);
	}
	
	static void changeIcon(Player player, int slot)
	{
		if (isSlot(slot))
		{
			final int next = (BufferSets.ICONS.indexOf(getIcon(player, slot)) + 1) % BufferSets.ICONS.size();
			player.getVariables().set(ICON_VARIABLE + slot, BufferSets.ICONS.get(next));
		}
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
	
	/** Publishes the set as it is now and tells its code. */
	static void share(Player player, int slot)
	{
		final List<Integer> buffs = read(player, slot);
		if (!isSlot(slot) || buffs.isEmpty())
		{
			player.sendMessage("Save this set first, then you can share it.");
			return;
		}
		
		final GlobalVariablesManager shared = GlobalVariablesManager.getInstance();
		String code = player.getVariables().getString(CODE_VARIABLE + slot, "");
		if (code.isEmpty())
		{
			code = createCode();
			player.getVariables().set(CODE_VARIABLE + slot, code);
		}
		
		final String value = getIcon(player, slot) + "|" + joinBuffs(buffs) + "|" + getName(player, slot);
		if (!value.equals(shared.getString(SHARED_VARIABLE + code, "")))
		{
			shared.set(SHARED_VARIABLE + code, value);
			ThreadPool.execute(shared::storeMe);
		}
		player.sendMessage("Code of " + getName(player, slot) + ": " + code);
		player.sendMessage("Your friend writes in the chat: .buffcode " + code);
	}
	
	/** Chat command .buffcode CODE [SLOT]: copies a shared set into that slot, or into the first empty one. */
	static void load(Player player, String params)
	{
		final String[] args = params.split("\\s+");
		final String code = args[0].toUpperCase();
		if (code.isEmpty())
		{
			player.sendMessage("Write the code of your friend, for example: .buffcode K7M4PQ");
			return;
		}
		
		final String[] parts = GlobalVariablesManager.getInstance().getString(SHARED_VARIABLE + code, "").split("\\|", 3);
		final List<Integer> buffs = parts.length < 3 ? List.of() : parseBuffs(parts[1]);
		if (buffs.isEmpty())
		{
			player.sendMessage("There is no set with the code " + code.replaceAll("[^A-Z0-9]", "") + ".");
			return;
		}
		
		final int slot = args.length > 1 ? Buffer.parseNumber(args[1]) : findEmpty(player);
		if (!isSlot(slot))
		{
			player.sendMessage("Choose which set to replace, 1 to " + COUNT + ", for example: .buffcode " + code + " 3");
			return;
		}
		
		write(player, slot, buffs);
		player.getVariables().set(ICON_VARIABLE + slot, parts[0]);
		player.getVariables().set(NAME_VARIABLE + slot, parts[2]);
		player.sendMessage(parts[2] + " is now your set " + slot + ": " + buffs.size() + " buffs.");
	}
	
	/** @return the first empty slot, 0 when all are taken */
	private static int findEmpty(Player player)
	{
		for (int slot = 1; slot <= COUNT; slot++)
		{
			if (read(player, slot).isEmpty())
			{
				return slot;
			}
		}
		return 0;
	}
	
	private static String createCode()
	{
		String code;
		do
		{
			final StringBuilder letters = new StringBuilder();
			for (int i = 0; i < CODE_LENGTH; i++)
			{
				letters.append(CODE_LETTERS.charAt(Rnd.get(CODE_LETTERS.length())));
			}
			code = letters.toString();
		}
		while (!GlobalVariablesManager.getInstance().getString(SHARED_VARIABLE + code, "").isEmpty());
		return code;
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
