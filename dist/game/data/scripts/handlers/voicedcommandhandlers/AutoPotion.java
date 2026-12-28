package handlers.voicedcommandhandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.syphercore.Config;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.enums.MacroType;
import org.syphercore.gameserver.enums.ShortcutType;
import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.model.Macro;
import org.syphercore.gameserver.model.MacroCmd;
import org.syphercore.gameserver.model.Shortcut;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder.PotionType;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.network.serverpackets.ShortCutRegister;
import org.syphercore.gameserver.taskmanager.AutoPotionTaskManager;
import org.syphercore.gameserver.util.Util;

/**
 * Auto potions settings window (.potions) and its on / off commands.
 */
public class AutoPotion implements IVoicedCommandHandler
{
	private static final String[] VOICED_COMMANDS =
	{
		"potions",
		"apon",
		"apoff",
		"potionon",
		"potionoff"
	};
	
	private static final String WINDOW_COMMAND = ".potions";
	private static final int SLIDER_STEPS = 10;
	private static final int SLOTS_PER_ROW = 5;
	private static final int MIN_SLOTS = 10;
	private static final int MAX_MACROS = 48;
	private static final int SHORTCUT_SLOTS = 12;
	private static final int SHORTCUT_PAGES = 3; // Bars that can be visible together.
	
	private static final Consumer<OnPlayerLogin> ON_PLAYER_LOGIN = event ->
	{
		final Player player = event.getPlayer();
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		settings.load(player.getVariables());
		if (settings.isActive() && (player.getLevel() >= Config.AUTO_POTION_MIN_LEVEL))
		{
			AutoPotionTaskManager.getInstance().add(player);
		}
	};
	
	public AutoPotion()
	{
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_LOGIN, ON_PLAYER_LOGIN, this));
	}
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String params)
	{
		if (!Config.AUTO_POTIONS_ENABLED || (player == null))
		{
			return false;
		}
		if (player.getLevel() < Config.AUTO_POTION_MIN_LEVEL)
		{
			player.sendMessage("You need to be at least level " + Config.AUTO_POTION_MIN_LEVEL + " to use auto potions.");
			return false;
		}
		
		switch (command)
		{
			case "apon":
			case "potionon":
			{
				setActive(player, true);
				break;
			}
			case "apoff":
			case "potionoff":
			{
				setActive(player, false);
				break;
			}
			case "potions":
			{
				if ((params != null) && !params.trim().isEmpty())
				{
					handleAction(player, params.trim().split("\\s+"));
				}
				showWindow(player);
				break;
			}
		}
		return true;
	}
	
	private void handleAction(Player player, String[] params)
	{
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		switch (params[0])
		{
			case "toggle":
			{
				setActive(player, !settings.isActive());
				break;
			}
			case "set":
			{
				// Pairs such as "cp 46 hp 80 mp 27". An empty box sends no number and keeps its value.
				for (int i = 1; i < (params.length - 1); i++)
				{
					for (PotionType type : PotionType.values())
					{
						if (type.name().equalsIgnoreCase(params[i]) && (params[i + 1].length() < 4) && Util.isDigit(params[i + 1]))
						{
							settings.setPercent(type, Integer.parseInt(params[i + 1]));
						}
					}
				}
				settings.save(player.getVariables());
				break;
			}
			case "item":
			{
				if ((params.length > 1) && (params[1].length() < 10) && Util.isDigit(params[1]))
				{
					final int itemId = Integer.parseInt(params[1]);
					for (PotionType type : PotionType.values())
					{
						if (type.getItemIds().contains(itemId))
						{
							settings.toggleItem(itemId);
							settings.save(player.getVariables());
							break;
						}
					}
				}
				break;
			}
			case "bar":
			{
				addToShortcutBar(player);
				break;
			}
		}
	}
	
	private void setActive(Player player, boolean active)
	{
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		settings.setActive(active);
		settings.save(player.getVariables());
		if (active)
		{
			AutoPotionTaskManager.getInstance().add(player);
			player.sendMessage("Auto potions are enabled.");
		}
		else
		{
			AutoPotionTaskManager.getInstance().remove(player);
			player.sendMessage("Auto potions are disabled.");
		}
	}
	
	/**
	 * Puts a macro that opens the window in the first free shortcut slot.
	 * @param player the player
	 */
	private void addToShortcutBar(Player player)
	{
		Macro macro = findMacro(player);
		if (macro != null)
		{
			for (Shortcut shortcut : player.getAllShortCuts())
			{
				if ((shortcut.getType() == ShortcutType.MACRO) && (shortcut.getId() == macro.getId()))
				{
					player.sendMessage("The potions button is already on your shortcut bar.");
					return;
				}
			}
		}
		
		for (int page = 0; page < SHORTCUT_PAGES; page++)
		{
			for (int slot = 0; slot < SHORTCUT_SLOTS; slot++)
			{
				if (player.getShortCut(slot, page) != null)
				{
					continue;
				}
				
				if (macro == null)
				{
					if (player.getMacros().getAllMacroses().size() >= MAX_MACROS)
					{
						player.sendPacket(SystemMessageId.YOU_MAY_CREATE_UP_TO_48_MACROS);
						return;
					}
					macro = new Macro(0, 0, "Potions", "Auto potions settings", "POT", Collections.singletonList(new MacroCmd(1, MacroType.TEXT, 0, 0, WINDOW_COMMAND)));
					player.registerMacro(macro);
				}
				
				final Shortcut shortcut = new Shortcut(slot, page, ShortcutType.MACRO, macro.getId(), 0, 0, 1);
				player.registerShortCut(shortcut);
				player.sendPacket(new ShortCutRegister(shortcut, player));
				player.sendMessage("The potions button was added to shortcut bar " + (page + 1) + ", slot " + (slot + 1) + ".");
				return;
			}
		}
		player.sendMessage("There is no free slot on your first " + SHORTCUT_PAGES + " shortcut bars.");
	}
	
	private Macro findMacro(Player player)
	{
		for (Macro macro : new ArrayList<>(player.getMacros().getAllMacroses().values()))
		{
			for (MacroCmd cmd : macro.getCommands())
			{
				if (WINDOW_COMMAND.equals(cmd.getCmd()))
				{
					return macro;
				}
			}
		}
		return null;
	}
	
	private void showWindow(Player player)
	{
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		
		final StringBuilder sliders = new StringBuilder();
		for (PotionType type : PotionType.values())
		{
			if (type.isEnabled())
			{
				appendSlider(sliders, type, settings.getPercent(type));
			}
		}
		
		// Potions the player carries, in order of use priority.
		final List<Item> potions = new ArrayList<>();
		for (PotionType type : PotionType.values())
		{
			if (!type.isEnabled())
			{
				continue;
			}
			for (int itemId : type.getItemIds())
			{
				final Item item = player.getInventory().getItemByItemId(itemId);
				if ((item != null) && !potions.contains(item))
				{
					potions.add(item);
				}
			}
		}
		
		int used = 0;
		final StringBuilder slots = new StringBuilder();
		final int slotCount = Math.max(MIN_SLOTS, ((potions.size() + SLOTS_PER_ROW) - 1) / SLOTS_PER_ROW * SLOTS_PER_ROW);
		for (int i = 0; i < slotCount; i++)
		{
			if ((i % SLOTS_PER_ROW) == 0)
			{
				slots.append("<tr>");
			}
			if (i < potions.size())
			{
				final Item item = potions.get(i);
				final boolean isUsed = settings.isItemUsed(item.getId());
				if (isUsed)
				{
					used++;
				}
				final String icon = item.getTemplate().getIcon();
				slots.append("<td width=44 height=50 align=center><button value=\" \" action=\"bypass voice .potions item ").append(item.getId()).append("\" width=32 height=32 back=\"").append(icon).append("\" fore=\"").append(icon).append("\"><font color=\"").append(isUsed ? "00FF00\">On" : "FF5555\">Off").append("</font></td>");
			}
			else
			{
				slots.append("<td width=44 height=50 align=center><img src=\"L2UI_CT1.Windows_DF_TooltipBG\" width=32 height=32></td>");
			}
			if ((i % SLOTS_PER_ROW) == (SLOTS_PER_ROW - 1))
			{
				slots.append("</tr>");
			}
		}
		
		String content = HtmCache.getInstance().getHtm(player, "data/html/mods/AutoPotion/Main.htm");
		content = content.replace("%checkbox%", settings.isActive() ? "L2UI.CheckBox_checked" : "L2UI.CheckBox");
		content = content.replace("%status%", settings.isActive() ? "<font color=\"00FF00\">On</font>" : "<font color=\"FF5555\">Off</font>");
		content = content.replace("%sliders%", sliders.toString());
		content = content.replace("%used%", String.valueOf(used));
		content = content.replace("%total%", String.valueOf(potions.size()));
		content = content.replace("%slots%", slots.toString());
		
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setHtml(content);
		player.sendPacket(html);
	}
	
	/**
	 * The game html has no slider, so it is a gauge made of buttons: pressing one moves the value there.
	 * @param sb the builder to append to
	 * @param type the potion type
	 * @param percent the current percent
	 */
	private void appendSlider(StringBuilder sb, PotionType type, int percent)
	{
		final String name = type.name();
		final String var = name.toLowerCase();
		sb.append("<tr><td width=25>").append(name).append("</td>");
		for (int step = 1; step <= SLIDER_STEPS; step++)
		{
			final int value = (step * 100) / SLIDER_STEPS;
			final String texture = "L2UI_CT1.Gauges.Gauge_DF_Large_" + name + (value <= (Math.round(percent / 10f) * 10) ? "_Center" : "_bg_Center");
			sb.append("<td width=15><button value=\" \" action=\"bypass voice .potions set ").append(var).append(' ').append(value).append("\" width=15 height=13 back=\"").append(texture).append("\" fore=\"").append(texture).append("\"></td>");
		}
		sb.append("<td width=38 align=right>").append(percent).append("%</td><td width=34><edit var=\"").append(var).append("\" width=30 height=13></td></tr>");
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}
