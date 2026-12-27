package org.emrgcore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ItemList extends AbstractItemPacket
{
	private final Player _player;
	private final boolean _showWindow;
	private final List<Item> _items = new ArrayList<>();
	
	public ItemList(Player player, boolean showWindow)
	{
		_player = player;
		_showWindow = showWindow;
		for (Item item : player.getInventory().getItems())
		{
			if (!item.isQuestItem())
			{
				_items.add(item);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ITEM_LIST.writeId(this, buffer);
		buffer.writeShort(_showWindow);
		buffer.writeShort(_items.size());
		for (Item item : _items)
		{
			writeItem(item, buffer);
		}
		writeInventoryBlock(_player.getInventory(), buffer);
	}
}
