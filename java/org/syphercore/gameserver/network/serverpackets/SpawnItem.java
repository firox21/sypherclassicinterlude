package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class SpawnItem extends ServerPacket
{
	private final Item _item;
	
	public SpawnItem(Item item)
	{
		_item = item;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SPAWN_ITEM.writeId(this, buffer);
		buffer.writeInt(_item.getObjectId());
		buffer.writeInt(_item.getDisplayId());
		buffer.writeInt(_item.getX());
		buffer.writeInt(_item.getY());
		buffer.writeInt(_item.getZ());
		// only show item count if it is a stackable item
		buffer.writeInt(_item.isStackable());
		buffer.writeLong(_item.getCount());
		buffer.writeInt(0); // c2
		buffer.writeByte(_item.getEnchantLevel()); // Grand Crusade
		buffer.writeByte(_item.getAugmentation() != null); // Grand Crusade
		buffer.writeByte(0); // Grand Crusade
	}
}
