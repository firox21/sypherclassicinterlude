package org.emrgcore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.BuffInfo;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExAbnormalStatusUpdateFromTarget extends ServerPacket
{
	private final Creature _creature;
	private final List<BuffInfo> _effects = new ArrayList<>();
	
	public ExAbnormalStatusUpdateFromTarget(Creature creature)
	{
		_creature = creature;
		for (BuffInfo info : creature.getEffectList().getEffects())
		{
			if ((info != null) && info.isInUse() && !info.getSkill().isToggle())
			{
				_effects.add(info);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ABNORMAL_STATUS_UPDATE_FROM_TARGET.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeShort(0); // The entries below are switched off, so none are counted.
		// for (BuffInfo info : _effects)
		// {
		// buffer.writeInt(info.getSkill().getDisplayId());
		// buffer.writeShort(info.getSkill().getDisplayLevel());
		// buffer.writeShort(info.getSkill().getSubLevel());
		// buffer.writeShort(info.getSkill().getAbnormalType().getClientId());
		// writeOptionalInt(info.getSkill().isAura() ? -1 : info.getTime(), buffer);
		// buffer.writeInt(info.getEffectorObjectId());
		// }
	}
}
