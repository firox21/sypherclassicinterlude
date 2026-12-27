package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class GMViewWarehouseWithdrawList extends AbstractItemPacket
{
	private final Collection<Item> _items;
	private final String _playerName;
	private final long _money;
	
	public GMViewWarehouseWithdrawList(Player player)
	{
		_items = player.getWarehouse().getItems();
		_playerName = player.getName();
		_money = player.getWarehouse().getAdena();
	}
	
	public GMViewWarehouseWithdrawList(Clan clan)
	{
		_playerName = clan.getLeaderName();
		_items = clan.getWarehouse().getItems();
		_money = clan.getWarehouse().getAdena();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.GM_VIEW_WAREHOUSE_WITHDRAW_LIST.writeId(this, buffer);
		buffer.writeString(_playerName);
		buffer.writeLong(_money);
		buffer.writeShort(_items.size());
		for (Item item : _items)
		{
			writeItem(item, buffer);
			buffer.writeInt(item.getObjectId());
		}
	}
}
