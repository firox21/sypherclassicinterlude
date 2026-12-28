package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PetItemList extends AbstractItemPacket
{
	private final Collection<Item> _items;
	
	public PetItemList(Collection<Item> items)
	{
		_items = items;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PET_ITEM_LIST.writeId(this, buffer);
		buffer.writeShort(_items.size());
		for (Item item : _items)
		{
			writeItem(item, buffer);
		}
	}
}
