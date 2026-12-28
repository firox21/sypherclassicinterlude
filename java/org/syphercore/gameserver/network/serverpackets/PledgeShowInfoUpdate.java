package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.Config;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PledgeShowInfoUpdate extends ServerPacket
{
	private final Clan _clan;
	
	public PledgeShowInfoUpdate(Clan clan)
	{
		_clan = clan;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_SHOW_INFO_UPDATE.writeId(this, buffer);
		// sending empty data so client will ask all the info in response ;)
		buffer.writeInt(_clan.getId());
		buffer.writeInt(Config.SERVER_ID);
		buffer.writeInt(_clan.getCrestId());
		buffer.writeInt(_clan.getLevel()); // clan level
		buffer.writeInt(_clan.getCastleId());
		buffer.writeInt(0); // castle state ?
		buffer.writeInt(_clan.getHideoutId());
		buffer.writeInt(_clan.getFortId());
		buffer.writeInt(_clan.getRank());
		buffer.writeInt(_clan.getReputationScore()); // clan reputation score
		buffer.writeInt(0); // ?
		buffer.writeInt(0); // ?
		buffer.writeInt(_clan.getAllyId());
		buffer.writeString(_clan.getAllyName()); // c5
		buffer.writeInt(_clan.getAllyCrestId()); // c5
		buffer.writeInt(_clan.isAtWar()); // c5
		buffer.writeInt(0); // TODO: Find me!
		buffer.writeInt(0); // TODO: Find me!
	}
}
