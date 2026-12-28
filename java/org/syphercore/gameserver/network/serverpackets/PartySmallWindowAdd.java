package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PartySmallWindowAdd extends ServerPacket
{
	private final Player _member;
	private final Party _party;
	
	public PartySmallWindowAdd(Player member, Party party)
	{
		_member = member;
		_party = party;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PARTY_SMALL_WINDOW_ADD.writeId(this, buffer);
		buffer.writeInt(_party.getLeaderObjectId()); // c3
		buffer.writeInt(_party.getDistributionType().getId()); // c3
		buffer.writeInt(_member.getObjectId());
		buffer.writeString(_member.getName());
		buffer.writeInt((int) _member.getCurrentCp()); // c4
		buffer.writeInt(_member.getMaxCp()); // c4
		buffer.writeInt((int) _member.getCurrentHp());
		buffer.writeInt(_member.getMaxHp());
		buffer.writeInt((int) _member.getCurrentMp());
		buffer.writeInt(_member.getMaxMp());
		buffer.writeInt(_member.getVitalityPoints());
		buffer.writeByte(_member.getLevel());
		buffer.writeShort(_member.getClassId().getId());
		buffer.writeByte(0);
		buffer.writeShort(_member.getRace().ordinal());
	}
}
