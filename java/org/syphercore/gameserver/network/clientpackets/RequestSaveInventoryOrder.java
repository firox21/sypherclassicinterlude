package org.syphercore.gameserver.network.clientpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.gameserver.enums.ItemLocation;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.Inventory;

/**
 * Format:(ch) d[dd]
 */
public class RequestSaveInventoryOrder extends ClientPacket
{
	private final List<Integer> _objectIds = new ArrayList<>();
	private final List<Integer> _orders = new ArrayList<>();
	
	/** client limit */
	private static final int LIMIT = 125;
	
	@Override
	protected void readImpl()
	{
		int sz = Math.min(readInt(), LIMIT);
		for (int i = 0; i < sz; i++)
		{
			_objectIds.add(readInt());
			_orders.add(readInt());
		}
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Inventory inventory = player.getInventory();
		for (int i = 0, size = _objectIds.size(); i < size; i++)
		{
			final Item item = inventory.getItemByObjectId(_objectIds.get(i));
			if ((item != null) && (item.getItemLocation() == ItemLocation.INVENTORY))
			{
				item.setItemLocation(ItemLocation.INVENTORY, _orders.get(i));
			}
		}
	}
}
