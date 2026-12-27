package org.emrgcore.gameserver.network.clientpackets.attributechange;

import org.emrgcore.Config;
import org.emrgcore.gameserver.enums.AttributeType;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.enchant.attribute.AttributeHolder;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.itemcontainer.PlayerInventory;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.InventoryUpdate;
import org.emrgcore.gameserver.network.serverpackets.SystemMessage;
import org.emrgcore.gameserver.network.serverpackets.attributechange.ExChangeAttributeFail;
import org.emrgcore.gameserver.network.serverpackets.attributechange.ExChangeAttributeOk;
import org.emrgcore.gameserver.util.Util;

public class RequestChangeAttributeItem extends ClientPacket
{
	private int _consumeItemId;
	private int _itemObjId;
	private int _newElementId;
	
	@Override
	protected void readImpl()
	{
		_consumeItemId = readInt();
		_itemObjId = readInt();
		_newElementId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PlayerInventory inventory = player.getInventory();
		final Item item = inventory.getItemByObjectId(_itemObjId);
		
		// attempting to destroy item
		if (player.getInventory().destroyItemByItemId("ChangeAttribute", _consumeItemId, 1, player, item) == null)
		{
			player.sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			player.sendPacket(ExChangeAttributeFail.STATIC);
			Util.handleIllegalPlayerAction(player, player + " tried to change attribute without an attribute change crystal.", Config.DEFAULT_PUNISH);
			return;
		}
		
		// get values
		final int oldElementId = item.getAttackAttributeType().getClientId();
		final int elementValue = item.getAttackAttribute().getValue();
		item.clearAllAttributes();
		item.setAttribute(new AttributeHolder(AttributeType.findByClientId(_newElementId), elementValue), true);
		
		// send packets
		final SystemMessage msg = new SystemMessage(SystemMessageId.S1_S_S2_ATTRIBUTE_HAS_SUCCESSFULLY_CHANGED_TO_S3_ATTRIBUTE);
		msg.addItemName(item);
		msg.addAttribute(oldElementId);
		msg.addAttribute(_newElementId);
		player.sendPacket(msg);
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addModifiedItem(item);
		for (Item i : player.getInventory().getAllItemsByItemId(_consumeItemId))
		{
			iu.addItem(i);
		}
		player.sendInventoryUpdate(iu);
		player.broadcastUserInfo();
		player.sendPacket(ExChangeAttributeOk.STATIC);
	}
}
