package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.clan.ClanMember;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class PledgeReceiveMemberInfo extends ServerPacket
{
	private final ClanMember _member;
	
	public PledgeReceiveMemberInfo(ClanMember member)
	{
		_member = member;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_RECEIVE_MEMBER_INFO.writeId(this, buffer);
		buffer.writeInt(_member.getPledgeType());
		buffer.writeString(_member.getName());
		buffer.writeString(_member.getTitle()); // title
		buffer.writeInt(_member.getPowerGrade()); // power
		// clan or subpledge name
		if (_member.getPledgeType() != 0)
		{
			buffer.writeString((_member.getClan().getSubPledge(_member.getPledgeType())).getName());
		}
		else
		{
			buffer.writeString(_member.getClan().getName());
		}
		buffer.writeString(_member.getApprenticeOrSponsorName()); // name of this member's apprentice/sponsor
	}
}
