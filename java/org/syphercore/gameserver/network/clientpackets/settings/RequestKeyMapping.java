package org.syphercore.gameserver.network.clientpackets.settings;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.settings.ExUISetting;

public class RequestKeyMapping extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (Config.STORE_UI_SETTINGS)
		{
			player.sendPacket(new ExUISetting(player));
		}
	}
}
