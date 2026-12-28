package org.syphercore.gameserver.network.serverpackets.crystalization;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.holders.ItemChanceHolder;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExGetCrystalizingEstimation extends ServerPacket
{
	private final List<ItemChanceHolder> _items;
	
	public ExGetCrystalizingEstimation(List<ItemChanceHolder> items)
	{
		_items = items;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_GET_CRYSTALIZING_ESTIMATION.writeId(this, buffer);
		buffer.writeInt(_items.size());
		for (ItemChanceHolder holder : _items)
		{
			buffer.writeInt(holder.getId());
			buffer.writeLong(holder.getCount());
			buffer.writeDouble(holder.getChance());
		}
	}
}
