package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.TradeItem;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PrivateStoreManageListSell extends AbstractItemPacket
{
	private final int _objId;
	private final long _playerAdena;
	private final boolean _packageSale;
	private final Collection<TradeItem> _itemList;
	private final Collection<TradeItem> _sellList;
	
	public PrivateStoreManageListSell(Player player, boolean isPackageSale)
	{
		_objId = player.getObjectId();
		_playerAdena = player.getAdena();
		player.getSellList().updateItems();
		_packageSale = isPackageSale;
		_itemList = player.getInventory().getAvailableItems(player.getSellList());
		_sellList = player.getSellList().getItems();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PRIVATE_STORE_MANAGE_LIST.writeId(this, buffer);
		
		buffer.writeInt(_objId);
		buffer.writeInt(_packageSale); // Package sell
		buffer.writeLong(_playerAdena);
		
		buffer.writeInt(_itemList.size()); // for potential sells
		for (TradeItem item : _itemList)
		{
			writeItem(item, buffer);
			buffer.writeLong(item.getItem().getReferencePrice() * 2);
		}
		
		buffer.writeInt(_sellList.size()); // count for any items already added for sell
		for (TradeItem item : _sellList)
		{
			writeItem(item, buffer);
			buffer.writeLong(item.getPrice());
			buffer.writeLong(item.getItem().getReferencePrice() * 2);
		}
	}
}
