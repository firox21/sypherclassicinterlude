package org.syphercore.gameserver.network.serverpackets.commission;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.AbstractItemPacket;

public class ExResponseCommissionItemList extends AbstractItemPacket
{
	private final Collection<Item> _items;
	
	public ExResponseCommissionItemList(Collection<Item> items)
	{
		_items = items;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RESPONSE_COMMISSION_ITEM_LIST.writeId(this, buffer);
		buffer.writeInt(_items.size());
		for (Item itemInstance : _items)
		{
			writeItem(itemInstance, buffer);
		}
	}
}
