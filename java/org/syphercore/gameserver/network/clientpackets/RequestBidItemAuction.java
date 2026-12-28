package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.ItemAuctionManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.itemauction.ItemAuction;
import org.syphercore.gameserver.model.itemauction.ItemAuctionInstance;
import org.syphercore.gameserver.model.itemcontainer.Inventory;

public class RequestBidItemAuction extends ClientPacket
{
	private int _instanceId;
	private long _bid;
	
	@Override
	protected void readImpl()
	{
		_instanceId = readInt();
		_bid = readLong();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// Can't perform transaction here.
		if (!getClient().getFloodProtectors().canPerformTransaction())
		{
			player.sendMessage("You are bidding too fast.");
			return;
		}
		
		if ((_bid < 0) || (_bid > Inventory.MAX_ADENA))
		{
			return;
		}
		
		final ItemAuctionInstance instance = ItemAuctionManager.getInstance().getManagerInstance(_instanceId);
		if (instance != null)
		{
			final ItemAuction auction = instance.getCurrentAuction();
			if (auction != null)
			{
				auction.registerBid(player, _bid);
			}
		}
	}
}