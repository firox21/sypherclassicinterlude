package org.emrgcore.gameserver.network.clientpackets.attributechange;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.attributechange.ExChangeAttributeInfo;

public class SendChangeAttributeTargetItem extends ClientPacket
{
	private int _crystalItemId;
	private int _itemObjId;
	
	@Override
	protected void readImpl()
	{
		_crystalItemId = readInt();
		_itemObjId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Item item = player.getInventory().getItemByObjectId(_itemObjId);
		if ((item == null) || !item.isWeapon())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new ExChangeAttributeInfo(_crystalItemId, item));
	}
}
