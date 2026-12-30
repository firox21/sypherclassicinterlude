package org.syphercore.gameserver.network.clientpackets;

import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.data.xml.EnchantSkillGroupsData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.enums.CategoryType;
import org.syphercore.gameserver.enums.SkillEnchantType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExEnchantSkillInfo;
import org.syphercore.gameserver.network.serverpackets.ExEnchantSkillInfoDetail;
import org.syphercore.gameserver.network.serverpackets.ExEnchantSkillResult;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;

public class RequestExEnchantSkill extends ClientPacket
{
	private static final Logger LOGGER = Logger.getLogger(RequestExEnchantSkill.class.getName());
	private static final Logger LOGGER_ENCHANT = Logger.getLogger("enchant.skills");
	
	private SkillEnchantType _type;
	private int _skillId;
	private int _skillLevel;
	private int _skillSubLevel;
	
	@Override
	protected void readImpl()
	{
		final int type = readInt();
		if ((type < 0) || (type >= SkillEnchantType.values().length))
		{
			PacketLogger.warning("Client send incorrect type " + type + " on packet: " + getClass().getSimpleName());
			return;
		}
		
		_type = SkillEnchantType.values()[type];
		_skillId = readInt();
		_skillLevel = readShort();
		_skillSubLevel = readShort();
	}
	
	@Override
	protected void runImpl()
	{
		if (!getClient().getFloodProtectors().canPerformPlayerAction())
		{
			return;
		}
		
		final Player player = getPlayer();
		if ((player == null) || (_type == null))
		{
			return;
		}
		
		if ((_skillId <= 0) || (_skillLevel <= 0) || (_skillSubLevel < 0))
		{
			PacketLogger.warning(player + " tried to exploit RequestExEnchantSkill!");
			return;
		}
		
		if ((_type != SkillEnchantType.NORMAL) && (_type != SkillEnchantType.BLESSED) && (_type != SkillEnchantType.CHANGE))
		{
			return;
		}
		
		if (!player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THE_SKILL_ENHANCING_FUNCTION_IN_THIS_CLASS_YOU_CAN_USE_CORRESPONDING_FUNCTION_WHEN_COMPLETING_THE_THIRD_CLASS_CHANGE);
			return;
		}
		
		if (player.getLevel() < 76)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THE_SKILL_ENHANCING_FUNCTION_ON_THIS_LEVEL_YOU_CAN_USE_THE_CORRESPONDING_FUNCTION_ON_LEVELS_HIGHER_THAN_LV_76);
			return;
		}
		
		if (!player.isAllowedToEnchantSkills() || player.isSellingBuffs() || player.isInOlympiadMode() || player.isInStoreMode())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THE_SKILL_ENHANCING_FUNCTION_IN_THIS_STATE_YOU_CAN_ENHANCE_SKILLS_WHEN_NOT_IN_BATTLE_AND_CANNOT_USE_THE_FUNCTION_WHILE_TRANSFORMED_IN_BATTLE_ON_A_MOUNT_OR_WHILE_THE_SKILL_IS_ON_COOLDOWN);
			return;
		}
		
		final Skill skill = player.getKnownSkill(_skillId);
		if ((skill == null) || (skill.getLevel() != _skillLevel) || !skill.isEnchantable())
		{
			return;
		}
		
		final int current = skill.getSubLevel();
		final int route = _skillSubLevel / 1000;
		final int target = _skillSubLevel % 1000;
		if (_type == SkillEnchantType.CHANGE)
		{
			// Same enchant level on another route.
			if ((current == 0) || (route == (current / 1000)) || (target != (current % 1000)))
			{
				return;
			}
		}
		else if (_skillSubLevel != (current == 0 ? (route * 1000) + 1 : current + 1))
		{
			return;
		}
		
		final EnchantSkillGroupsData.Entry entry = EnchantSkillGroupsData.getInstance().getEntry(_skillId, _skillLevel, _skillSubLevel);
		if ((entry == null) || (SkillData.getInstance().getSkill(_skillId, _skillLevel, _skillSubLevel) == null))
		{
			return;
		}
		
		final int multiplier = _type == SkillEnchantType.BLESSED ? EnchantSkillGroupsData.SAFE_ENCHANT_COST_MULTIPLIER : 1;
		final long sp = entry.getSp() * multiplier;
		final long adena = entry.getAdena() * multiplier;
		
		// Normal enchanting needs the codex only for the first level.
		int book = 0;
		if (_type == SkillEnchantType.BLESSED)
		{
			book = EnchantSkillGroupsData.SAFE_ENCHANT_BOOK;
		}
		else if (_type == SkillEnchantType.CHANGE)
		{
			book = EnchantSkillGroupsData.CHANGE_ENCHANT_BOOK;
		}
		else if (target == 1)
		{
			book = EnchantSkillGroupsData.NORMAL_ENCHANT_BOOK;
		}
		
		if (player.getSp() < sp)
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_SP_TO_ENCHANT_THAT_SKILL);
			return;
		}
		
		if ((player.getInventory().getAdena() < adena) || ((book != 0) && (player.getInventory().getInventoryItemCount(book, -1) < 1)))
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ALL_OF_THE_ITEMS_NEEDED_TO_ENCHANT_THAT_SKILL);
			return;
		}
		
		if ((book != 0) && !player.destroyItemByItemId("Skill enchanting", book, 1, player, true))
		{
			return;
		}
		
		if (!player.destroyItemByItemId("Skill enchanting", Inventory.ADENA_ID, adena, player, true))
		{
			return;
		}
		
		player.getStat().removeExpAndSp(0, sp, false);
		
		final int chance = entry.getChance(player.getLevel());
		boolean success = true;
		int newSubLevel = _skillSubLevel;
		if (_type == SkillEnchantType.CHANGE)
		{
			// Changing the route can cost up to three enchant levels.
			final int penalty = Rnd.get(Math.min(4, target));
			newSubLevel -= penalty;
			final SystemMessage sm = new SystemMessage(penalty == 0 ? SystemMessageId.ENCHANT_SKILL_ROUTE_CHANGE_WAS_SUCCESSFUL_LV_OF_ENCHANT_SKILL_S1_WILL_REMAIN : SystemMessageId.ENCHANT_SKILL_ROUTE_CHANGE_WAS_SUCCESSFUL_LV_OF_ENCHANT_SKILL_S1_HAS_BEEN_DECREASED_BY_S2);
			sm.addSkillName(_skillId);
			if (penalty != 0)
			{
				sm.addInt(penalty);
			}
			player.sendPacket(sm);
		}
		else if (Rnd.get(100) < chance)
		{
			player.sendPacket(new SystemMessage(SystemMessageId.SKILL_ENCHANT_WAS_SUCCESSFUL_S1_HAS_BEEN_ENCHANTED).addSkillName(_skillId));
		}
		else
		{
			success = false;
			if (_type == SkillEnchantType.BLESSED)
			{
				newSubLevel = current;
				player.sendPacket(new SystemMessage(SystemMessageId.SKILL_ENCHANT_FAILED_CURRENT_LEVEL_OF_ENCHANT_SKILL_S1_WILL_REMAIN_UNCHANGED).addSkillName(skill));
			}
			else
			{
				newSubLevel = 0;
				player.sendPacket(SystemMessageId.SKILL_ENCHANT_FAILED_THE_SKILL_WILL_BE_INITIALIZED);
			}
		}
		
		if (newSubLevel != current)
		{
			final Skill newSkill = SkillData.getInstance().getSkill(_skillId, _skillLevel, newSubLevel);
			final long reuse = player.getSkillRemainingReuseTime(skill.getReuseHashCode());
			if (reuse > 0)
			{
				player.addTimeStamp(newSkill, reuse);
			}
			player.addSkill(newSkill, true);
		}
		
		if (Config.LOG_SKILL_ENCHANTS)
		{
			LOGGER_ENCHANT.info((success ? "Success" : "Failed") + ", Character:" + player.getName() + " [" + player.getObjectId() + "] Account:" + player.getAccountName() + " IP:" + player.getIPAddress() + ", Skill:" + _skillId + " level " + _skillLevel + ", type " + _type + ", sub level " + current + " -> " + newSubLevel + ", chance " + chance);
		}
		
		player.sendPacket(success ? ExEnchantSkillResult.STATIC_PACKET_TRUE : ExEnchantSkillResult.STATIC_PACKET_FALSE);
		player.broadcastUserInfo();
		player.sendSkillList();
		
		// Show the next level of the route that was used.
		int next = (route * 1000) + 1;
		if (newSubLevel > 0)
		{
			next = Math.min(newSubLevel + 1, (route * 1000) + EnchantSkillGroupsData.getInstance().getMaxEnchantLevel(_skillId, _skillLevel, route));
		}
		player.sendPacket(new ExEnchantSkillInfo(_skillId, _skillLevel, newSubLevel, newSubLevel));
		player.sendPacket(new ExEnchantSkillInfoDetail(_type == SkillEnchantType.CHANGE ? SkillEnchantType.NORMAL : _type, _skillId, _skillLevel, next, player));
		player.updateShortCuts(_skillId, _skillLevel, newSubLevel);
	}
}
