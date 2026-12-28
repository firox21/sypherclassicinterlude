package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExFishingStart extends ServerPacket
{
	private final Player _player;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _fishType;
	private final boolean _isNightLure;
	
	public ExFishingStart(Player player, int fishType, int x, int y, int z, boolean isNightLure)
	{
		_player = player;
		_fishType = fishType;
		_x = x;
		_y = y;
		_z = z;
		_isNightLure = isNightLure;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_FISHING_START.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeInt(_fishType); // fish type
		buffer.writeInt(_x); // x position
		buffer.writeInt(_y); // y position
		buffer.writeInt(_z); // z position
		buffer.writeByte(_isNightLure); // night lure
		buffer.writeByte(0); // show fish rank result button
	}
}