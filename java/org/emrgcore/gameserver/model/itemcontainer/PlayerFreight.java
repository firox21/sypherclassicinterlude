package org.emrgcore.gameserver.model.itemcontainer;

import org.emrgcore.Config;
import org.emrgcore.gameserver.enums.ItemLocation;
import org.emrgcore.gameserver.model.actor.Player;

public class PlayerFreight extends ItemContainer
{
	private final Player _owner;
	private final int _ownerId;
	
	public PlayerFreight(int objectId)
	{
		_owner = null;
		_ownerId = objectId;
		restore();
	}
	
	public PlayerFreight(Player owner)
	{
		_owner = owner;
		_ownerId = owner.getObjectId();
	}
	
	@Override
	public int getOwnerId()
	{
		return _ownerId;
	}
	
	@Override
	public Player getOwner()
	{
		return _owner;
	}
	
	@Override
	public ItemLocation getBaseLocation()
	{
		return ItemLocation.FREIGHT;
	}
	
	@Override
	public String getName()
	{
		return "Freight";
	}
	
	@Override
	public boolean validateCapacity(long slots)
	{
		return ((getSize() + slots) <= Config.ALT_FREIGHT_SLOTS);
	}
	
	@Override
	public void refreshWeight()
	{
	}
}