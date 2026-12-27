package handlers.admincommandhandlers;

import org.emrgcore.gameserver.handler.IAdminCommandHandler;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.itemcontainer.PlayerInventory;
import org.emrgcore.gameserver.network.serverpackets.InventoryUpdate;

public class AdminDestroyItems implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_destroy_items",
		"admin_destroy_all_items",
		"admin_destroyitems",
		"admin_destroyallitems"
	};
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		final PlayerInventory inventory = activeChar.getInventory();
		final InventoryUpdate iu = new InventoryUpdate();
		for (Item item : inventory.getItems())
		{
			if (item.isEquipped() && !command.contains("all"))
			{
				continue;
			}
			iu.addRemovedItem(item);
			inventory.destroyItem("Admin Destroy", item, activeChar, null);
		}
		activeChar.sendInventoryUpdate(iu);
		return true;
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
