package org.syphercore.gameserver.taskmanager;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.handler.ItemHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.item.OnItemUse;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder;
import org.syphercore.gameserver.model.holders.AutoPotionSettingsHolder.PotionType;
import org.syphercore.gameserver.model.holders.ItemSkillHolder;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.serverpackets.ExUseSharedGroupItem;

public class AutoPotionTaskManager implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(AutoPotionTaskManager.class.getName());
	
	private static final Set<Player> PLAYERS = ConcurrentHashMap.newKeySet();
	private static final AtomicBoolean WORKING = new AtomicBoolean();
	
	protected AutoPotionTaskManager()
	{
		ThreadPool.schedulePriorityTaskAtFixedRate(this, 0, 1000);
	}
	
	@Override
	public void run()
	{
		if (!WORKING.compareAndSet(false, true))
		{
			return;
		}
		
		try
		{
			for (Player player : PLAYERS)
			{
				try
				{
					if ((player.isOnlineInt() == 0) || (player.isInOfflineMode() && !player.isOfflinePlay()))
					{
						remove(player);
					}
					else if (canUsePotions(player))
					{
						for (PotionType type : PotionType.values())
						{
							usePotion(player, type);
						}
					}
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, "Auto potion problem for " + player, e);
				}
			}
		}
		finally
		{
			WORKING.set(false);
		}
	}
	
	/**
	 * Same restrictions as using an item by hand.
	 * @param player the player
	 * @return {@code true} if the player can use potions now
	 */
	private boolean canUsePotions(Player player)
	{
		if (player.isAlikeDead() || player.isTeleporting() || player.hasBlockActions() || player.isControlBlocked())
		{
			return false;
		}
		if (player.isInStoreMode() || (player.getActiveTradeList() != null) || player.isFishing() || player.isInsideZone(ZoneId.JAIL))
		{
			return false;
		}
		if (player.isOnEvent() || player.isRegisteredOnEvent())
		{
			return false;
		}
		return Config.AUTO_POTIONS_IN_OLYMPIAD || !player.isInOlympiadMode();
	}
	
	private void usePotion(Player player, PotionType type)
	{
		final AutoPotionSettingsHolder settings = player.getAutoPotionSettings();
		if (!type.isEnabled() || (type.getCurrentPercent(player) >= settings.getPercent(type)))
		{
			return;
		}
		
		for (int itemId : type.getItemIds())
		{
			if (!settings.isItemUsed(itemId))
			{
				continue;
			}
			
			final Item item = player.getInventory().getItemByItemId(itemId);
			if ((item == null) || !isReady(player, item))
			{
				continue;
			}
			
			final IItemHandler handler = ItemHandler.getInstance().getHandler(item.getEtcItem());
			if ((handler != null) && handler.useItem(player, item, false))
			{
				final int reuseDelay = item.getReuseDelay();
				if (reuseDelay > 0)
				{
					player.addTimeStampItem(item, reuseDelay);
					final int group = item.getSharedReuseGroup();
					if (group > 0)
					{
						player.sendPacket(new ExUseSharedGroupItem(itemId, group, reuseDelay, reuseDelay));
					}
				}
				
				// Notify events.
				if (EventDispatcher.getInstance().hasListener(EventType.ON_ITEM_USE, item.getTemplate()))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnItemUse(player, item), item.getTemplate());
				}
				return;
			}
		}
	}
	
	/**
	 * Checked here because the item handler sends a system message for each refused use.
	 * @param player the player
	 * @param item the potion
	 * @return {@code true} if the potion can be used now and would not be wasted
	 */
	private boolean isReady(Player player, Item item)
	{
		// Olympiad restricted items send a message from checkCondition.
		if (item.isOlyRestrictedItem() && player.isInOlympiadMode())
		{
			return false;
		}
		if ((item.getEtcItem() == null) || !player.getInventory().canManipulateWithItemId(item.getId()) || !item.getTemplate().checkCondition(player, player, false))
		{
			return false;
		}
		if ((player.getItemRemainingReuseTime(item.getObjectId()) > 0) || (player.getReuseDelayOnGroup(item.getSharedReuseGroup()) > 0))
		{
			return false;
		}
		
		final List<ItemSkillHolder> skills = item.getTemplate().getAllSkills();
		if (skills == null)
		{
			return false;
		}
		for (ItemSkillHolder holder : skills)
		{
			final Skill skill = holder.getSkill();
			if ((skill == null) || player.isSkillDisabled(skill) || (player.getSkillRemainingReuseTime(skill.getReuseHashCode()) > 0))
			{
				return false;
			}
			// An equal or stronger regeneration potion is still working.
			if (skill.isContinuous() && player.getEffectList().hasAbnormalType(skill.getAbnormalType(), info -> info.getSkill().getAbnormalLevel() >= skill.getAbnormalLevel()))
			{
				return false;
			}
		}
		return true;
	}
	
	public void add(Player player)
	{
		PLAYERS.add(player);
	}
	
	public void remove(Player player)
	{
		PLAYERS.remove(player);
	}
	
	public static AutoPotionTaskManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final AutoPotionTaskManager INSTANCE = new AutoPotionTaskManager();
	}
}
