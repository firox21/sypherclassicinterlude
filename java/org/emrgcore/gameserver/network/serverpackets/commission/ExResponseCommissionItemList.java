package org.emrgcore.gameserver.network.serverpackets.commission;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.AbstractItemPacket;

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
