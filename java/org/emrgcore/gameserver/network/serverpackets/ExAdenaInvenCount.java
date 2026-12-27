package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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