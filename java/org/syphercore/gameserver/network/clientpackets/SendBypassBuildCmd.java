package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * This class handles all GM commands triggered by //command
 */
public class SendBypassBuildCmd extends ClientPacket
{
	public static final int GM_MESSAGE = 9;
	public static final int ANNOUNCEMENT = 10;
	
	private String _command;
	
	@Override
	protected void readImpl()
	{
		_command = readString();
		if (_command != null)
		{
			_command = _command.trim();
			if (_command.startsWith("admin_"))
			{
				_command = _command.substring(6);
			}
		}
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		AdminCommandHandler.getInstance().useAdminCommand(player, "admin_" + _command, true);
	}
}
