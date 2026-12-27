package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.ItemAuctionManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.itemauction.ItemAuction;
import org.emrgcore.gameserver.model.itemauction.ItemAuctionInstance;
import org.emrgcore.gameserver.network.serverpackets.ExItemAuctionInfoPacket;

public class RequestInfoItemAuction extends ClientPacket
{
	private int _instanceId;
	
	@Override
	protected void readImpl()
	{
		_instanceId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!getClient().getFloodProtectors().canUseItemAuction())
		{
			return;
		}
		
		final ItemAuctionInstance instance = ItemAuctionManager.getInstance().getManagerInstance(_instanceId);
		if (instance == null)
		{
			return;
		}
		
		final ItemAuction auction = instance.getCurrentAuction();
		if (auction == null)
		{
			return;
		}
		
		player.updateLastItemAuctionRequest();
		player.sendPacket(new ExItemAuctionInfoPacket(true, auction, instance.getNextAuction()));
	}
}