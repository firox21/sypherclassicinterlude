package handlers.admincommandhandlers;

import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.util.BuilderUtil;

public class AdminSummon implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_summon"
	};
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		int id;
		long count = 1;
		final String[] data = command.split(" ");
		try
		{
			id = Integer.parseInt(data[1]);
			if (data.length > 2)
			{
				count = Long.parseLong(data[2]);
			}
		}
		catch (NumberFormatException nfe)
		{
			BuilderUtil.sendSysMessage(activeChar, "Incorrect format for command 'summon'");
			return false;
		}
		
		final String subCommand;
		if (id < 1000000)
		{
			subCommand = "admin_create_item";
		}
		else
		{
			subCommand = "admin_spawn_once";
			BuilderUtil.sendSysMessage(activeChar, "This is only a temporary spawn.  The mob(s) will NOT respawn.");
			id -= 1000000;
		}
		
		if ((id > 0) && (count > 0))
		{
			AdminCommandHandler.getInstance().useAdminCommand(activeChar, subCommand + " " + id + " " + count, true);
		}
		
		return true;
	}
}