package org.syphercore.gameserver.model.holders;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.variables.PlayerVariables;

/**
 * Auto potion settings of a player, saved with the character.
 */
public class AutoPotionSettingsHolder
{
	public enum PotionType
	{
		CP,
		HP,
		MP;
		
		public boolean isEnabled()
		{
			switch (this)
			{
				case CP:
				{
					return Config.AUTO_CP_ENABLED;
				}
				case HP:
				{
					return Config.AUTO_HP_ENABLED;
				}
				default:
				{
					return Config.AUTO_MP_ENABLED;
				}
			}
		}
		
		public int getDefaultPercent()
		{
			switch (this)
			{
				case CP:
				{
					return Config.AUTO_CP_PERCENTAGE;
				}
				case HP:
				{
					return Config.AUTO_HP_PERCENTAGE;
				}
				default:
				{
					return Config.AUTO_MP_PERCENTAGE;
				}
			}
		}
		
		/**
		 * @return the potion item ids, in order of use priority
		 */
		public Set<Integer> getItemIds()
		{
			switch (this)
			{
				case CP:
				{
					return Config.AUTO_CP_ITEM_IDS;
				}
				case HP:
				{
					return Config.AUTO_HP_ITEM_IDS;
				}
				default:
				{
					return Config.AUTO_MP_ITEM_IDS;
				}
			}
		}
		
		public double getCurrentPercent(Player player)
		{
			switch (this)
			{
				case CP:
				{
					return player.getMaxCp() > 0 ? (player.getCurrentCp() * 100) / player.getMaxCp() : 100;
				}
				case HP:
				{
					return (player.getCurrentHp() * 100) / player.getMaxHp();
				}
				default:
				{
					return player.getMaxMp() > 0 ? (player.getCurrentMp() * 100) / player.getMaxMp() : 100;
				}
			}
		}
	}
	
	private volatile boolean _active = false;
	private final Map<PotionType, Integer> _percents = new EnumMap<>(PotionType.class);
	// Potions the player switched off. Every other potion of the config lists is used.
	private final Set<Integer> _excludedItems = ConcurrentHashMap.newKeySet();
	
	public AutoPotionSettingsHolder()
	{
		for (PotionType type : PotionType.values())
		{
			_percents.put(type, type.getDefaultPercent());
		}
	}
	
	public boolean isActive()
	{
		return _active;
	}
	
	public void setActive(boolean active)
	{
		_active = active;
	}
	
	/**
	 * @param type the potion type
	 * @return the percent under which potions are used, 0 when they are never used
	 */
	public synchronized int getPercent(PotionType type)
	{
		return _percents.get(type);
	}
	
	public synchronized void setPercent(PotionType type, int percent)
	{
		_percents.put(type, Math.max(0, Math.min(100, percent)));
	}
	
	public boolean isItemUsed(int itemId)
	{
		return !_excludedItems.contains(itemId);
	}
	
	public void toggleItem(int itemId)
	{
		if (!_excludedItems.remove(itemId))
		{
			_excludedItems.add(itemId);
		}
	}
	
	public void load(PlayerVariables variables)
	{
		final List<Integer> settings = variables.getIntegerList(PlayerVariables.AUTO_POTION_SETTINGS);
		if (settings.size() == (PotionType.values().length + 1))
		{
			_active = settings.get(0) == 1;
			for (PotionType type : PotionType.values())
			{
				setPercent(type, settings.get(type.ordinal() + 1));
			}
		}
		_excludedItems.clear();
		_excludedItems.addAll(variables.getIntegerList(PlayerVariables.AUTO_POTION_EXCLUDED_ITEMS));
	}
	
	public void save(PlayerVariables variables)
	{
		final List<Integer> settings = new ArrayList<>();
		settings.add(_active ? 1 : 0);
		for (PotionType type : PotionType.values())
		{
			settings.add(getPercent(type));
		}
		variables.setIntegerList(PlayerVariables.AUTO_POTION_SETTINGS, settings);
		variables.setIntegerList(PlayerVariables.AUTO_POTION_EXCLUDED_ITEMS, new ArrayList<>(_excludedItems));
	}
}
