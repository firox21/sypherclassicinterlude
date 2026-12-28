package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.TradeItem;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PrivateStoreManageListBuy extends AbstractItemPacket
{
	private final int _objId;
	private final long _playerAdena;
	private final Collection<Item> _itemList;
	private final Collection<TradeItem> _buyList;
	
	public PrivateStoreManageListBuy(Player player)
	{
		_objId = player.getObjectId();
		_playerAdena = player.getAdena();
		player.getBuyList().updateItems();
		_itemList = player.getInventory().getUniqueItems(false, true);
		_buyList = player.getBuyList().getItems();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PRIVATE_STORE_BUY_MANAGE_LIST.writeId(this, buffer);
		
		buffer.writeInt(_objId);
		buffer.writeLong(_playerAdena);
		
		buffer.writeInt(_itemList.size()); // inventory items for potential buy
		for (Item item : _itemList)
		{
			writeItem(item, buffer);
			buffer.writeLong(item.getTemplate().getReferencePrice() * 2);
		}
		
		buffer.writeInt(_buyList.size()); // count for all items already added for buy
		for (TradeItem item : _buyList)
		{
			writeItem(item, buffer);
			buffer.writeLong(item.getPrice());
			buffer.writeLong(item.getItem().getReferencePrice() * 2);
			buffer.writeLong(item.getCount());
		}
	}
}
