package org.syphercore.gameserver.model.votesystem;

import org.syphercore.gameserver.model.StatSet;

public class RewardVote
{
	private int _itemId;
	private int _itemCount;
	
	public RewardVote(StatSet set)
	{
		_itemId = set.getInt("itemId");
		_itemCount = set.getInt("itemCount");
	}
	
	public void setItemId(int itemId)
	{
		_itemId = itemId;
	}
	
	public void setItemCount(int itemCount)
	{
		_itemCount = itemCount;
	}
	
	public int getItemId()
	{
		return _itemId;
	}
	
	public int getItemCount()
	{
		return _itemCount;
	}
}