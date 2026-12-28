package handlers.admincommandhandlers;

import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.Disconnection;
import org.syphercore.gameserver.network.serverpackets.LeaveWorld;
import org.syphercore.gameserver.util.BuilderUtil;

/**
 * This class handles following admin commands: - character_disconnect = disconnects target player
 */
public class AdminDisconnect implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_character_disconnect"
	};
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		if (command.equals("admin_character_disconnect"))
		{
			disconnectCharacter(activeChar);
		}
		return true;
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
	
	private void disconnectCharacter(Player activeChar)
	{
		final WorldObject target = activeChar.getTarget();
		Player player = null;
		if ((target != null) && target.isPlayer())
		{
			player = target.asPlayer();
		}
		else
		{
			return;
		}
		
		if (player == activeChar)
		{
			BuilderUtil.sendSysMessage(activeChar, "You cannot logout your own character.");
		}
		else
		{
			BuilderUtil.sendSysMessage(activeChar, "Character " + player.getName() + " disconnected from server.");
			Disconnection.of(player).defaultSequence(LeaveWorld.STATIC_PACKET);
		}
	}
}
