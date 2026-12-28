package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ManagePledgePower extends ServerPacket
{
	private final int _action;
	private final Clan _clan;
	private final int _rank;
	
	public ManagePledgePower(Clan clan, int action, int rank)
	{
		_clan = clan;
		_action = action;
		_rank = rank;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.MANAGE_PLEDGE_POWER.writeId(this, buffer);
		buffer.writeInt(_rank);
		buffer.writeInt(_action);
		buffer.writeInt(_clan.getRankPrivs(_rank).getBitmask());
	}
}
