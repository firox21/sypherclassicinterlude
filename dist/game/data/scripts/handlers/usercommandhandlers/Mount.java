package handlers.usercommandhandlers;

import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Mount user command.
 */
public class Mount implements IUserCommandHandler
{
	private static final int[] COMMAND_IDS =
	{
		61
	};
	
	@Override
	public synchronized boolean useUserCommand(int id, Player player)
	{
		if (id != COMMAND_IDS[0])
		{
			return false;
		}
		return player.mountPlayer(player.getPet());
	}
	
	@Override
	public int[] getUserCommandList()
	{
		return COMMAND_IDS;
	}
}
