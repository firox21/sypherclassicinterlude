package handlers.usercommandhandlers;

import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExInzoneWaiting;

/**
 * Instance Zone user command.
 */
public class InstanceZone implements IUserCommandHandler
{
	private static final int[] COMMAND_IDS =
	{
		90
	};
	
	@Override
	public int[] getUserCommandList()
	{
		return COMMAND_IDS;
	}
	
	@Override
	public boolean useUserCommand(int id, Player player)
	{
		if (id != COMMAND_IDS[0])
		{
			return false;
		}
		player.sendPacket(new ExInzoneWaiting(player, false));
		return true;
	}
}
