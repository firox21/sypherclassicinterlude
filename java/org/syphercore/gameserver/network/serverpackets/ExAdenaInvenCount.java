package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAdenaInvenCount extends ServerPacket
{
	private final Player _player;
	
	public ExAdenaInvenCount(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ADENA_INVEN_COUNT.writeId(this, buffer);
		buffer.writeLong(_player.getAdena());
		buffer.writeShort(_player.getInventory().getSize());
	}
}