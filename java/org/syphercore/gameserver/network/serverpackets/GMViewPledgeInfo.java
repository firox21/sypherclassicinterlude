package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.ClanMember;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class GMViewPledgeInfo extends ServerPacket
{
	private final Clan _clan;
	private final Player _player;
	
	public GMViewPledgeInfo(Clan clan, Player player)
	{
		_clan = clan;
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.GM_VIEW_PLEDGE_INFO.writeId(this, buffer);
		buffer.writeInt(0);
		buffer.writeString(_player.getName());
		buffer.writeInt(_clan.getId());
		buffer.writeInt(0);
		buffer.writeString(_clan.getName());
		buffer.writeString(_clan.getLeaderName());
		buffer.writeInt(_clan.getCrestId()); // -> no, it's no longer used (nuocnam) fix by game
		buffer.writeInt(_clan.getLevel());
		buffer.writeInt(_clan.getCastleId());
		buffer.writeInt(_clan.getHideoutId());
		buffer.writeInt(_clan.getFortId());
		buffer.writeInt(_clan.getRank());
		buffer.writeInt(_clan.getReputationScore());
		buffer.writeInt(0);
		buffer.writeInt(0);
		buffer.writeInt(0);
		buffer.writeInt(_clan.getAllyId()); // c2
		buffer.writeString(_clan.getAllyName()); // c2
		buffer.writeInt(_clan.getAllyCrestId()); // c2
		buffer.writeInt(_clan.isAtWar()); // c3
		buffer.writeInt(0); // T3 Unknown
		buffer.writeInt(_clan.getMembers().size());
		for (ClanMember member : _clan.getMembers())
		{
			if (member != null)
			{
				buffer.writeString(member.getName());
				buffer.writeInt(member.getLevel());
				buffer.writeInt(member.getClassId());
				buffer.writeInt(member.getSex());
				buffer.writeInt(member.getRaceOrdinal());
				buffer.writeByte(member.isOnline() ? member.getObjectId() : 0);
				buffer.writeInt(member.getSponsor() != 0);
				buffer.writeInt(0); // Unknown.
			}
		}
	}
}
