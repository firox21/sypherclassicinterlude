package handlers.bypasshandlers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.OptionData;
import org.syphercore.gameserver.data.xml.VariationData;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.options.Options;
import org.syphercore.gameserver.model.options.VariationFee;
import org.syphercore.gameserver.network.clientpackets.AbstractRefinePacket;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.network.serverpackets.ExVariationResult;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;
import org.syphercore.gameserver.util.Util;

/**
 * Augment button of the client's Augment window: "autoaugment &lt;weapon object id&gt; &lt;life stone item id&gt; &lt;mask&gt;" or "autoaugment stop".<br>
 * Mask: 1 active, 2 passive, 4 chance skill. With 0 the item is augmented once. Otherwise it is augmented again and again until one of the chosen skill types comes up.<br>
 * An augmented item has its augmentation removed first, for the normal removal fee.
 */
public class AutoAugment implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"autoaugment"
	};
	
	private static final int ACTIVE = 1;
	private static final int PASSIVE = 2;
	private static final int CHANCE = 4;
	
	/** Time between two attempts: the window plays its animation at double speed meanwhile. */
	private static final long DELAY = 1100;
	
	/** The running attempt of each player. A new command replaces it. */
	private final Map<Integer, Run> _runs = new ConcurrentHashMap<>();
	
	private final class Run implements Runnable
	{
		private final Player _player;
		private final int _itemObjId;
		private final int _mineralId;
		private final int _mask;
		private ScheduledFuture<?> _next;
		private boolean _stopped;
		
		private Run(Player player, int itemObjId, int mineralId, int mask)
		{
			_player = player;
			_itemObjId = itemObjId;
			_mineralId = mineralId;
			_mask = mask;
		}
		
		private synchronized void stop()
		{
			_stopped = true;
			if (_next != null)
			{
				_next.cancel(false);
			}
		}
		
		@Override
		public synchronized void run()
		{
			if (_stopped || !_player.isOnline() || !attempt(_player, _itemObjId, _mineralId, _mask) || (_mask == 0) || isWanted(_player.getInventory().getItemByObjectId(_itemObjId).getAugmentation(), _mask))
			{
				_stopped = true;
				_runs.remove(_player.getObjectId(), this);
				return;
			}
			_next = ThreadPool.schedule(this, DELAY);
		}
	}
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		final String[] params = command.trim().split("\\s+");
		if ((params.length == 2) && params[1].equals("stop"))
		{
			final Run run = _runs.remove(player.getObjectId());
			if (run != null)
			{
				run.stop();
			}
			return true;
		}
		
		if (params.length != 4)
		{
			return false;
		}
		
		for (int i = 1; i < params.length; i++)
		{
			if ((params[i].length() > 10) || !Util.isDigit(params[i]))
			{
				return false;
			}
		}
		
		final Run run = new Run(player, Integer.parseInt(params[1]), Integer.parseInt(params[2]), Integer.parseInt(params[3]) & (ACTIVE | PASSIVE | CHANCE));
		final Run old = _runs.put(player.getObjectId(), run);
		if (old != null)
		{
			old.stop();
		}
		run.run();
		return true;
	}
	
	/**
	 * Removes the current augmentation, if any, and augments the item once. Nothing is removed unless everything for both steps is there.
	 * @return {@code true} if the item was augmented
	 */
	private static boolean attempt(Player player, int itemObjId, int mineralId, int mask)
	{
		final Item item = player.getInventory().getItemByObjectId(itemObjId);
		if (item == null)
		{
			return fail(player);
		}
		
		final VariationFee fee = VariationData.getInstance().getFee(item.getId(), mineralId);
		if ((fee == null) || !AbstractRefinePacket.isValidToAugmentAgain(player, item))
		{
			return fail(player);
		}
		
		final Item mineral = player.getInventory().getItemByItemId(mineralId);
		final Item gemstone = player.getInventory().getItemByItemId(fee.getItemId());
		final long price = item.isAugmented() ? Math.max(0, VariationData.getInstance().getCancelFee(item.getId(), item.getAugmentation().getMineralId())) : 0;
		if ((mineral == null) || (gemstone == null) || (gemstone.getCount() < fee.getItemCount()) || (player.getAdena() < price))
		{
			player.sendPacket(new ExShowScreenMessage("Out of consumables", ExShowScreenMessage.TOP_CENTER, 5000));
			player.sendMessage("Out of consumables");
			return fail(player);
		}
		
		if (item.isAugmented())
		{
			final InventoryUpdate iu = new InventoryUpdate();
			if (item.isEquipped())
			{
				for (Item changed : player.getInventory().unEquipItemInSlotAndRecord(item.getLocationSlot()))
				{
					iu.addModifiedItem(changed);
				}
			}
			if ((price > 0) && !player.reduceAdena("AutoAugment", price, item, true))
			{
				return fail(player);
			}
			item.removeAugmentation();
			iu.addModifiedItem(item);
			player.sendInventoryUpdate(iu);
		}
		
		return AbstractRefinePacket.doAugment(player, itemObjId, mineral.getObjectId(), gemstone.getObjectId(), fee.getItemCount(), true, augment -> (mask != 0) && !isWanted(augment, mask));
	}
	
	/** The window waits for an answer after each request. A failed result closes it. */
	private static boolean fail(Player player)
	{
		player.sendPacket(new ExVariationResult(0, 0, false));
		return false;
	}
	
	private static boolean isWanted(VariationInstance augment, int mask)
	{
		for (int id : new int[]
		{
			augment.getOption1Id(),
			augment.getOption2Id()
		})
		{
			final Options option = OptionData.getInstance().getOptions(id);
			if ((((mask & ACTIVE) != 0) && option.hasActiveSkills()) || (((mask & PASSIVE) != 0) && option.hasPassiveSkills() && !isHitSkill(option)) || (((mask & CHANCE) != 0) && (option.hasActivationSkills() || isHitSkill(option))))
			{
				return true;
			}
		}
		return false;
	}
	
	/** Skills 3207 - 3237 are passive for the server but go off by chance when their owner is hit: players know them as chance skills. */
	private static boolean isHitSkill(Options option)
	{
		return option.hasPassiveSkills() && option.getPassiveSkills().stream().anyMatch(skill -> (skill.getId() >= 3207) && (skill.getId() <= 3237));
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
