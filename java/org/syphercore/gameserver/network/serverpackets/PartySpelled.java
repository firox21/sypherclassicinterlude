package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PartySpelled extends ServerPacket
{
	private final List<BuffInfo> _effects = new ArrayList<>();
	private final List<Skill> _effects2 = new ArrayList<>();
	private final Creature _creature;
	
	public PartySpelled(Creature creature)
	{
		_creature = creature;
	}
	
	public void addSkill(BuffInfo info)
	{
		_effects.add(info);
	}
	
	public void addSkill(Skill skill)
	{
		_effects2.add(skill);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PARTY_SPELLED.writeId(this, buffer);
		buffer.writeInt(_creature.isServitor() ? 2 : _creature.isPet() ? 1 : 0);
		buffer.writeInt(_creature.getObjectId());
		final List<BuffInfo> effects = _effects.stream().filter(info -> (info != null) && info.isInUse()).toList();
		final List<Skill> effects2 = _effects2.stream().filter(skill -> skill != null).toList();
		buffer.writeInt(effects.size() + effects2.size());
		for (BuffInfo info : effects)
		{
			if (info != null)
			{
				buffer.writeInt(info.getSkill().getDisplayId());
				buffer.writeShort(info.getSkill().getDisplayLevel());
				if (Config.ABNORMAL_SEND_SUB_LEVEL)
				{
					buffer.writeShort(info.getSkill().getSubLevel());
				}
				buffer.writeInt(info.getSkill().getAbnormalType().getClientId());
				writeOptionalInt(info.getSkill().isAura() ? -1 : info.getTime(), buffer);
			}
		}
		for (Skill skill : effects2)
		{
			if (skill != null)
			{
				buffer.writeInt(skill.getDisplayId());
				buffer.writeShort(skill.getDisplayLevel());
				if (Config.ABNORMAL_SEND_SUB_LEVEL)
				{
					buffer.writeShort(skill.getSubLevel());
				}
				buffer.writeInt(skill.getAbnormalType().getClientId());
				buffer.writeShort(-1);
			}
		}
	}
}
