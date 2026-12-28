package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.Henna;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class HennaRemoveList extends ServerPacket
{
	private final Player _player;
	
	public HennaRemoveList(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.HENNA_UNEQUIP_LIST.writeId(this, buffer);
		buffer.writeLong(_player.getAdena());
		buffer.writeInt(3); // seems to be max size
		buffer.writeInt(3 - _player.getHennaEmptySlots());
		for (Henna henna : _player.getHennaList())
		{
			if (henna != null)
			{
				buffer.writeInt(henna.getDyeId());
				buffer.writeInt(henna.getDyeItemId());
				buffer.writeLong(henna.getCancelCount());
				buffer.writeLong(henna.getCancelFee());
				buffer.writeInt(henna.isAllowedClass(_player.getClassId()));
			}
		}
	}
}
