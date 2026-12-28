package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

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