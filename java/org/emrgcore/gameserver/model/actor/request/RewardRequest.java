package org.emrgcore.gameserver.model.actor.request;

import org.emrgcore.gameserver.model.actor.Player;

public class RewardRequest extends AbstractRequest
{
	public RewardRequest(Player player)
	{
		super(player);
	}
	
	@Override
	public boolean isUsing(int objectId)
	{
		return false;
	}
}
