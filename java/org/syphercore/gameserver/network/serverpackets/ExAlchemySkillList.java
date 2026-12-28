package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.SkillTreeData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.CommonSkill;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAlchemySkillList extends ServerPacket
{
	private final List<Skill> _skills = new ArrayList<>();
	
	public ExAlchemySkillList(Player player)
	{
		for (Skill s : player.getAllSkills())
		{
			if (SkillTreeData.getInstance().isAlchemySkill(s.getId(), s.getLevel()))
			{
				_skills.add(s);
			}
		}
		_skills.add(SkillData.getInstance().getSkill(CommonSkill.ALCHEMY_CUBE.getId(), 1));
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ALCHEMY_SKILL_LIST.writeId(this, buffer);
		buffer.writeInt(_skills.size());
		for (Skill skill : _skills)
		{
			buffer.writeInt(skill.getId());
			buffer.writeInt(skill.getLevel());
			buffer.writeLong(0); // Always 0 on Naia, SP I guess?
			buffer.writeByte(skill.getId() != CommonSkill.ALCHEMY_CUBE.getId()); // This is type in flash, visible or not
		}
	}
}
