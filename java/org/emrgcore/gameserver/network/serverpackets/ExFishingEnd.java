package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExFishingEnd extends ServerPacket
{
	private final boolean _win;
	private final Creature _creature;
	
	public ExFishingEnd(boolean win, Player character)
	{
		_win = win;
		_creature = character;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_FISHING_END.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeByte(_win);
	}
}