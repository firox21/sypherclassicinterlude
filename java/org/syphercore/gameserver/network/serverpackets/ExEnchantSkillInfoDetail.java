package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.EnchantSkillGroupsData;
import org.syphercore.gameserver.enums.SkillEnchantType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExEnchantSkillInfoDetail extends ServerPacket
{
	private final SkillEnchantType _type;
	private final int _skillId;
	private final int _skillLevel;
	private final int _skillSubLevel;
	private final EnchantSkillGroupsData.Entry _entry;
	private final int _playerLevel;
	private final int _currentSubLevel;
	
	public ExEnchantSkillInfoDetail(SkillEnchantType type, int skillId, int skillLevel, int skillSubLevel, Player player)
	{
		_type = type;
		_skillId = skillId;
		_skillLevel = skillLevel;
		_skillSubLevel = skillSubLevel;
		_entry = EnchantSkillGroupsData.getInstance().getEntry(skillId, skillLevel, skillSubLevel);
		_playerLevel = player.getLevel();
		final Skill skill = player.getKnownSkill(skillId);
		_currentSubLevel = skill == null ? 0 : skill.getSubLevel();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_SKILL_INFO_DETAIL.writeId(this, buffer);
		buffer.writeInt(_type.ordinal());
		buffer.writeInt(_skillId);
		buffer.writeShort(_skillLevel);
		buffer.writeShort(_skillSubLevel);
		if (_entry != null)
		{
			final boolean change = _type == SkillEnchantType.CHANGE;
			final int multiplier = _type == SkillEnchantType.BLESSED ? EnchantSkillGroupsData.SAFE_ENCHANT_COST_MULTIPLIER : 1;
			int book = EnchantSkillGroupsData.NORMAL_ENCHANT_BOOK;
			int count = (_skillSubLevel % 1000) == 1 ? 1 : 0;
			if (_type == SkillEnchantType.BLESSED)
			{
				book = EnchantSkillGroupsData.SAFE_ENCHANT_BOOK;
				count = 1;
			}
			else if (change)
			{
				book = EnchantSkillGroupsData.CHANGE_ENCHANT_BOOK;
				count = (_currentSubLevel / 1000) == (_skillSubLevel / 1000) ? 0 : 1;
			}
			buffer.writeLong(_entry.getSp() * multiplier);
			buffer.writeInt(change ? 100 : _entry.getChance(_playerLevel));
			// The client expects both the adena and the codex, even with a count of zero.
			buffer.writeInt(2);
			buffer.writeInt(Inventory.ADENA_ID);
			buffer.writeInt((int) (_entry.getAdena() * multiplier));
			buffer.writeInt(book);
			buffer.writeInt(count);
		}
	}
}
