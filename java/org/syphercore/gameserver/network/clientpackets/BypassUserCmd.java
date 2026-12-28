package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.handler.IUserCommandHandler;
import org.syphercore.gameserver.handler.UserCommandHandler;
import org.syphercore.gameserver.model.actor.Player;

public class BypassUserCmd extends ClientPacket
{
	private int _command;
	
	@Override
	protected void readImpl()
	{
		_command = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final IUserCommandHandler handler = UserCommandHandler.getInstance().getHandler(_command);
		if (handler == null)
		{
			if (player.isGM())
			{
				player.sendMessage("User commandID " + _command + " not implemented yet.");
			}
		}
		else
		{
			handler.useUserCommand(_command, player);
		}
	}
}
