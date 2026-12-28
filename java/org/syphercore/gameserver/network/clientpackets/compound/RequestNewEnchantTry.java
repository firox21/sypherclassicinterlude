package org.syphercore.gameserver.network.clientpackets.compound;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.data.xml.CombinationItemsData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.CompoundRequest;
import org.syphercore.gameserver.model.item.combination.CombinationItem;
import org.syphercore.gameserver.model.item.combination.CombinationItemReward;
import org.syphercore.gameserver.model.item.combination.CombinationItemType;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;
import org.syphercore.gameserver.network.serverpackets.compound.ExEnchantFail;
import org.syphercore.gameserver.network.serverpackets.compound.ExEnchantOneFail;
import org.syphercore.gameserver.network.serverpackets.compound.ExEnchantSucess;

public class RequestNewEnchantTry extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isInStoreMode())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DO_THAT_WHILE_IN_A_PRIVATE_STORE_OR_PRIVATE_WORKSHOP);
			player.sendPacket(ExEnchantOneFail.STATIC_PACKET);
			return;
		}
		
		if (player.isProcessingTransaction() || player.isProcessingRequest())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THIS_SYSTEM_DURING_TRADING_PRIVATE_STORE_AND_WORKSHOP_SETUP);
			player.sendPacket(ExEnchantOneFail.STATIC_PACKET);
			return;
		}
		
		final CompoundRequest request = player.getRequest(CompoundRequest.class);
		if ((request == null) || request.isProcessing())
		{
			player.sendPacket(ExEnchantFail.STATIC_PACKET);
			return;
		}
		
		request.setProcessing(true);
		
		final Item itemOne = request.getItemOne();
		final Item itemTwo = request.getItemTwo();
		if ((itemOne == null) || (itemTwo == null))
		{
			player.sendPacket(ExEnchantFail.STATIC_PACKET);
			player.removeRequest(request.getClass());
			return;
		}
		
		// Lets prevent using same item twice. Also stackable item check.
		if ((itemOne.getObjectId() == itemTwo.getObjectId()) && (!itemOne.isStackable() || (player.getInventory().getInventoryItemCount(itemOne.getTemplate().getId(), -1) < 2)))
		{
			player.sendPacket(new ExEnchantFail(itemOne.getId(), itemTwo.getId()));
			player.removeRequest(request.getClass());
			return;
		}
		
		final CombinationItem combinationItem = CombinationItemsData.getInstance().getItemsBySlots(itemOne.getId(), itemTwo.getId());
		
		// Not implemented or not able to merge!
		if (combinationItem == null)
		{
			player.sendPacket(new ExEnchantFail(itemOne.getId(), itemTwo.getId()));
			player.removeRequest(request.getClass());
			return;
		}
		
		if (player.destroyItem("Compound-Item-One", itemOne, 1, null, true) && player.destroyItem("Compound-Item-Two", itemTwo, 1, null, true))
		{
			final double random = (Rnd.nextDouble() * 100);
			final boolean success = random <= combinationItem.getChance();
			final CombinationItemReward rewardItem = combinationItem.getReward(success ? CombinationItemType.ON_SUCCESS : CombinationItemType.ON_FAILURE);
			final Item item = player.addItem("Compound-Result", rewardItem.getId(), rewardItem.getCount(), null, true);
			if (success)
			{
				player.sendPacket(new ExEnchantSucess(item.getId()));
			}
			else
			{
				player.sendPacket(new ExEnchantFail(itemOne.getId(), itemTwo.getId()));
			}
		}
		
		final InventoryUpdate iu = new InventoryUpdate();
		if (itemOne.isStackable() && (itemOne.getCount() > 0))
		{
			iu.addModifiedItem(itemOne);
		}
		else
		{
			iu.addRemovedItem(itemOne);
		}
		if (itemTwo.isStackable() && (itemTwo.getCount() > 0))
		{
			iu.addModifiedItem(itemTwo);
		}
		else
		{
			iu.addRemovedItem(itemTwo);
		}
		player.sendInventoryUpdate(iu);
		
		player.removeRequest(request.getClass());
	}
}
