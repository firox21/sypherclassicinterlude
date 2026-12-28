package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.ItemInfo;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class InventoryUpdate extends AbstractInventoryUpdate
{
	public InventoryUpdate()
	{
	}
	
	public InventoryUpdate(Item item)
	{
		super(item);
	}
	
	public InventoryUpdate(List<ItemInfo> items)
	{
		super(items);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.INVENTORY_UPDATE.writeId(this, buffer);
		writeItems(buffer);
	}
}
