package handlers.bypasshandlers;

import org.syphercore.Config;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder.PotionType;
import org.syphercore.gameserver.taskmanager.AutoPotionTaskManager;
import org.syphercore.gameserver.util.Util;

/**
 * Settings sent by the client's auto potions window (AutoPotionWnd), such as "autopotion cp 90 hp 0 mp 83". 0 means off.
 */
public class AutoPotionSync implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"autopotion"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if (!Config.AUTO_POTIONS_ENABLED || (player.getLevel() < Config.AUTO_POTION_MIN_LEVEL))
		{
			return false;
		}
		
		final PotionType[] types = PotionType.values();
		final String[] params = command.trim().split("\\s+");
		if (params.length != ((types.length * 2) + 1))
		{
			return false;
		}
		
		final int[] percents = new int[types.length];
		boolean active = false;
		for (PotionType type : types)
		{
			final int index = (type.ordinal() * 2) + 1;
			final String value = params[index + 1];
			if (!type.name().equalsIgnoreCase(params[index]) || (value.length() > 3) || !Util.isDigit(value))
			{
				return false;
			}
			percents[type.ordinal()] = Integer.parseInt(value);
			active |= percents[type.ordinal()] > 0;
		}
		
		// The window repeats its settings now and then, so save only what changed.
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		boolean changed = settings.isActive() != active;
		if (active)
		{
			for (PotionType type : types)
			{
				if (settings.getPercent(type) != percents[type.ordinal()])
				{
					settings.setPercent(type, percents[type.ordinal()]);
					changed = true;
				}
			}
		}
		if (changed)
		{
			settings.setActive(active);
			settings.save(player.getVariables());
		}
		
		if (active)
		{
			AutoPotionTaskManager.getInstance().add(player);
		}
		else
		{
			AutoPotionTaskManager.getInstance().remove(player);
		}
		return true;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
