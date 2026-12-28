package org.syphercore.gameserver.model.actor.request;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;

public class ShapeShiftingItemRequest extends AbstractRequest
{
	private Item _appearanceStone;
	private Item _appearanceExtractItem;
	
	public ShapeShiftingItemRequest(Player player, Item appearanceStone)
	{
		super(player);
		_appearanceStone = appearanceStone;
	}
	
	public Item getAppearanceStone()
	{
		return _appearanceStone;
	}
	
	public void setAppearanceStone(Item appearanceStone)
	{
		_appearanceStone = appearanceStone;
	}
	
	public Item getAppearanceExtractItem()
	{
		return _appearanceExtractItem;
	}
	
	public void setAppearanceExtractItem(Item appearanceExtractItem)
	{
		_appearanceExtractItem = appearanceExtractItem;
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
		if ((_appearanceStone == null) || (_appearanceExtractItem == null))
		{
			return false;
		}
		return (objectId > 0) && ((objectId == _appearanceStone.getObjectId()) || (objectId == _appearanceExtractItem.getObjectId()));
	}
}
