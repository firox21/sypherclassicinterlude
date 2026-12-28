package handlers.bypasshandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.ai.CreatureAI;
import org.syphercore.gameserver.ai.CtrlEvent;
import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.ai.NextAction;
import org.syphercore.gameserver.data.xml.OptionData;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.VariationInstance;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.ItemSkillHolder;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.options.Options;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.clientpackets.UseItem;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;
import org.syphercore.gameserver.util.Util;

/**
 * One click actions of the client's Set Library and Item Skill panels. All ids of items are object ids.
 * <ul>
 * <li>"panel set [armor] ..." puts on a saved armor set.</li>
 * <li>"panel skill [weapon] [skill id] [next weapon or 0]" equips the weapon, uses the skill, then equips the next weapon.</li>
 * </ul>
 */
public class PanelActions implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"panel"
	};
	
	private static final int MAX_SET_ITEMS = 5;
	private static final long ARMOR_SLOTS = ItemTemplate.SLOT_CHEST | ItemTemplate.SLOT_LEGS | ItemTemplate.SLOT_FULL_ARMOR | ItemTemplate.SLOT_ALLDRESS | ItemTemplate.SLOT_HEAD | ItemTemplate.SLOT_GLOVES | ItemTemplate.SLOT_FEET;
	private static final int CHECK_DELAY = 100;
	private static final int START_CHECKS = 3; // The cast may start a moment after the request.
	private static final int MAX_CHECKS = 600; // One minute, in case the target is far away.
	
	// Players whose item skill is still going on.
	private static final Set<Integer> BUSY_PLAYERS = ConcurrentHashMap.newKeySet();
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		final String[] params = command.trim().split("\\s+");
		if (params.length < 3)
		{
			return false;
		}
		
		final int[] ids = new int[params.length - 2];
		for (int i = 0; i < ids.length; i++)
		{
			ids[i] = parseId(params[i + 2]);
			if (ids[i] < 0)
			{
				return false;
			}
		}
		
		if (!player.getClient().getFloodProtectors().canUseItem() || !UseItem.canUseItems(player))
		{
			return false;
		}
		
		switch (params[1])
		{
			case "set":
			{
				return (ids.length <= MAX_SET_ITEMS) && equipSet(player, ids);
			}
			case "skill":
			{
				return (ids.length == 3) && useItemSkill(player, ids[0], ids[1], ids[2]);
			}
		}
		return false;
	}
	
	private int parseId(String value)
	{
		if ((value.length() > 10) || !Util.isDigit(value))
		{
			return -1;
		}
		final long id = Long.parseLong(value);
		return id > Integer.MAX_VALUE ? -1 : (int) id;
	}
	
	private boolean equipSet(Player player, int[] objectIds)
	{
		final List<Item> items = new ArrayList<>();
		boolean missing = false;
		for (int objectId : objectIds)
		{
			final Item item = player.getInventory().getItemByObjectId(objectId);
			if (item == null)
			{
				missing = true;
			}
			else if (!item.isArmor() || ((item.getTemplate().getBodyPart() & ARMOR_SLOTS) == 0))
			{
				return false;
			}
			else if (!item.isEquipped())
			{
				items.add(item);
			}
		}
		
		if (missing)
		{
			player.sendMessage("A part of this armor set is not in your inventory.");
		}
		if (items.isEmpty())
		{
			return true;
		}
		
		player.onActionRequest();
		runWhenFree(player, () ->
		{
			for (Item item : items)
			{
				equip(player, item);
			}
		});
		return true;
	}
	
	private boolean useItemSkill(Player player, int weaponId, int skillId, int nextWeaponId)
	{
		final Item weapon = player.getInventory().getItemByObjectId(weaponId);
		final Item nextWeapon = nextWeaponId > 0 ? player.getInventory().getItemByObjectId(nextWeaponId) : null;
		if ((weapon == null) || ((nextWeaponId > 0) && (nextWeapon == null)))
		{
			player.sendMessage("The weapon of this item skill is not in your inventory.");
			return false;
		}
		if (!weapon.isWeapon() || ((nextWeapon != null) && !nextWeapon.isWeapon()))
		{
			return false;
		}
		
		// Do not change weapons for a skill that cannot be used.
		final Skill skill = findSkill(player, weapon, skillId);
		if ((skill == null) || skill.isPassive())
		{
			player.sendMessage("This weapon does not have the selected skill.");
			return false;
		}
		if (player.isSkillDisabled(skill))
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_NOT_AVAILABLE_AT_THIS_TIME_BEING_PREPARED_FOR_REUSE);
			sm.addSkillName(skill);
			player.sendPacket(sm);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		if (BUSY_PLAYERS.contains(player.getObjectId()))
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		player.onActionRequest();
		runWhenFree(player, () -> startItemSkill(player, weapon, skillId, nextWeapon));
		return true;
	}
	
	private void startItemSkill(Player player, Item weapon, int skillId, Item nextWeapon)
	{
		if (!BUSY_PLAYERS.add(player.getObjectId()))
		{
			return;
		}
		
		boolean waiting = false;
		try
		{
			// A two-handed weapon takes the shield off. It is put back with the next weapon.
			final Item leftHand = player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_LHAND);
			final Item shield = (leftHand != null) && leftHand.isArmor() ? leftHand : null;
			if (!equip(player, weapon))
			{
				return;
			}
			
			final Skill skill = player.getKnownSkill(skillId);
			if ((skill != null) && !skill.isBlockActionUseSkill() && !player.isInAirShip())
			{
				player.useMagic(skill, null, player.isCombatModeActive(), false);
			}
			else
			{
				player.sendPacket(ActionFailed.STATIC_PACKET);
			}
			
			if (nextWeapon != null)
			{
				waiting = true;
				ThreadPool.schedule(() -> waitForSkill(player, skillId, nextWeapon, shield, false, 0), CHECK_DELAY);
			}
		}
		finally
		{
			if (!waiting)
			{
				BUSY_PLAYERS.remove(player.getObjectId());
			}
		}
	}
	
	/**
	 * Equips the next weapon after the skill. Earlier would abort the cast, because the weapon takes its skill along.
	 */
	private void waitForSkill(Player player, int skillId, Item nextWeapon, Item shield, boolean started, int checks)
	{
		boolean waiting = false;
		try
		{
			if (!player.isOnline())
			{
				return;
			}
			
			final boolean casting = player.isCastingNow(caster -> caster.getSkill().getId() == skillId);
			final boolean starting = !started && ((checks < START_CHECKS) || ((checks < MAX_CHECKS) && (player.getAI().getIntention() == CtrlIntention.AI_INTENTION_CAST) && (player.isMoving() || player.isAttackingNow())));
			if (casting || starting)
			{
				ThreadPool.schedule(() -> waitForSkill(player, skillId, nextWeapon, shield, casting || started, checks + 1), CHECK_DELAY);
				waiting = true;
				return;
			}
			
			if (UseItem.canUseItems(player) && equip(player, nextWeapon) && (shield != null) && (player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_LHAND) == null) && (nextWeapon.getTemplate().getBodyPart() == ItemTemplate.SLOT_R_HAND))
			{
				equip(player, shield);
			}
		}
		finally
		{
			if (!waiting)
			{
				BUSY_PLAYERS.remove(player.getObjectId());
			}
		}
	}
	
	/**
	 * @param player the player
	 * @param item the weapon or armor
	 * @return {@code true} if the item is equipped now
	 */
	private boolean equip(Player player, Item item)
	{
		// The item may have been moved since the request.
		if (player.getInventory().getItemByObjectId(item.getObjectId()) != item)
		{
			return false;
		}
		if (!item.isEquipped() && UseItem.canUse(player, item) && UseItem.canEquip(player, item))
		{
			player.useEquippableItem(item, true);
		}
		return item.isEquipped();
	}
	
	/**
	 * Same waiting as equipping an item by hand during a cast or an attack.
	 */
	private void runWhenFree(Player player, Runnable action)
	{
		if (player.isCastingNow())
		{
			final CreatureAI ai = player.getAI();
			ai.setNextAction(new NextAction(CtrlEvent.EVT_FINISH_CASTING, CtrlIntention.AI_INTENTION_CAST, () ->
			{
				ai.setNextAction(null);
				ThreadPool.execute(action);
			}));
			return;
		}
		
		final long remaining = player.getAttackEndTime() - System.nanoTime();
		if (remaining > 0)
		{
			ThreadPool.schedule(action, TimeUnit.NANOSECONDS.toMillis(remaining) + 1);
		}
		else
		{
			action.run();
		}
	}
	
	/**
	 * @return the skill as the player will have it with the weapon equipped, or {@code null}
	 */
	private Skill findSkill(Player player, Item weapon, int skillId)
	{
		final VariationInstance augment = weapon.getAugmentation();
		if (augment != null)
		{
			for (int optionId : new int[]
			{
				augment.getOption1Id(),
				augment.getOption2Id()
			})
			{
				final Options options = OptionData.getInstance().getOptions(optionId);
				if ((options != null) && options.hasActiveSkills())
				{
					for (Skill skill : options.getActiveSkills())
					{
						if (skill.getId() == skillId)
						{
							return skill;
						}
					}
				}
			}
		}
		final List<ItemSkillHolder> itemSkills = weapon.getTemplate().getAllSkills();
		if (itemSkills != null)
		{
			for (ItemSkillHolder holder : itemSkills)
			{
				if (holder.getSkillId() == skillId)
				{
					return holder.getSkill();
				}
			}
		}
		return player.getKnownSkill(skillId);
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}
