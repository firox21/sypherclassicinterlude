package org.syphercore.gameserver.model.itemcontainer;

import java.util.logging.Level;

import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.enums.ItemLocation;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;

public class PlayerRefund extends ItemContainer
{
	private final Player _owner;
	
	public PlayerRefund(Player owner)
	{
		_owner = owner;
	}
	
	@Override
	public String getName()
	{
		return "Refund";
	}
	
	@Override
	public Player getOwner()
	{
		return _owner;
	}
	
	@Override
	public ItemLocation getBaseLocation()
	{
		return ItemLocation.REFUND;
	}
	
	@Override
	protected void addItem(Item item)
	{
		super.addItem(item);
		try
		{
			if (getSize() > 12)
			{
				final Item removedItem = _items.stream().findFirst().get();
				if (_items.remove(removedItem))
				{
					ItemData.getInstance().destroyItem("ClearRefund", removedItem, getOwner(), null);
					removedItem.updateDatabase(true);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "addItem()", e);
		}
	}
	
	@Override
	public void refreshWeight()
	{
	}
	
	@Override
	public void deleteMe()
	{
		try
		{
			for (Item item : _items)
			{
				ItemData.getInstance().destroyItem("ClearRefund", item, getOwner(), null);
				item.updateDatabase(true);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		_items.clear();
	}
	
	@Override
	public void restore()
	{
	}
}