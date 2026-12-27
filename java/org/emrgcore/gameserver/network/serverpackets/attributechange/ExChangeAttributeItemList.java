package org.emrgcore.gameserver.network.serverpackets.attributechange;

import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.ItemInfo;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.AbstractItemPacket;

public class ExChangeAttributeItemList extends AbstractItemPacket
{
	private final List<ItemInfo> _itemsList;
	private final int _itemId;
	
	public ExChangeAttributeItemList(int itemId, List<ItemInfo> itemList)
	{
		_itemId = itemId;
		_itemsList = itemList;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_ATTRIBUTE_ITEM_LIST.writeId(this, buffer);
		buffer.writeInt(_itemId);
		buffer.writeInt(_itemsList.size());
		for (ItemInfo item : _itemsList)
		{
			writeItem(item, buffer);
		}
	}
}
