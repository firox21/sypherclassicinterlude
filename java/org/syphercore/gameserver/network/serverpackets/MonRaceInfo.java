package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class MonRaceInfo extends ServerPacket
{
	private final int _unknown1;
	private final int _unknown2;
	private final Npc[] _monsters;
	private final int[][] _speeds;
	
	public MonRaceInfo(int unknown1, int unknown2, Npc[] monsters, int[][] speeds)
	{
		/*
		 * -1 0 to initial the race 0 15322 to start race 13765 -1 in middle of race -1 0 to end the race
		 */
		_unknown1 = unknown1;
		_unknown2 = unknown2;
		_monsters = monsters;
		_speeds = speeds;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.MON_RACE_INFO.writeId(this, buffer);
		buffer.writeInt(_unknown1);
		buffer.writeInt(_unknown2);
		buffer.writeInt(8);
		for (int i = 0; i < 8; i++)
		{
			buffer.writeInt(_monsters[i].getObjectId()); // npcObjectID
			buffer.writeInt(_monsters[i].getTemplate().getDisplayId() + 1000000); // npcID
			buffer.writeInt(14107); // origin X
			buffer.writeInt(181875 + (58 * (7 - i))); // origin Y
			buffer.writeInt(-3566); // origin Z
			buffer.writeInt(12080); // end X
			buffer.writeInt(181875 + (58 * (7 - i))); // end Y
			buffer.writeInt(-3566); // end Z
			buffer.writeDouble(_monsters[i].getTemplate().getCollisionHeight());
			buffer.writeDouble(_monsters[i].getTemplate().getCollisionRadius());
			buffer.writeInt(120); // ?? unknown
			for (int j = 0; j < 20; j++)
			{
				if (_unknown1 == 0)
				{
					buffer.writeByte(_speeds[i][j]);
				}
				else
				{
					buffer.writeByte(0);
				}
			}
		}
	}
}
