package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class PledgeStatusChanged extends ServerPacket
{
	private final Clan _clan;
	
	public PledgeStatusChanged(Clan clan)
	{
		_clan = clan;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_STATUS_CHANGED.writeId(this, buffer);
		buffer.writeInt(0);
		buffer.writeInt(_clan.getLeaderId());
		buffer.writeInt(_clan.getId());
		buffer.writeInt(_clan.getCrestId());
		buffer.writeInt(_clan.getAllyId());
		buffer.writeInt(_clan.getAllyCrestId());
		buffer.writeInt(_clan.getCrestLargeId());
		buffer.writeInt(0); // pledge type ?
	}
}
