package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExTacticalSign extends ServerPacket
{
	private final Creature _target;
	private final int _tokenId;
	
	public ExTacticalSign(Creature target, int tokenId)
	{
		_target = target;
		_tokenId = tokenId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_TACTICAL_SIGN.writeId(this, buffer);
		buffer.writeInt(_target.getObjectId());
		buffer.writeInt(_tokenId);
	}
}