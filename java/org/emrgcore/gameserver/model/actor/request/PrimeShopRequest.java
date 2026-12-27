package org.emrgcore.gameserver.model.actor.request;

import org.emrgcore.gameserver.model.actor.Player;

public class PrimeShopRequest extends AbstractRequest
{
	public PrimeShopRequest(Player player)
	{
		super(player);
	}
	
	@Override
	public boolean isUsing(int objectId)
	{
		return false;
	}
}
