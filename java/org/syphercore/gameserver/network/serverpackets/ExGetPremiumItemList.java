package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.PremiumItem;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExGetPremiumItemList extends ServerPacket
{
	private final Player _player;
	private final Map<Integer, PremiumItem> _map;
	
	public ExGetPremiumItemList(Player player)
	{
		_player = player;
		_map = _player.getPremiumItemList();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_GET_PREMIUM_ITEM_LIST.writeId(this, buffer);
		buffer.writeInt(_map.size());
		for (Entry<Integer, PremiumItem> entry : _map.entrySet())
		{
			final PremiumItem item = entry.getValue();
			buffer.writeLong(entry.getKey());
			buffer.writeInt(item.getItemId());
			buffer.writeLong(item.getCount());
			buffer.writeInt(0); // ?
			buffer.writeString(item.getSender());
		}
	}
}
