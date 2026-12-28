package handlers.admincommandhandlers;

import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.PlayerInventory;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;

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
