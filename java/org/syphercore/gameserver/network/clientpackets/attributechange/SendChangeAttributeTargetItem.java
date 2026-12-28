package org.syphercore.gameserver.network.clientpackets.attributechange;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.attributechange.ExChangeAttributeInfo;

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
