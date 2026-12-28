package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExBrPremiumState extends ServerPacket
{
	private final Player _player;
	
	public ExBrPremiumState(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BR_PREMIUM_STATE.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeByte(_player.hasPremiumStatus() || (_player.getVipTier() > 0));
	}
}
