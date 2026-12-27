package org.emrgcore.gameserver.network.serverpackets.mentoring;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExMentorAdd extends ServerPacket
{
	final Player _mentor;
	
	public ExMentorAdd(Player mentor)
	{
		_mentor = mentor;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MENTOR_ADD.writeId(this, buffer);
		buffer.writeString(_mentor.getName());
		buffer.writeInt(_mentor.getActiveClass());
		buffer.writeInt(_mentor.getLevel());
	}
}
