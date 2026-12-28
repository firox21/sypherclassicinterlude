package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.clan.ClanMember;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PledgeReceivePowerInfo extends ServerPacket
{
	private final ClanMember _member;
	
	public PledgeReceivePowerInfo(ClanMember member)
	{
		_member = member;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_RECEIVE_POWER_INFO.writeId(this, buffer);
		buffer.writeInt(_member.getPowerGrade()); // power grade
		buffer.writeString(_member.getName());
		buffer.writeInt(_member.getClan().getRankPrivs(_member.getPowerGrade()).getBitmask()); // privileges
	}
}
