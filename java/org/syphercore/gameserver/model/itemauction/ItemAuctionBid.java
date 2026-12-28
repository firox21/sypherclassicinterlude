package org.syphercore.gameserver.model.itemauction;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;

public class ItemAuctionBid
{
	private final int _playerObjId;
	private long _lastBid;
	
	public ItemAuctionBid(int playerObjId, long lastBid)
	{
		_playerObjId = playerObjId;
		_lastBid = lastBid;
	}
	
	public int getPlayerObjId()
	{
		return _playerObjId;
	}
	
	public long getLastBid()
	{
		return _lastBid;
	}
	
	public void setLastBid(long lastBid)
	{
		_lastBid = lastBid;
	}
	
	public void cancelBid()
	{
		_lastBid = -1;
	}
	
	public boolean isCanceled()
	{
		return _lastBid <= 0;
	}
	
	public Player getPlayer()
	{
		return World.getInstance().getPlayer(_playerObjId);
	}
}