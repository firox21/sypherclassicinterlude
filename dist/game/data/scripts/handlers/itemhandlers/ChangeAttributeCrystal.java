package handlers.itemhandlers;

import java.util.ArrayList;
import java.util.List;

import org.emrgcore.gameserver.handler.IItemHandler;
import org.emrgcore.gameserver.model.ItemInfo;
import org.emrgcore.gameserver.model.actor.Playable;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.attributechange.ExChangeAttributeItemList;

public class ChangeAttributeCrystal implements IItemHandler
{
	@Override
	public boolean useItem(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		
		final Player player = playable.asPlayer();
		if (player.isInStoreMode())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_CHANGE_AN_ATTRIBUTE_WHILE_USING_A_PRIVATE_STORE_OR_WORKSHOP);
			return false;
		}
		
		final List<ItemInfo> itemList = new ArrayList<>();
		for (Item i : player.getInventory().getItems())
		{
			if (i.isWeapon() && i.hasAttributes() && (i.getTemplate().getCrystalTypePlus() == item.getTemplate().getCrystalTypePlus()))
			{
				itemList.add(new ItemInfo(i));
			}
		}
		
		if (itemList.isEmpty())
		{
			player.sendPacket(SystemMessageId.THE_ITEM_FOR_CHANGING_AN_ATTRIBUTE_DOES_NOT_EXIST);
			return false;
		}
		
		player.sendPacket(new ExChangeAttributeItemList(item.getId(), itemList));
		return true;
	}
}