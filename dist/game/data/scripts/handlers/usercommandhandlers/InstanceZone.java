package handlers.usercommandhandlers;

import org.emrgcore.gameserver.handler.IUserCommandHandler;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExInzoneWaiting;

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
