package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.handler.BypassHandler;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Player;

public class RequestTutorialLinkHtml extends ClientPacket
{
	private String _bypass;
	
	@Override
	protected void readImpl()
	{
		readInt();
		_bypass = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_bypass.startsWith("admin_"))
		{
			AdminCommandHandler.getInstance().useAdminCommand(player, _bypass, true);
		}
		else
		{
			final IBypassHandler handler = BypassHandler.getInstance().getHandler(_bypass);
			if (handler != null)
			{
				handler.useBypass(_bypass, player, null);
			}
		}
	}
}
