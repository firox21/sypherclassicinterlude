package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExShowChannelingEffect extends AbstractItemPacket
{
	private final Creature _caster;
	private final Creature _target;
	private final int _state;
	
	public ExShowChannelingEffect(Creature caster, Creature target, int state)
	{
		_caster = caster;
		_target = target;
		_state = state;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_CHANNELING_EFFECT.writeId(this, buffer);
		buffer.writeInt(_caster.getObjectId());
		buffer.writeInt(_target.getObjectId());
		buffer.writeInt(_state);
	}
}
