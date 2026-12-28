package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.AcquireSkillType;
import org.syphercore.gameserver.model.SkillLearn;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAcquirableSkillListByClass extends ServerPacket
{
	private final Collection<SkillLearn> _learnable;
	private final AcquireSkillType _type;
	
	public ExAcquirableSkillListByClass(Collection<SkillLearn> learnable, AcquireSkillType type)
	{
		_learnable = learnable;
		_type = type;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ACQUIRABLE_SKILL_LIST_BY_CLASS.writeId(this, buffer);
		buffer.writeShort(_type.getId());
		buffer.writeShort(_learnable.size());
		for (SkillLearn skill : _learnable)
		{
			buffer.writeInt(skill.getSkillId());
			buffer.writeShort(skill.getSkillLevel());
			buffer.writeShort(skill.getSkillLevel());
			buffer.writeByte(skill.getGetLevel());
			buffer.writeLong(skill.getLevelUpSp());
			buffer.writeByte(skill.getRequiredItems().size());
			if (_type == AcquireSkillType.SUBPLEDGE)
			{
				buffer.writeShort(0);
			}
		}
	}
}
