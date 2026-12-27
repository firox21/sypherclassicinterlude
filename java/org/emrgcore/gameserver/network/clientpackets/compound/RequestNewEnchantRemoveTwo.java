package org.emrgcore.gameserver.network.clientpackets.compound;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.CompoundRequest;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.compound.ExEnchantOneFail;
import org.emrgcore.gameserver.network.serverpackets.compound.ExEnchantTwoRemoveFail;
import org.emrgcore.gameserver.network.serverpackets.compound.ExEnchantTwoRemoveOK;

public class RequestNewEnchantRemoveTwo extends ClientPacket
{
	private int _objectId;
	
	@Override
	protected void readImpl()
	{
		_objectId = readInt();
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
			player.sendPacket(ExEnchantTwoRemoveFail.STATIC_PACKET);
			return;
		}
		
		final Item item = request.getItemTwo();
		if ((item == null) || (item.getObjectId() != _objectId))
		{
			player.sendPacket(ExEnchantTwoRemoveFail.STATIC_PACKET);
			return;
		}
		request.setItemTwo(0);
		
		player.sendPacket(ExEnchantTwoRemoveOK.STATIC_PACKET);
	}
}
