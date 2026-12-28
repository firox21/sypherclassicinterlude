package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PledgeSkillList extends ServerPacket
{
	private final Collection<Skill> _skills;
	private final Collection<SubPledgeSkill> _subSkills;
	
	public static class SubPledgeSkill
	{
		int _subType;
		int _skillId;
		int _skillLevel;
		
		public SubPledgeSkill(int subType, int skillId, int skillLevel)
		{
			_subType = subType;
			_skillId = skillId;
			_skillLevel = skillLevel;
		}
	}
	
	public PledgeSkillList(Clan clan)
	{
		_skills = clan.getAllSkills();
		_subSkills = clan.getAllSubSkills();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_SKILL_LIST.writeId(this, buffer);
		buffer.writeInt(_skills.size());
		buffer.writeInt(_subSkills.size()); // Squad skill length
		for (Skill sk : _skills)
		{
			buffer.writeInt(sk.getDisplayId());
			buffer.writeShort(sk.getDisplayLevel());
			buffer.writeShort(0); // Sub level
		}
		for (SubPledgeSkill sk : _subSkills)
		{
			buffer.writeInt(sk._subType); // Clan Sub-unit types
			buffer.writeInt(sk._skillId);
			buffer.writeShort(sk._skillLevel);
			buffer.writeShort(0); // Sub level
		}
	}
}
