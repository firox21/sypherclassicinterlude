package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExReplyPostItemList extends AbstractItemPacket
{
	private final Player _player;
	private final Collection<Item> _itemList;
	
	public ExReplyPostItemList(Player player)
	{
		_player = player;
		_itemList = _player.getInventory().getAvailableItems(true, false, false);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_REPLY_POST_ITEM_LIST.writeId(this, buffer);
		buffer.writeInt(_itemList.size());
		for (Item item : _itemList)
		{
			writeItem(item, buffer);
		}
	}
}
