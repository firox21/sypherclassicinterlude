package org.syphercore.gameserver.network.clientpackets.compound;

import org.syphercore.gameserver.data.xml.CombinationItemsData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.CompoundRequest;
import org.syphercore.gameserver.model.item.combination.CombinationItem;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.ExEnchantRetryToPutItemFail;
import org.syphercore.gameserver.network.serverpackets.ExEnchantRetryToPutItemOk;

public class RequestNewEnchantRetryToPutItems extends ClientPacket
{
	private int _firstItemObjectId;
	private int _secondItemObjectId;
	
	@Override
	protected void readImpl()
	{
		_firstItemObjectId = readInt();
		_secondItemObjectId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		else if (player.isInStoreMode())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DO_THAT_WHILE_IN_A_PRIVATE_STORE_OR_PRIVATE_WORKSHOP);
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			return;
		}
		else if (player.isProcessingTransaction() || player.isProcessingRequest())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THIS_SYSTEM_DURING_TRADING_PRIVATE_STORE_AND_WORKSHOP_SETUP);
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			return;
		}
		
		final CompoundRequest request = new CompoundRequest(player);
		if (!player.addRequest(request))
		{
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			return;
		}
		
		// Make sure player owns first item.
		request.setItemOne(_firstItemObjectId);
		final Item itemOne = request.getItemOne();
		if (itemOne == null)
		{
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			player.removeRequest(request.getClass());
			return;
		}
		
		// Make sure player owns second item.
		request.setItemTwo(_secondItemObjectId);
		final Item itemTwo = request.getItemTwo();
		if (itemTwo == null)
		{
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			player.removeRequest(request.getClass());
			return;
		}
		
		final CombinationItem combinationItem = CombinationItemsData.getInstance().getItemsBySlots(itemOne.getId(), itemTwo.getId());
		
		// Not implemented or not able to merge!
		if (combinationItem == null)
		{
			player.sendPacket(ExEnchantRetryToPutItemFail.STATIC_PACKET);
			player.removeRequest(request.getClass());
			return;
		}
		player.sendPacket(ExEnchantRetryToPutItemOk.STATIC_PACKET);
	}
}
