package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.handler.AdminCommandHandler;
import org.emrgcore.gameserver.handler.BypassHandler;
import org.emrgcore.gameserver.handler.IBypassHandler;
import org.emrgcore.gameserver.model.actor.Player;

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
