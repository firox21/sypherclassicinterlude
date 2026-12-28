package org.syphercore.gameserver.network.serverpackets;

import java.util.HashSet;
import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.xml.ElementalAttributeData;
import org.syphercore.gameserver.enums.AttributeType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExChooseInventoryAttributeItem extends ServerPacket
{
	private final int _itemId;
	private final long _count;
	private final AttributeType _atribute;
	private final int _level;
	private final Set<Integer> _items = new HashSet<>();
	
	public ExChooseInventoryAttributeItem(Player player, Item stone)
	{
		_itemId = stone.getDisplayId();
		_count = stone.getCount();
		_atribute = ElementalAttributeData.getInstance().getItemElement(_itemId);
		if (_atribute == AttributeType.NONE)
		{
			throw new IllegalArgumentException("Undefined Atribute item: " + stone);
		}
		_level = ElementalAttributeData.getInstance().getMaxElementLevel(_itemId);
		// Register only items that can be put an attribute stone/crystal
		for (Item item : player.getInventory().getItems())
		{
			if (item.isElementable())
			{
				_items.add(item.getObjectId());
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHOOSE_INVENTORY_ATTRIBUTE_ITEM.writeId(this, buffer);
		buffer.writeInt(_itemId);
		buffer.writeLong(_count);
		buffer.writeInt(_atribute == AttributeType.FIRE); // Fire
		buffer.writeInt(_atribute == AttributeType.WATER); // Water
		buffer.writeInt(_atribute == AttributeType.WIND); // Wind
		buffer.writeInt(_atribute == AttributeType.EARTH); // Earth
		buffer.writeInt(_atribute == AttributeType.HOLY); // Holy
		buffer.writeInt(_atribute == AttributeType.DARK); // Unholy
		buffer.writeInt(_level); // Item max attribute level
		buffer.writeInt(_items.size());
		_items.forEach(buffer::writeInt);
	}
}
