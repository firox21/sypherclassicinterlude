package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.CastleManager;
import org.emrgcore.gameserver.model.siege.Castle;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExSendManorList extends ServerPacket
{
	public static final ExSendManorList STATIC_PACKET = new ExSendManorList();
	
	private ExSendManorList()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SEND_MANOR_LIST.writeId(this, buffer);
		final Collection<Castle> castles = CastleManager.getInstance().getCastles();
		buffer.writeInt(castles.size());
		for (Castle castle : castles)
		{
			buffer.writeInt(castle.getResidenceId());
		}
	}
}
