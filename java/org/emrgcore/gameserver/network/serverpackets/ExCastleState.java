package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.siege.Castle;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExCastleState extends ServerPacket
{
	private final int _castleId;
	
	public ExCastleState(Castle castle)
	{
		_castleId = castle.getResidenceId();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CASTLE_STATE.writeId(this, buffer);
		buffer.writeInt(_castleId);
	}
}
