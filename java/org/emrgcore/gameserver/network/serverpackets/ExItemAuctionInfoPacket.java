package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.itemauction.ItemAuction;
import org.emrgcore.gameserver.model.itemauction.ItemAuctionBid;
import org.emrgcore.gameserver.model.itemauction.ItemAuctionState;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExItemAuctionInfoPacket extends AbstractItemPacket
{
	private final boolean _refresh;
	private final int _timeRemaining;
	private final ItemAuction _currentAuction;
	private final ItemAuction _nextAuction;
	
	public ExItemAuctionInfoPacket(boolean refresh, ItemAuction currentAuction, ItemAuction nextAuction)
	{
		if (currentAuction == null)
		{
			throw new NullPointerException();
		}
		if (currentAuction.getAuctionState() != ItemAuctionState.STARTED)
		{
			_timeRemaining = 0;
		}
		else
		{
			_timeRemaining = (int) (currentAuction.getFinishingTimeRemaining() / 1000); // in seconds
		}
		_refresh = refresh;
		_currentAuction = currentAuction;
		_nextAuction = nextAuction;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ITEM_AUCTION_INFO.writeId(this, buffer);
		buffer.writeByte(!_refresh);
		buffer.writeInt(_currentAuction.getInstanceId());
		final ItemAuctionBid highestBid = _currentAuction.getHighestBid();
		buffer.writeLong(highestBid != null ? highestBid.getLastBid() : _currentAuction.getAuctionInitBid());
		buffer.writeInt(_timeRemaining);
		writeItem(_currentAuction.getItemInfo(), buffer);
		if (_nextAuction != null)
		{
			buffer.writeLong(_nextAuction.getAuctionInitBid());
			buffer.writeInt((int) (_nextAuction.getStartingTime() / 1000)); // unix time in seconds
			writeItem(_nextAuction.getItemInfo(), buffer);
		}
	}
}
