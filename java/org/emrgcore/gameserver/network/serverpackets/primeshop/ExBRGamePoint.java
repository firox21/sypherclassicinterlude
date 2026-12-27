package org.emrgcore.gameserver.network.serverpackets.primeshop;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExBRGamePoint extends ServerPacket
{
	private final int _charId;
	private final int _charPoints;
	
	public ExBRGamePoint(Player player)
	{
		_charId = player.getObjectId();
		_charPoints = player.getPrimePoints();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BR_GAME_POINT.writeId(this, buffer);
		buffer.writeInt(_charId);
		buffer.writeLong(_charPoints);
		buffer.writeInt(0);
	}
}
