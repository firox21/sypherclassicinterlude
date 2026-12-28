package org.syphercore.gameserver.model.actor.request;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;

public class CompoundRequest extends AbstractRequest
{
	private int _itemOne;
	private int _itemTwo;
	
	public CompoundRequest(Player player)
	{
		super(player);
	}
	
	public Item getItemOne()
	{
		return getPlayer().getInventory().getItemByObjectId(_itemOne);
	}
	
	public void setItemOne(int itemOne)
	{
		_itemOne = itemOne;
	}
	
	public Item getItemTwo()
	{
		return getPlayer().getInventory().getItemByObjectId(_itemTwo);
	}
	
	public void setItemTwo(int itemTwo)
	{
		_itemTwo = itemTwo;
	}
	
	@Override
	public boolean isItemRequest()
	{
		return true;
	}
	
	@Override
	public boolean canWorkWith(AbstractRequest request)
	{
		return !request.isItemRequest();
	}
	
	@Override
	public boolean isUsing(int objectId)
	{
		return (objectId > 0) && ((objectId == _itemOne) || (objectId == _itemTwo));
	}
}
